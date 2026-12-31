package bankmanagement.controller;

import bankmanagement.model.Customer;
import bankmanagement.service.CustomerService;
import bankmanagement.service.CustomerService.CustomerProfileView;
import bankmanagement.service.CustomerService.ServiceResult;
import bankmanagement.view.CustomerDashboardPanel;
import bankmanagement.view.CustomerProfilePanel;
import bankmanagement.view.CustomerProfilePanel.MessageType;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Coordinates CustomerService calls with the customer dashboard and profile panels. */
public class CustomerController {

    private static final Logger LOGGER = Logger.getLogger(CustomerController.class.getName());

    private final Long userId;
    private final CustomerService customerService;
    private final CustomerDashboardPanel dashboardPanel;
    private final CustomerProfilePanel profilePanel;

    public CustomerController(
            Long userId,
            CustomerDashboardPanel dashboardPanel,
            CustomerProfilePanel profilePanel) {
        this(userId, new CustomerService(), dashboardPanel, profilePanel);
    }

    public CustomerController(
            Long userId,
            CustomerService customerService,
            CustomerDashboardPanel dashboardPanel,
            CustomerProfilePanel profilePanel) {
        this.userId = userId;
        this.customerService = customerService;
        this.dashboardPanel = dashboardPanel;
        this.profilePanel = profilePanel;
        wireEvents();
    }

    private void wireEvents() {
        dashboardPanel.setOnOpenProfileListener(this::openProfile);
        dashboardPanel.setOnRefreshListener(this::refreshProfile);

        profilePanel.setOnSaveListener(this::handleSaveProfile);
        profilePanel.setOnResetListener(this::refreshProfile);
        profilePanel.setOnBackListener(dashboardPanel::showHome);
    }

    public void loadInitialData() {
        refreshProfile();
    }

    public void openProfile() {
        dashboardPanel.showProfile();
        refreshProfile();
    }

    public void refreshProfile() {
        setBusy(true);
        profilePanel.showStatusMessage("Loading profile...", MessageType.INFO);

        new SwingWorker<ServiceResult<CustomerProfileView>, Void>() {
            @Override
            protected ServiceResult<CustomerProfileView> doInBackground() {
                return customerService.getCustomerProfile(userId);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    ServiceResult<CustomerProfileView> result = get();
                    if (result.isSuccess() && result.getData() != null) {
                        CustomerProfileView view = result.getData();
                        dashboardPanel.displayProfile(view);
                        profilePanel.displayProfile(view);
                    } else {
                        String msg = result.getMessage();
                        dashboardPanel.showStatusMessage(msg, MessageType.ERROR);
                        profilePanel.showStatusMessage(msg, MessageType.ERROR);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showLoadError("Loading was interrupted.");
                } catch (ExecutionException ex) {
                    LOGGER.log(Level.SEVERE, "Unexpected error while loading profile", ex);
                    showLoadError("Unexpected error while loading profile.");
                }
            }
        }.execute();
    }

    private void handleSaveProfile() {
        // Read Swing inputs on the EDT before starting background work.
        final String fullName = profilePanel.getFullNameInput();
        final String phone = profilePanel.getPhoneInput();
        final String email = profilePanel.getEmailInput();
        final String address = profilePanel.getAddressInput();

        setBusy(true);
        profilePanel.showStatusMessage("Saving changes...", MessageType.INFO);

        new SwingWorker<SaveOutcome, Void>() {
            @Override
            protected SaveOutcome doInBackground() {
                ServiceResult<Customer> saveResult = customerService.saveOrUpdateProfile(
                        userId, fullName, phone, email, address);
                if (!saveResult.isSuccess()) {
                    return new SaveOutcome(false, saveResult.getMessage(), null);
                }

                ServiceResult<CustomerProfileView> reloaded =
                        customerService.getCustomerProfile(userId);
                return new SaveOutcome(
                        true,
                        saveResult.getMessage(),
                        reloaded.isSuccess() ? reloaded.getData() : null);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    SaveOutcome outcome = get();
                    if (outcome.success) {
                        if (outcome.view != null) {
                            dashboardPanel.displayProfile(outcome.view);
                            profilePanel.displayProfile(outcome.view);
                        }
                        profilePanel.showStatusMessage(outcome.message, MessageType.SUCCESS);
                    } else {
                        // Keep the user's current form text so they can fix validation errors easily.
                        profilePanel.showStatusMessage(outcome.message, MessageType.ERROR);
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    profilePanel.showStatusMessage("Save was interrupted.", MessageType.ERROR);
                } catch (ExecutionException ex) {
                    LOGGER.log(Level.SEVERE, "Unexpected error while saving profile", ex);
                    profilePanel.showStatusMessage(
                            "Unexpected error while saving profile.", MessageType.ERROR);
                }
            }
        }.execute();
    }

    private void showLoadError(String message) {
        dashboardPanel.showStatusMessage(message, MessageType.ERROR);
        profilePanel.showStatusMessage(message, MessageType.ERROR);
    }

    private void setBusy(boolean busy) {
        dashboardPanel.setBusy(busy);
        profilePanel.setBusy(busy);
    }

    private static final class SaveOutcome {
        private final boolean success;
        private final String message;
        private final CustomerProfileView view;

        private SaveOutcome(boolean success, String message, CustomerProfileView view) {
            this.success = success;
            this.message = message;
            this.view = view;
        }
    }
}
