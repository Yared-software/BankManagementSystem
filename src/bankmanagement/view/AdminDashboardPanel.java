package bankmanagement.view;

import bankmanagement.model.User;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class AdminDashboardPanel extends JPanel {

    public AdminDashboardPanel(User currentUser, Runnable onLogout) {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("Administrator Dashboard");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        header.add(title, BorderLayout.WEST);

        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> onLogout.run());
        header.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Staff Management", new StaffManagementPanel(currentUser));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
