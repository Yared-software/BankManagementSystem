package bankmanagement.view;

import bankmanagement.model.Staff;
import bankmanagement.model.User;
import bankmanagement.service.AdminStaffService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Staff Management interface for administrators. */
public class StaffManagementPanel extends JPanel {

    private final AdminStaffService service = new AdminStaffService();
    private final User currentUser;
    private final JTextField searchField = new JTextField(20);
    private JTable staffTable;
    private DefaultTableModel tableModel;

    public StaffManagementPanel(User currentUser) {
        if (currentUser == null) {
            throw new IllegalArgumentException(
                    "Administrator user cannot be null.");
        }
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createHeader();
        createStaffTable();
        createButtonPanel();
        loadStaff();
    }

    private void createHeader() {
        JLabel title = new JLabel("Staff Management");
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchStaff());
        searchField.addActionListener(e -> searchStaff());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadStaff();
        });

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        search.add(new JLabel("Search Staff:"));
        search.add(searchField);
        search.add(searchButton);
        search.add(refreshButton);

        JPanel header = new JPanel(new BorderLayout(5, 10));
        header.add(title, BorderLayout.NORTH);
        header.add(search, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
    }

    private void createStaffTable() {
        String[] columns = {"Staff ID", "User ID", "Employee Number",
            "Department", "Job Title", "Employment Status", "Hired Date"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        staffTable = new JTable(tableModel);
        staffTable.setRowHeight(28);
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        staffTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(staffTable), BorderLayout.CENTER);
    }

    private void createButtonPanel() {
        JButton addButton = new JButton("Add Staff");
        JButton updateButton = new JButton("Update Staff");
        JButton deactivateButton = new JButton("Deactivate Staff");

        addButton.addActionListener(e -> addStaff());
        updateButton.addActionListener(e -> updateStaff());
        deactivateButton.addActionListener(e -> deactivateStaff());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deactivateButton);
        add(panel, BorderLayout.SOUTH);
    }

    private void loadStaff() {
        try {
            displayStaff(service.listStaff(currentUser));
        } catch (Exception e) {
            showError("Could not load staff: " + e.getMessage());
        }
    }

    private void displayStaff(List<Staff> staffList) {
        tableModel.setRowCount(0);
        for (Staff s : staffList) {
            tableModel.addRow(new Object[]{s.getStaffId(), s.getUserId(),
                s.getEmployeeNumber(), s.getDepartment(), s.getJobTitle(),
                s.getEmploymentStatus(), s.getHiredAt()});
        }
    }

    private void searchStaff() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showError("Please enter a search keyword.");
            return;
        }
        try {
            List<Staff> results = service.searchStaff(currentUser, keyword);
            displayStaff(results);
            if (results.isEmpty()) {
                showMessage("No matching staff found.");
            }
        } catch (Exception e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private void addStaff() {
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField employee = new JTextField();
        JTextField department = new JTextField();
        JTextField jobTitle = new JTextField();
        JTextField hired = new JTextField(LocalDate.now().toString());

        Object[] form = {
            "Username:", username,
            "Temporary Password:", password,
            "Employee Number:", employee,
            "Department:", department,
            "Job Title:", jobTitle,
            "Hired Date (YYYY-MM-DD):", hired
        };

        // The form opens again after an error, keeping the typed values.
        while (JOptionPane.showConfirmDialog(this, form, "Add Staff",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                Staff staff = new Staff();
                staff.setEmployeeNumber(employee.getText());
                staff.setDepartment(department.getText());
                staff.setJobTitle(jobTitle.getText());

                String date = hired.getText().trim();
                if (!date.isEmpty()) {
                    staff.setHiredAt(LocalDate.parse(date));
                }

                service.createStaff(currentUser, staff,
                        username.getText(),
                        new String(password.getPassword()));

                showMessage("Staff added successfully!");
                loadStaff();
                return;

            } catch (DateTimeParseException e) {
                showError("Use the date format YYYY-MM-DD.");
            } catch (Exception e) {
                showError("Could not add staff: " + e.getMessage());
            }
        }
    }

    // Returns null when no row is selected.
    private Long selectedStaffId() {
        int row = staffTable.getSelectedRow();
        if (row == -1) {
            showError("Please select a staff member first.");
            return null;
        }
        int modelRow = staffTable.convertRowIndexToModel(row);
        return Long.valueOf(tableModel.getValueAt(modelRow, 0).toString());
    }

    private void updateStaff() {
        Long staffId = selectedStaffId();
        if (staffId == null) {
            return;
        }
        try {
            Staff staff = service.getStaffDetails(currentUser, staffId);
            if (staff == null) {
                showError("Staff record not found.");
                return;
            }

            JTextField employee = new JTextField(staff.getEmployeeNumber());
            JTextField department = new JTextField(staff.getDepartment());
            JTextField jobTitle = new JTextField(staff.getJobTitle());

            Object[] form = {
                "Employee Number:", employee,
                "Department:", department,
                "Job Title:", jobTitle
            };

            if (JOptionPane.showConfirmDialog(this, form,
                    "Update Staff Information",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }

            staff.setEmployeeNumber(employee.getText());
            staff.setDepartment(department.getText());
            staff.setJobTitle(jobTitle.getText());

            if (service.updateStaff(currentUser, staff)) {
                showMessage("Staff updated successfully!");
                loadStaff();
            } else {
                showError("Staff update failed.");
            }
        } catch (Exception e) {
            showError("Update failed: " + e.getMessage());
        }
    }

    private void deactivateStaff() {
        Long staffId = selectedStaffId();
        if (staffId == null) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this,
                "Are you sure you want to deactivate this staff member?",
                "Confirm Deactivation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (service.deactivateStaff(currentUser, staffId)) {
                showMessage("Staff deactivated successfully!");
                loadStaff();
            } else {
                showError("Staff deactivation failed.");
            }
        } catch (Exception e) {
            showError("Deactivation failed: " + e.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Staff Management", JOptionPane.ERROR_MESSAGE);
    }
}