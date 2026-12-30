package bankmanagement.view;

import bankmanagement.model.Customer;
import bankmanagement.service.CustomerService.CustomerProfileView;
import bankmanagement.view.CustomerProfilePanel.MessageType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Landing dashboard for a logged-in customer, with built-in navigation to CustomerProfilePanel. */
public class CustomerDashboardPanel extends JPanel {

    private static final String CARD_HOME = "HOME";
    private static final String CARD_PROFILE = "PROFILE";

    private static final Color BG_COLOR = new Color(244, 246, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(217, 224, 232);
    private static final Color PRIMARY_COLOR = new Color(26, 79, 138);
    private static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color SUCCESS_TEXT = new Color(22, 101, 52);
    private static final Color WARNING_TEXT = new Color(146, 64, 14);
    private static final Color WARNING_BG = new Color(255, 248, 230);
    private static final Color WARNING_BORDER = new Color(245, 194, 107);
    private static final Color ERROR_TEXT = new Color(180, 35, 24);

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);
    private final CustomerProfilePanel profilePanel;

    private final JLabel greetingLabel = new JLabel("Welcome");
    private final JLabel statusFeedbackLabel = new JLabel(" ");
    private final JPanel incompleteBanner = new JPanel(new BorderLayout(16, 0));

    private final JLabel profileStatusValue = createCardValue("-");
    private final JLabel accountStatusValue = createCardValue("-");
    private final JLabel lastLoginValue = createCardValue("-");

    private final JButton refreshButton = createSecondaryButton("Refresh");
    private final JButton logoutButton = createSecondaryButton("Log Out");
    private final JButton completeNowButton = createPrimaryButton("Complete Profile");
    private final JButton openProfileButton = createPrimaryButton("Manage Profile");
    private final JButton openAccountsButton = createSecondaryButton("View Accounts");
    private final JButton openTransactionsButton = createSecondaryButton("View Transactions");
    private final JButton openStatementsButton = createSecondaryButton("View Statements");

    private Runnable onOpenProfileListener;
    private Runnable onRefreshListener;
    private Runnable onLogoutListener;
    private Runnable onOpenAccountsListener;
    private Runnable onOpenTransactionsListener;
    private Runnable onOpenStatementsListener;

    public CustomerDashboardPanel(CustomerProfilePanel profilePanel) {
        this.profilePanel = profilePanel;
        setLayout(new BorderLayout());
        setBackground(BG_COLOR);

        logoutButton.setVisible(false);

        cardContainer.add(buildHomeView(), CARD_HOME);
        cardContainer.add(this.profilePanel, CARD_PROFILE);

        add(cardContainer, BorderLayout.CENTER);
        wireButtons();
        showHome();
    }

    private JScrollPane buildHomeView() {
        JPanel home = new JPanel();
        home.setLayout(new BoxLayout(home, BoxLayout.Y_AXIS));
        home.setBackground(BG_COLOR);

        home.add(buildTopHeader());
        home.add(Box.createVerticalStrut(16));
        home.add(buildIncompleteBanner());
        home.add(Box.createVerticalStrut(16));
        home.add(buildSummaryCards());
        home.add(Box.createVerticalStrut(22));
        home.add(buildQuickActionsSection());
        home.add(Box.createVerticalStrut(12));

        statusFeedbackLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusFeedbackLabel.setAlignmentX(LEFT_ALIGNMENT);
        home.add(statusFeedbackLabel);

        CenteredContainer centered = new CenteredContainer(home, 960, 28, 24);
        JScrollPane scrollPane = new JScrollPane(centered);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_COLOR);
        header.setAlignmentX(LEFT_ALIGNMENT);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(BG_COLOR);

        greetingLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        greetingLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Manage your profile and access your banking services.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titles.add(greetingLabel);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(BG_COLOR);
        actions.add(refreshButton);
        actions.add(logoutButton);

