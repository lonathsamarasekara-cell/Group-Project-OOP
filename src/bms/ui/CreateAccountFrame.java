package bms.ui;

import bms.dao.AccountDAO;
import bms.dao.UserDAO;
import bms.model.Account;
import bms.model.User;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class CreateAccountFrame extends JFrame {

    private final User adminUser;
    private final UserDAO userDAO = new UserDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    private JCheckBox chkExistingCustomer;
    private JComboBox<User> cmbExistingCustomer;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextField txtAccountNo;
    private JComboBox<String> cmbAccountType;
    private JTextField txtInitialDeposit;
    private JButton btnCreate;
    private JButton btnBack;

    public CreateAccountFrame(User adminUser) {
        this.adminUser = adminUser;
        initComponents();
        loadInitialData();
    }

    private void initComponents() {
        setTitle("Create Customer & Bank Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        chkExistingCustomer = new JCheckBox("Use Existing Customer");
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(chkExistingCustomer, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Select Customer:"), gbc);
        cmbExistingCustomer = new JComboBox<>();
        cmbExistingCustomer.setEnabled(false);
        gbc.gridx = 1;
        panel.add(cmbExistingCustomer, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        txtPassword = new JPasswordField(18);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridy = 4; gbc.gridx = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        txtFullName = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtFullName, gbc);

        gbc.gridy = 5; gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtEmail, gbc);

        gbc.gridy = 6; gbc.gridx = 0;
        panel.add(new JLabel("Phone:"), gbc);
        txtPhone = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtPhone, gbc);

        gbc.gridy = 7; gbc.gridx = 0;
        panel.add(new JLabel("Account Number:"), gbc);
        txtAccountNo = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtAccountNo, gbc);

        gbc.gridy = 8; gbc.gridx = 0;
        panel.add(new JLabel("Account Type:"), gbc);
        cmbAccountType = new JComboBox<>(new String[]{"SAVINGS", "CHECKING"});
        gbc.gridx = 1;
        panel.add(cmbAccountType, gbc);

        gbc.gridy = 9; gbc.gridx = 0;
        panel.add(new JLabel("Initial Deposit:"), gbc);
        txtInitialDeposit = new JTextField("0.00", 18);
        gbc.gridx = 1;
        panel.add(txtInitialDeposit, gbc);

        JPanel btnPanel = new JPanel();
        btnCreate = new JButton("Create Account");
        btnBack = new JButton("Back");
        btnPanel.add(btnCreate);
        btnPanel.add(btnBack);

        gbc.gridy = 10; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        chkExistingCustomer.addActionListener(e -> toggleCustomerFields());
        btnCreate.addActionListener(e -> btnCreateActionPerformed());
        btnBack.addActionListener(e -> {
            new AdminDashboardFrame(adminUser).setVisible(true);
            this.dispose();
        });

        add(panel);
    }

    private void loadInitialData() {
        try {
            txtAccountNo.setText(accountDAO.generateNextAccountNumber());
            List<User> customers = userDAO.getAllCustomers();
            for (User u : customers) {
                cmbExistingCustomer.addItem(u);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading form data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleCustomerFields() {
        boolean existing = chkExistingCustomer.isSelected();
        cmbExistingCustomer.setEnabled(existing);
        txtUsername.setEnabled(!existing);
        txtPassword.setEnabled(!existing);
        txtFullName.setEnabled(!existing);
        txtEmail.setEnabled(!existing);
        txtPhone.setEnabled(!existing);
    }

    private void btnCreateActionPerformed() {
        String accountNo = txtAccountNo.getText().trim();
        String accountType = (String) cmbAccountType.getSelectedItem();
        BigDecimal initialDeposit;

        if (accountNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Account number is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            initialDeposit = new BigDecimal(txtInitialDeposit.getText().trim());
            if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this, "Initial deposit cannot be negative.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric initial deposit.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int userId;
            if (chkExistingCustomer.isSelected()) {
                User selected = (User) cmbExistingCustomer.getSelectedItem();
                if (selected == null) {
                    JOptionPane.showMessageDialog(this, "No existing customer selected.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                userId = selected.getUserId();
            } else {
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword());
                String fullName = txtFullName.getText().trim();
                String email = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();

                if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Username, password, full name, and email are required.",
                            "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.usernameExists(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.emailExists(email)) {
                    JOptionPane.showMessageDialog(this, "Email already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                User newUser = new User();
                newUser.setUsername(username);
                newUser.setFullName(fullName);
                newUser.setEmail(email);
                newUser.setPhone(phone);
                newUser.setRole("CUSTOMER");
                newUser.setStatus("ACTIVE");
                userId = userDAO.createUser(newUser, password);
            }

            Account acc = new Account();
            acc.setAccountNumber(accountNo);
            acc.setUserId(userId);
            acc.setAccountType(accountType);
            acc.setBalance(initialDeposit);
            acc.setStatus("ACTIVE");

            if (accountDAO.createAccount(acc)) {
                JOptionPane.showMessageDialog(this, "Account " + accountNo + " created successfully!");
                new AdminDashboardFrame(adminUser).setVisible(true);
                this.dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
