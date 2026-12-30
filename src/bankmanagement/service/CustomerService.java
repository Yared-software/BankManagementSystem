package bankmanagement.service;

import bankmanagement.dao.CustomerDAO;
import bankmanagement.dao.UserDAO;
import bankmanagement.model.Customer;
import bankmanagement.model.User;
import bankmanagement.model.UserRole;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

/** Business logic and validation for Customer Profile Management. */
public class CustomerService {

    private static final int MAX_FULL_NAME_LENGTH = 120;
    private static final int MAX_EMAIL_LENGTH = 120;
    private static final int MAX_ADDRESS_LENGTH = 255;

    private static final Pattern FULL_NAME_PATTERN =
            Pattern.compile("^(?:[\\p{L}][\\p{L}.'-]* )+[\\p{L}][\\p{L}.'-]*$");
    private static final Pattern PHONE_CHAR_PATTERN =
            Pattern.compile("^\\+?[0-9][0-9 -]*$");
    private static final Pattern LOCAL_9_DIGITS =
            Pattern.compile("^9\\d{8}$");
    private static final Pattern ETH_LOCAL_PHONE =
            Pattern.compile("^09\\d{8}$");
    private static final Pattern ETH_INTL_PHONE =
            Pattern.compile("^\\+2519\\d{8}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern GMAIL_BASE_PATTERN =
            Pattern.compile("^[A-Za-z0-9.]+$");
    private static final Pattern HAS_LETTER_PATTERN =
            Pattern.compile("\\p{L}");

    private final CustomerDAO customerDAO;
    private final UserDAO userDAO;

    public CustomerService() {
        this(new CustomerDAO(), new UserDAO());
    }

    public CustomerService(CustomerDAO customerDAO, UserDAO userDAO) {
        this.customerDAO = customerDAO;
        this.userDAO = userDAO;
    }

    /** Loads a customer's account metadata (without password hash) and profile row. */
    public ServiceResult<CustomerProfileView> getCustomerProfile(Long userId) {
        if (userId == null || userId <= 0) {
            return ServiceResult.fail("Invalid user ID.");
        }

        User user = userDAO.findById(userId);
        if (user == null) {
            return ServiceResult.fail("User account could not be found.");
        }

        if (user.getRole() != UserRole.CUSTOMER) {
            return ServiceResult.fail("This account does not have a customer profile.");
        }

        Customer customer = customerDAO.findByUserId(userId);
        return ServiceResult.ok(new CustomerProfileView(user, customer), "Profile loaded.");
    }

    /** Looks up a customer row by customer_id (useful for other modules). */
    public ServiceResult<Customer> getCustomerById(Long customerId) {
        if (customerId == null || customerId <= 0) {
            return ServiceResult.fail("Invalid customer ID.");
        }
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            return ServiceResult.fail("Customer profile not found.");
        }
        return ServiceResult.ok(customer, "Customer found.");
    }

    /**
     * Creates the customer row if it does not exist yet, or updates the existing row.
     * Expects 9 digits starting with 9 for the phone box (next to fixed +251), and
     * stores valid numbers in MySQL using E.164 format (+2519XXXXXXXX).
     */
    public ServiceResult<Customer> saveOrUpdateProfile(
            Long userId,
            String fullName,
            String phone,
            String email,
            String address) {

        if (userId == null || userId <= 0) {
            return ServiceResult.fail("Invalid user ID.");
        }

        User user = userDAO.findById(userId);
        if (user == null) {
            return ServiceResult.fail("User account could not be found.");
        }
        if (user.getRole() != UserRole.CUSTOMER) {
            return ServiceResult.fail("Only customer accounts can edit a customer profile.");
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return ServiceResult.fail(
                    "Your account status is " + user.getStatus()
                            + ". Profile updates are only allowed for ACTIVE accounts.");
        }

        String cleanName = collapseSpaces(fullName);
        String cleanPhone = collapseSpaces(phone);
        String cleanEmail = safeTrim(email).toLowerCase(Locale.ROOT);
        String cleanAddress = collapseSpaces(address);

        String validationError = validateProfileFields(
                cleanName, cleanPhone, cleanEmail, cleanAddress);
        if (validationError != null) {
            return ServiceResult.fail(validationError);
        }

        String e164Phone = normalizeToEthiopianE164(cleanPhone);

        Customer existing = customerDAO.findByUserId(userId);
        if (existing == null) {
            Customer newCustomer = new Customer(
                    userId, cleanName, e164Phone, cleanEmail, cleanAddress);
            boolean created = customerDAO.createCustomer(newCustomer);
            if (!created) {
                return ServiceResult.fail(
                        "Could not save your profile to the database. Please try again.");
            }
            Customer saved = customerDAO.findByUserId(userId);
            return ServiceResult.ok(saved != null ? saved : newCustomer,
                    "Profile created successfully.");
        }

        existing.setFullName(cleanName);
        existing.setPhone(e164Phone);
        existing.setEmail(cleanEmail);
        existing.setAddress(cleanAddress);

        boolean updated = customerDAO.updateCustomer(existing);
        if (!updated) {
            return ServiceResult.fail(
                    "Could not update your profile. Please try again.");
        }
        Customer refreshed = customerDAO.findByUserId(userId);
        return ServiceResult.ok(refreshed != null ? refreshed : existing,
                "Profile updated successfully.");
    }

