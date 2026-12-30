package bankmanagement.view;

import bankmanagement.model.Customer;
import bankmanagement.service.CustomerService;
import bankmanagement.service.CustomerService.CustomerProfileView;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Swing panel for viewing account details and editing a customer's profile. */
public class CustomerProfilePanel extends JPanel {

    public enum MessageType {
        INFO,
        SUCCESS,
        ERROR
    }

    private static final Color BG_COLOR = new Color(244, 246, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PREFIX_BG = new Color(241, 245, 249);
    private static final Color DISABLED_BG = new Color(241, 245, 249);
    private static final Color BORDER_COLOR = new Color(217, 224, 232);
    private static final Color PRIMARY_COLOR = new Color(26, 79, 138);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS_TEXT = new Color(22, 101, 52);
    private static final Color SUCCESS_BG = new Color(220, 252, 231);
    private static final Color WARNING_TEXT = new Color(146, 64, 14);
    private static final Color WARNING_BG = new Color(254, 243, 199);
    private static final Color ERROR_TEXT = new Color(180, 35, 24);
    private static final Color INFO_TEXT = new Color(30, 64, 175);

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JScrollPane scrollPane;

    // Header controls
    private final JLabel statusBadge = new JLabel("Loading...");
    private final JButton backButton = createSecondaryButton("← Back to Dashboard");

    // Read-only account info labels
    private final JLabel usernameValue = createValueLabel();
    private final JLabel roleValue = createValueLabel();
    private final JLabel accountStatusValue = createValueLabel();
    private final JLabel customerIdValue = createValueLabel();
    private final JLabel memberSinceValue = createValueLabel();
    private final JLabel updatedAtValue = createValueLabel();
    private final JLabel lastLoginValue = createValueLabel();

    // Editable profile fields
    private final JTextField fullNameField = new JTextField(28);
    private final JTextField phoneField = new JTextField(28);
    private final JPanel phoneInputBox = new JPanel(new BorderLayout());
    private final JTextField emailField = new JTextField(28);
    private final JTextArea addressArea = new JTextArea(3, 28);

    // Feedback and actions
    private final JTextArea messageArea = createMessageArea();
    private final JButton saveButton = createPrimaryButton("Save Changes");
    private final JButton reloadButton = createSecondaryButton("Reload");

    private Runnable onSaveListener;
    private Runnable onResetListener;
    private Runnable onBackListener;

    public CustomerProfilePanel() {
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        backButton.setVisible(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_COLOR);

        content.add(buildHeader());
        content.add(Box.createVerticalStrut(18));
        content.add(buildAccountInfoCard());
        content.add(Box.createVerticalStrut(18));
        content.add(buildEditFormCard());

        CenteredContainer centered = new CenteredContainer(content, 900, 28, 24);
        scrollPane = new JScrollPane(centered);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        wireButtons();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_COLOR);
        header.setAlignmentX(LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(BG_COLOR);

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("View your account information and keep your contact details up to date.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setBackground(BG_COLOR);

        statusBadge.setOpaque(true);
        statusBadge.setHorizontalAlignment(SwingConstants.CENTER);
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        styleBadge(false);

        rightControls.add(statusBadge);
        rightControls.add(backButton);

        JPanel rightCentered = new JPanel(new GridBagLayout());
        rightCentered.setBackground(BG_COLOR);
        rightCentered.add(rightControls);

        header.add(titles, BorderLayout.WEST);
        header.add(rightCentered, BorderLayout.EAST);
        return header;
    }

    private JPanel buildAccountInfoCard() {
        JPanel card = createCard("Account Information");
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(CARD_BG);
        grid.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        addReadOnlyPair(grid, gbc, 0, 0, "Username:", usernameValue);
        addReadOnlyPair(grid, gbc, 0, 1, "Customer ID:", customerIdValue);
        addReadOnlyPair(grid, gbc, 1, 0, "Role:", roleValue);
        addReadOnlyPair(grid, gbc, 1, 1, "Account Status:", accountStatusValue);
        addReadOnlyPair(grid, gbc, 2, 0, "Member Since:", memberSinceValue);
        addReadOnlyPair(grid, gbc, 2, 1, "Last Updated:", updatedAtValue);
        addReadOnlyPair(grid, gbc, 3, 0, "Last Login:", lastLoginValue);

        card.add(grid);
        return card;
    }

    private JPanel buildEditFormCard() {
        JPanel card = createCard("Personal Details");

        styleInput(fullNameField);
        buildPhoneInputBox();
        styleInput(emailField);

        addressArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        addressScroll.setPreferredSize(new Dimension(320, 78));
        addressScroll.setMinimumSize(new Dimension(180, 78));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Full Name *", fullNameField,
                "First and last name, at least 2 letters each (e.g., Abebe Kebede)");
        addFormRow(form, gbc, 1, "Phone Number *", phoneInputBox,
                "9 digits starting with 9 — do not type 0 or +251 (e.g., 923 232 322)");
        addFormRow(form, gbc, 2, "Email Address *", emailField,
                "Valid email (3+ chars before @; Gmail requires 6–30 chars)");
        addFormRow(form, gbc, 3, "Address *", addressScroll,
                "Street, city, or campus address (5–255 characters)");

        card.add(form);
        card.add(Box.createVerticalStrut(10));

        messageArea.setAlignmentX(LEFT_ALIGNMENT);
        card.add(messageArea);
        card.add(Box.createVerticalStrut(12));

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonBar.setBackground(CARD_BG);
        buttonBar.setAlignmentX(LEFT_ALIGNMENT);
        buttonBar.add(saveButton);
        buttonBar.add(reloadButton);

        card.add(buttonBar);
        return card;
    }

    private void buildPhoneInputBox() {
        JLabel prefixLabel = new JLabel("+251");
        prefixLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        prefixLabel.setForeground(TEXT_PRIMARY);
        prefixLabel.setOpaque(true);
        prefixLabel.setBackground(PREFIX_BG);
        prefixLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR),
                new EmptyBorder(6, 12, 6, 12)));

        phoneField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        phoneField.setBackground(CARD_BG);
        phoneField.setBorder(new EmptyBorder(6, 8, 6, 8));
        phoneField.setToolTipText("Enter 9 digits starting with 9 — do not type 0 or +251 (e.g., 923 232 322)");

        phoneInputBox.setBackground(CARD_BG);
        phoneInputBox.setBorder(new LineBorder(BORDER_COLOR, 1));
        phoneInputBox.add(prefixLabel, BorderLayout.WEST);
        phoneInputBox.add(phoneField, BorderLayout.CENTER);
    }

    private void addReadOnlyPair(
            JPanel panel, GridBagConstraints gbc, int row, int colPair, String label, JLabel value) {
        gbc.gridy = row;
        gbc.gridx = colPair * 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(6, colPair == 0 ? 0 : 36, 6, 12);
        JLabel keyLabel = new JLabel(label);
        keyLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        keyLabel.setForeground(TEXT_MUTED);
        panel.add(keyLabel, gbc);

        gbc.gridx = colPair * 2 + 1;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(6, 0, 6, 12);
        panel.add(value, gbc);
    }

    private void addFormRow(
            JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field, String hint) {
        gbc.gridy = row * 2;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(8, 0, 2, 18);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(field, gbc);

        gbc.gridy = row * 2 + 1;
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hintLabel.setForeground(TEXT_MUTED);
        panel.add(hintLabel, gbc);
    }

    private JPanel createCard(String heading) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 22, 18, 22)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        return card;
    }

    private JLabel createValueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JTextArea createMessageArea() {
        JTextArea area = new JTextArea(" ");
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 8, 6, 8)));
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 20, 9, 20));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(PRIMARY_COLOR);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(184, 196, 212), 1),
                new EmptyBorder(8, 16, 8, 16)));
        return button;
    }

    private void styleBadge(boolean complete) {
        if (complete) {
            statusBadge.setText("Profile Complete");
            statusBadge.setBackground(SUCCESS_BG);
            statusBadge.setForeground(SUCCESS_TEXT);
        } else {
            statusBadge.setText("Profile Incomplete");
            statusBadge.setBackground(WARNING_BG);
            statusBadge.setForeground(WARNING_TEXT);
        }
    }

    private void wireButtons() {
        saveButton.addActionListener(e -> {
            if (onSaveListener != null) {
                onSaveListener.run();
            }
        });
        reloadButton.addActionListener(e -> {
            if (onResetListener != null) {
                onResetListener.run();
            }
        });
        backButton.addActionListener(e -> {
            if (onBackListener != null) {
                onBackListener.run();
            }
        });
    }

    public void displayProfile(CustomerProfileView view) {
        if (view == null) {
            return;
        }

        usernameValue.setText(nullSafe(view.getUsername(), "-"));
        roleValue.setText(view.getRole() != null ? view.getRole().name() : "-");

        String status = nullSafe(view.getStatus(), "-");
        accountStatusValue.setText(status);
        accountStatusValue.setFont(new Font("SansSerif", Font.BOLD, 13));
        accountStatusValue.setForeground(
                "ACTIVE".equalsIgnoreCase(status) ? SUCCESS_TEXT : ERROR_TEXT);

        memberSinceValue.setText(formatDateTime(view.getUserCreatedAt(), "-"));
        lastLoginValue.setText(formatDateTime(view.getLastLoginAt(), "First session"));

        Customer customer = view.getCustomer();
        if (customer == null) {
            customerIdValue.setText("Not assigned yet");
            updatedAtValue.setText("Not saved yet");
            fullNameField.setText("");
            phoneField.setText("");
            emailField.setText("");
            addressArea.setText("");
        } else {
            customerIdValue.setText(
                    customer.getCustomerId() != null ? String.valueOf(customer.getCustomerId()) : "Pending");
            updatedAtValue.setText(formatDateTime(customer.getUpdatedAt(), "-"));
            fullNameField.setText(nullSafe(customer.getFullName(), ""));
            phoneField.setText(CustomerService.formatPhoneAfterCountryCode(customer.getPhone()));
            emailField.setText(nullSafe(customer.getEmail(), ""));
            addressArea.setText(nullSafe(customer.getAddress(), ""));
        }

        boolean complete = view.isProfileComplete();
        styleBadge(complete);

        if (!complete) {
            showStatusMessage("Complete your details above and click Save Changes.", MessageType.INFO);
        } else {
            messageArea.setText(" ");
        }
    }

    public void showStatusMessage(String message, MessageType type) {
        messageArea.setText(message == null || message.isEmpty() ? " " : message);
        if (type == MessageType.SUCCESS) {
            messageArea.setForeground(SUCCESS_TEXT);
        } else if (type == MessageType.ERROR) {
            messageArea.setForeground(ERROR_TEXT);
        } else {
            messageArea.setForeground(INFO_TEXT);
        }
        revalidate();
        repaint();
    }

    public void scrollToTop() {
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    public void setBusy(boolean busy) {
        fullNameField.setEnabled(!busy);
        phoneField.setEnabled(!busy);
        phoneField.setBackground(busy ? DISABLED_BG : CARD_BG);
        phoneInputBox.setBackground(busy ? DISABLED_BG : CARD_BG);
        emailField.setEnabled(!busy);
        addressArea.setEnabled(!busy);
        saveButton.setEnabled(!busy);
        reloadButton.setEnabled(!busy);
        backButton.setEnabled(!busy);
    }

    public String getFullNameInput() {
        return fullNameField.getText();
    }

    public String getPhoneInput() {
        return phoneField.getText();
    }

    public String getEmailInput() {
        return emailField.getText();
    }

    public String getAddressInput() {
        return addressArea.getText();
    }

    public void setOnSaveListener(Runnable onSaveListener) {
        this.onSaveListener = onSaveListener;
    }

    public void setOnResetListener(Runnable onResetListener) {
        this.onResetListener = onResetListener;
    }

    public void setOnBackListener(Runnable onBackListener) {
        this.onBackListener = onBackListener;
        backButton.setVisible(onBackListener != null);
    }

    private String nullSafe(String value, String fallback) {
        return value == null ? fallback : value;
    }

    private String formatDateTime(LocalDateTime dateTime, String fallback) {
        return dateTime == null ? fallback : DATE_TIME_FORMAT.format(dateTime);
    }

    /** Keeps content centered at a readable max width and pinned to the top inside a JScrollPane. */
    private static final class CenteredContainer extends JPanel implements Scrollable {
        private final JComponent child;
        private final int maxWidth;
        private final int padX;
        private final int padY;

        CenteredContainer(JComponent child, int maxWidth, int padX, int padY) {
            super(null);
            this.child = child;
            this.maxWidth = maxWidth;
            this.padX = padX;
            this.padY = padY;
            setBackground(BG_COLOR);
            add(child);
        }

        @Override
        public void doLayout() {
            int availableWidth = Math.max(0, getWidth() - padX * 2);
            int childWidth = Math.min(availableWidth, maxWidth);
            int childHeight = child.getPreferredSize().height;
            int x = (getWidth() - childWidth) / 2;
            child.setBounds(x, padY, childWidth, childHeight);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension pref = child.getPreferredSize();
            return new Dimension(
                    Math.min(pref.width, maxWidth) + padX * 2,
                    pref.height + padY * 2);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