        JPanel actionsCentered = new JPanel(new GridBagLayout());
        actionsCentered.setBackground(BG_COLOR);
        actionsCentered.add(actions);

        header.add(titles, BorderLayout.WEST);
        header.add(actionsCentered, BorderLayout.EAST);
        return header;
    }

    private JPanel buildIncompleteBanner() {
        incompleteBanner.setBackground(WARNING_BG);
        incompleteBanner.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(WARNING_BORDER, 1),
                new EmptyBorder(12, 16, 12, 16)));
        incompleteBanner.setAlignmentX(LEFT_ALIGNMENT);
        incompleteBanner.setVisible(false);

        JTextArea warningText = createWrappingText(
                "Your profile is incomplete. Complete your personal details before requesting bank accounts.",
                WARNING_TEXT,
                13);

        JPanel textCentered = new JPanel(new BorderLayout());
        textCentered.setBackground(WARNING_BG);
        textCentered.add(warningText, BorderLayout.CENTER);

        JPanel buttonCentered = new JPanel(new GridBagLayout());
        buttonCentered.setBackground(WARNING_BG);
        buttonCentered.add(completeNowButton);

        incompleteBanner.add(textCentered, BorderLayout.CENTER);
        incompleteBanner.add(buttonCentered, BorderLayout.EAST);
        return incompleteBanner;
    }

    private JPanel buildSummaryCards() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setBackground(BG_COLOR);
        row.setAlignmentX(LEFT_ALIGNMENT);

        row.add(createSummaryCard("Profile Status", profileStatusValue));
        row.add(createSummaryCard("Account Status", accountStatusValue));
        row.add(createSummaryCard("Last Login", lastLoginValue));
        return row;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(16, 20, 16, 20)));
        card.setPreferredSize(new Dimension(200, 96));

        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_MUTED);

        card.add(label);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        return card;
    }

    private JPanel buildQuickActionsSection() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(BG_COLOR);
        wrapper.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sectionTitle = new JLabel("Quick Actions");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setBackground(BG_COLOR);
        grid.setAlignmentX(LEFT_ALIGNMENT);

        grid.add(createActionCard(
                "My Profile",
                "View account info and update your full name, phone, email, and address.",
                openProfileButton));
        grid.add(createActionCard(
                "My Bank Accounts",
                "Request a Savings or Current account and view approved balances.",
                openAccountsButton));
        grid.add(createActionCard(
                "Transactions",
                "Deposit, withdraw, or transfer funds between accounts.",
                openTransactionsButton));
        grid.add(createActionCard(
                "Account Statements",
                "Review account history and download transaction reports.",
                openStatementsButton));

        wrapper.add(sectionTitle);
        wrapper.add(Box.createVerticalStrut(10));
        wrapper.add(grid);
        return wrapper;
    }

    private JPanel createActionCard(String title, String description, JButton button) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 20, 18, 20)));
        card.setPreferredSize(new Dimension(340, 166));

        JPanel text = new JPanel(new BorderLayout(0, 8));
        text.setBackground(CARD_BG);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLabel.setForeground(TEXT_PRIMARY);

        JTextArea descArea = createWrappingText(description, TEXT_MUTED, 12);

        text.add(titleLabel, BorderLayout.NORTH);
        text.add(descArea, BorderLayout.CENTER);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnWrap.setBackground(CARD_BG);
        btnWrap.add(button);

        card.add(text, BorderLayout.CENTER);
        card.add(btnWrap, BorderLayout.SOUTH);
        return card;
    }

    private JTextArea createWrappingText(String text, Color color, int fontSize) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    private JLabel createCardValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setForeground(TEXT_PRIMARY);
        return label;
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
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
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
                new EmptyBorder(7, 14, 7, 14)));
        return button;
    }

    private void wireButtons() {
        openProfileButton.addActionListener(e -> triggerOpenProfile());
        completeNowButton.addActionListener(e -> triggerOpenProfile());

        refreshButton.addActionListener(e -> {
            if (onRefreshListener != null) {
                onRefreshListener.run();
            }
        });
        logoutButton.addActionListener(e -> {
            if (onLogoutListener != null) {
                onLogoutListener.run();
            }
        });
        openAccountsButton.addActionListener(e ->
                runOrShowNotice(onOpenAccountsListener, "Bank Accounts"));
        openTransactionsButton.addActionListener(e ->
                runOrShowNotice(onOpenTransactionsListener, "Transactions"));
        openStatementsButton.addActionListener(e ->
                runOrShowNotice(onOpenStatementsListener, "Account Statements"));
    }

    private void triggerOpenProfile() {
        if (onOpenProfileListener != null) {
            onOpenProfileListener.run();
        } else {
            showProfile();
        }
    }

    private void runOrShowNotice(Runnable listener, String moduleName) {
        if (listener != null) {
            listener.run();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    moduleName + " will be linked here once that module is integrated.",
                    moduleName,
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void displayProfile(CustomerProfileView view) {
        if (view == null) {
            return;
        }

        Customer customer = view.getCustomer();
        String displayName = (customer != null
                && customer.getFullName() != null
                && !customer.getFullName().trim().isEmpty())
                ? customer.getFullName().trim()
                : view.getUsername();

        greetingLabel.setText("Welcome, " + displayName + "!");

        boolean complete = view.isProfileComplete();
        incompleteBanner.setVisible(!complete);
        profileStatusValue.setText(complete ? "Complete" : "Incomplete");
        profileStatusValue.setForeground(complete ? SUCCESS_TEXT : WARNING_TEXT);

        String status = view.getStatus() == null ? "-" : view.getStatus();
        accountStatusValue.setText(status);
        accountStatusValue.setForeground(
                "ACTIVE".equalsIgnoreCase(status) ? SUCCESS_TEXT : ERROR_TEXT);

        lastLoginValue.setText(formatDateTime(view.getLastLoginAt(), "First session"));
        statusFeedbackLabel.setText(" ");
        revalidate();
    }

    public void showStatusMessage(String message, MessageType type) {
        statusFeedbackLabel.setText(message == null || message.isEmpty() ? " " : message);
        if (type == MessageType.SUCCESS) {
            statusFeedbackLabel.setForeground(SUCCESS_TEXT);
        } else if (type == MessageType.ERROR) {
            statusFeedbackLabel.setForeground(ERROR_TEXT);
        } else {
            statusFeedbackLabel.setForeground(PRIMARY_COLOR);
        }
    }

    public void showHome() {
        cardLayout.show(cardContainer, CARD_HOME);
    }

    public void showProfile() {
        profilePanel.scrollToTop();
        cardLayout.show(cardContainer, CARD_PROFILE);
    }

    public void setBusy(boolean busy) {
        refreshButton.setEnabled(!busy);
        logoutButton.setEnabled(!busy);
        completeNowButton.setEnabled(!busy);
        openProfileButton.setEnabled(!busy);
    }

    public void setOnOpenProfileListener(Runnable onOpenProfileListener) {
        this.onOpenProfileListener = onOpenProfileListener;
    }

    public void setOnRefreshListener(Runnable onRefreshListener) {
        this.onRefreshListener = onRefreshListener;
    }

    public void setOnLogoutListener(Runnable onLogoutListener) {
        this.onLogoutListener = onLogoutListener;
        logoutButton.setVisible(onLogoutListener != null);
    }

    public void setOnOpenAccountsListener(Runnable onOpenAccountsListener) {
        this.onOpenAccountsListener = onOpenAccountsListener;
    }

    public void setOnOpenTransactionsListener(Runnable onOpenTransactionsListener) {
        this.onOpenTransactionsListener = onOpenTransactionsListener;
    }

    public void setOnOpenStatementsListener(Runnable onOpenStatementsListener) {
        this.onOpenStatementsListener = onOpenStatementsListener;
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
