package bms.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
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
    private JTextField txtNicNumber;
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
        setResizable(false);

        chkExistingCustomer = new JCheckBox("Use Existing Customer");
        chkExistingCustomer.setOpaque(false);
        cmbExistingCustomer = new JComboBox<>();
        cmbExistingCustomer.setEnabled(false);
        txtUsername = new JTextField(18);
        txtPassword = new JPasswordField(18);
        txtFullName = new JTextField(18);
        txtNicNumber = new JTextField(18);
        UI.placeholder(txtNicNumber, "199912345678 or 991234567V");
        txtEmail = new JTextField(18);
        UI.placeholder(txtEmail, "name@example.com");
        txtPhone = new JTextField(18);
        UI.placeholder(txtPhone, "07XXXXXXXX");
        txtAccountNo = new JTextField(18);
        cmbAccountType = new JComboBox<>(new String[]{"SAVINGS", "CURRENT"});
        txtInitialDeposit = new JTextField("0.00", 18);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UI.cardBorder());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 4, 4, 8);
        form.add(chkExistingCustomer, gbc);
        UI.field(form, "SELECT CUSTOMER", cmbExistingCustomer, 0, 1, 2);
        UI.field(form, "USERNAME", txtUsername, 0, 2, 1);
        UI.field(form, "PASSWORD", txtPassword, 1, 2, 1);
        UI.field(form, "FULL NAME", txtFullName, 0, 3, 1);
        UI.field(form, "NIC NUMBER", txtNicNumber, 1, 3, 1);
        UI.field(form, "EMAIL", txtEmail, 0, 4, 1);
        UI.field(form, "PHONE", txtPhone, 1, 4, 1);
        UI.field(form, "ACCOUNT NUMBER", txtAccountNo, 0, 5, 1);
        UI.field(form, "ACCOUNT TYPE", cmbAccountType, 1, 5, 1);
        UI.field(form, "INITIAL DEPOSIT", txtInitialDeposit, 0, 6, 2);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnCreate = UI.primary("Create Account");
        btnBack = UI.button("Back");
        btnPanel.add(btnBack);
        btnPanel.add(btnCreate);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UI.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        content.add(form, BorderLayout.CENTER);
        content.add(btnPanel, BorderLayout.SOUTH);

        chkExistingCustomer.addActionListener(e -> toggleCustomerFields());
        btnCreate.addActionListener(e -> btnCreateActionPerformed());
        btnBack.addActionListener(e -> {
            new AdminDashboardFrame(adminUser).setVisible(true);
            this.dispose();
        });

        add(UI.header("New Account", "Create a customer and bank account", null), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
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
        txtNicNumber.setEnabled(!existing);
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
                String nicNumber = txtNicNumber.getText().trim().toUpperCase();
                String email = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();

                if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || nicNumber.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Username, password, full name, NIC number, and email are required.",
                            "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!nicNumber.matches("^(\\d{9}[VX]|\\d{12})$")) {
                    JOptionPane.showMessageDialog(this, "Enter a valid NIC number (e.g., 991234567V or 199912345678).",
                            "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.usernameExists(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.nicExists(nicNumber)) {
                    JOptionPane.showMessageDialog(this, "NIC number already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (userDAO.emailExists(email)) {
                    JOptionPane.showMessageDialog(this, "Email already exists.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                User newUser = new User();
                newUser.setUsername(username);
                newUser.setFullName(fullName);
                newUser.setNicNumber(nicNumber);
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