    /** Returns null if all fields are valid, or a user-friendly error message otherwise. */
    public String validateProfileFields(
            String fullName, String phone, String email, String address) {

        String cleanName = collapseSpaces(fullName);
        String cleanPhone = collapseSpaces(phone);
        String cleanEmail = safeTrim(email).toLowerCase(Locale.ROOT);
        String cleanAddress = collapseSpaces(address);

        String nameError = validateFullName(cleanName);
        if (nameError != null) {
            return nameError;
        }

        String phoneError = validatePhone(cleanPhone);
        if (phoneError != null) {
            return phoneError;
        }

        String emailError = validateEmail(cleanEmail);
        if (emailError != null) {
            return emailError;
        }

        if (cleanAddress.isEmpty()) {
            return "Address is required.";
        }
        if (cleanAddress.length() < 5 || cleanAddress.length() > MAX_ADDRESS_LENGTH) {
            return "Address must be between 5 and " + MAX_ADDRESS_LENGTH + " characters.";
        }
        if (!HAS_LETTER_PATTERN.matcher(cleanAddress).find()) {
            return "Enter a valid street, city, or campus address.";
        }

        return null;
    }

    /**
     * Converts valid Ethiopian mobile input (923232322, 0923232322, or +251923232322)
     * into standard E.164 format (+251923232322). Leaves invalid values unchanged.
     */
    public static String normalizeToEthiopianE164(String rawPhone) {
        if (rawPhone == null) {
            return "";
        }
        String compact = rawPhone.trim().replaceAll("[\\s-]+", "");
        if (LOCAL_9_DIGITS.matcher(compact).matches()) {
            return "+251" + compact;
        }
        if (ETH_LOCAL_PHONE.matcher(compact).matches()) {
            return "+251" + compact.substring(1);
        }
        if (ETH_INTL_PHONE.matcher(compact).matches()) {
            return compact;
        }
        return compact;
    }

    /**
     * Formats a stored E.164 number (+251923232322) for display inside the input box
     * next to the fixed +251 prefix (923 232 322). Non-E.164 legacy values stay as-is
     * so users can see and fix them.
     */
    public static String formatPhoneAfterCountryCode(String storedPhone) {
        if (storedPhone == null || storedPhone.trim().isEmpty()) {
            return "";
        }
        String compact = storedPhone.trim().replaceAll("[\\s-]+", "");
        if (ETH_INTL_PHONE.matcher(compact).matches()) {
            String nine = compact.substring(4);
            return nine.substring(0, 3) + " " + nine.substring(3, 6) + " " + nine.substring(6, 9);
        }
        return storedPhone.trim();
    }

    private String validateFullName(String cleanName) {
        if (cleanName.isEmpty()) {
            return "Full name is required.";
        }
        if (cleanName.length() > MAX_FULL_NAME_LENGTH) {
            return "Full name must be at most " + MAX_FULL_NAME_LENGTH + " characters.";
        }
        if (!FULL_NAME_PATTERN.matcher(cleanName).matches()) {
            return "Enter your full name (first and last name, letters only, e.g., Abebe Kebede).";
        }

        String[] parts = cleanName.split(" ");
        long firstLetters = countLetters(parts[0]);
        long lastLetters = countLetters(parts[parts.length - 1]);
        if (firstLetters < 2 || lastLetters < 2) {
            return "Both first name and last name must contain at least 2 letters (e.g., Abebe Kebede).";
        }
        return null;
    }

    private String validatePhone(String cleanPhone) {
        if (cleanPhone.isEmpty()) {
            return "Phone number is required.";
        }
        if (!PHONE_CHAR_PATTERN.matcher(cleanPhone).matches()) {
            return "Enter 9 digits only after +251 (e.g., 923 232 322).";
        }

        String compact = cleanPhone.replaceAll("[\\s-]+", "");
        if (compact.startsWith("0")) {
            return "Do not start with 0 after +251. Enter 9 digits starting with 9 (e.g., 923 232 322).";
        }
        if (compact.startsWith("+215")) {
            return "+215 is not valid. Ethiopia's country code is +251.";
        }
        if (compact.startsWith("+2510")) {
            return "Do not include 0 after +251 (use 9 digits starting with 9 after +251, e.g., 923 232 322).";
        }
        if (compact.startsWith("+251")) {
            return "Do not repeat +251 in the box. Enter only the 9 digits starting with 9 (e.g., 923 232 322).";
        }
        if (compact.startsWith("+")) {
            return "Do not include a country code in the box. +251 is already set; enter 9 digits starting with 9.";
        }
        if (LOCAL_9_DIGITS.matcher(compact).matches()) {
            return null;
        }
        if (compact.startsWith("9")) {
            return "Enter exactly 9 digits starting with 9 after +251 (e.g., 923 232 322).";
        }
        return "After +251, the phone number must start with 9 and be 9 digits long (e.g., 923 232 322).";
    }

    private String validateEmail(String cleanEmail) {
        if (cleanEmail.isEmpty()) {
            return "Email address is required.";
        }
        if (cleanEmail.length() > MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return "Enter a valid email address (for example, name@example.com).";
        }

        int atIndex = cleanEmail.indexOf('@');
        if (atIndex <= 0 || atIndex != cleanEmail.lastIndexOf('@')) {
            return "Enter a valid email address (for example, name@example.com).";
        }

        String local = cleanEmail.substring(0, atIndex);
        String domain = cleanEmail.substring(atIndex + 1);

        if (local.startsWith(".") || local.endsWith(".") || cleanEmail.contains("..")) {
            return "Email address cannot start or end with a dot or contain consecutive dots.";
        }
        if (domain.startsWith("-") || domain.endsWith("-")
                || domain.startsWith(".") || domain.endsWith(".")
                || domain.contains(".-") || domain.contains("-.")) {
            return "Enter a valid email domain (for example, name@example.com).";
        }

        if (domain.equals("gmail.com") || domain.equals("googlemail.com")) {
            int plusIdx = local.indexOf('+');
            String base = plusIdx >= 0 ? local.substring(0, plusIdx) : local;
            if (!GMAIL_BASE_PATTERN.matcher(base).matches()
                    || base.startsWith(".") || base.endsWith(".")) {
                return "Gmail usernames may only contain letters, numbers, and dots before @.";
            }
            if (base.length() < 6 || base.length() > 30) {
                return "Gmail addresses require 6 to 30 characters before @ (e.g., abebekebede@gmail.com).";
            }
            if (plusIdx >= 0 && local.substring(plusIdx + 1).isEmpty()) {
                return "Enter a valid email address (for example, name@example.com).";
            }
        } else if (local.length() < 3) {
            return "Enter a valid email address (at least 3 characters before @, e.g., name@example.com).";
        }

        return null;
    }

    public boolean isProfileComplete(Customer customer) {
        return customer != null
                && !safeTrim(customer.getFullName()).isEmpty()
                && !safeTrim(customer.getPhone()).isEmpty()
                && !safeTrim(customer.getEmail()).isEmpty()
                && !safeTrim(customer.getAddress()).isEmpty();
    }

    private long countLetters(String text) {
        return text.codePoints().filter(Character::isLetter).count();
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String collapseSpaces(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    /** Generic result wrapper for service calls. */
    public static final class ServiceResult<T> {
        private final boolean success;
        private final String message;
        private final T data;

        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ServiceResult<T> ok(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }

        public static <T> ServiceResult<T> fail(String message) {
            return new ServiceResult<>(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public T getData() {
            return data;
        }
    }

    /** UI-safe view model combining account info (without password hash) and Customer row. */
    public static final class CustomerProfileView {
        private final Long userId;
        private final String username;
        private final UserRole role;
        private final String status;
        private final LocalDateTime userCreatedAt;
        private final LocalDateTime lastLoginAt;
        private final Customer customer;

        public CustomerProfileView(User user, Customer customer) {
            this.userId = user.getUserId();
            this.username = user.getUsername();
            this.role = user.getRole();
            this.status = user.getStatus();
            this.userCreatedAt = user.getCreatedAt();
            this.lastLoginAt = user.getLastLoginAt();
            this.customer = customer;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public UserRole getRole() {
            return role;
        }

        public String getStatus() {
            return status;
        }

        public LocalDateTime getUserCreatedAt() {
            return userCreatedAt;
        }

        public LocalDateTime getLastLoginAt() {
            return lastLoginAt;
        }

        public Customer getCustomer() {
            return customer;
        }

        public boolean isProfileComplete() {
            return customer != null
                    && hasText(customer.getFullName())
                    && hasText(customer.getPhone())
                    && hasText(customer.getEmail())
                    && hasText(customer.getAddress());
        }

        private boolean hasText(String value) {
            return value != null && !value.trim().isEmpty();
        }
    }
}
