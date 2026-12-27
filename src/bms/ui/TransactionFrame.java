package bms.ui;

import bms.dao.AccountDAO;
import bms.dao.TransactionDAO;
import bms.model.Account;
import bms.model.User;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TransactionFrame extends JFrame {

    private final User currentUser;
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    private JTextField txtAccountNo;
    private JTextField txtTargetAccountNo;
    private JTextField txtAmount;
    private JTextField txtDescription;
    private JButton btnDeposit;
    private JButton btnWithdraw;
    private JButton btnTransfer;
    private JButton btnBack;

    public TransactionFrame(User currentUser, String initialAccountNo) {
        this.currentUser = currentUser;
        initComponents();
        if (initialAccountNo != null && !initialAccountNo.isEmpty()) {
            txtAccountNo.setText(initialAccountNo);
        }
    }

    private void initComponents() {
        setTitle("Perform Transaction");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 320);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0; gbc.gridx = 0;
        panel.add(new JLabel("Account Number:"), gbc);
        txtAccountNo = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtAccountNo, gbc);

        gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Target Account (Transfers):"), gbc);
        txtTargetAccountNo = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtTargetAccountNo, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Amount:"), gbc);
        txtAmount = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtAmount, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        panel.add(new JLabel("Description:"), gbc);
        txtDescription = new JTextField(18);
        gbc.gridx = 1;
        panel.add(txtDescription, gbc);

        JPanel btnPanel = new JPanel();
        btnDeposit = new JButton("Deposit");
        btnWithdraw = new JButton("Withdraw");
        btnTransfer = new JButton("Transfer");
        btnBack = new JButton("Back");
        btnPanel.add(btnDeposit);
        btnPanel.add(btnWithdraw);
        btnPanel.add(btnTransfer);
        btnPanel.add(btnBack);

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        btnDeposit.addActionListener(e -> btnDepositActionPerformed());
        btnWithdraw.addActionListener(e -> btnWithdrawActionPerformed());
        btnTransfer.addActionListener(e -> btnTransferActionPerformed());
        btnBack.addActionListener(e -> navigateBack());

        add(panel);
    }

    private BigDecimal parseValidAmount() {
        try {
            BigDecimal amount = new BigDecimal(txtAmount.getText().trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than zero.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            return amount;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
    private boolean canUseAccount(String accNo) {
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            return true;
        }
        try {
            Account acc = accountDAO.getAccountByNumber(accNo);
            if (acc != null && acc.getUserId() == currentUser.getUserId()) {
                return true;
            }
            JOptionPane.showMessageDialog(this, "You can only withdraw or transfer from your own account.",
                    "Not Allowed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private void btnDepositActionPerformed() {
        String accNo = txtAccountNo.getText().trim();
        if (accNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Account Number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BigDecimal amount = parseValidAmount();
        if (amount == null) return;

        try {
            transactionDAO.deposit(accNo, amount, txtDescription.getText());
            JOptionPane.showMessageDialog(this, "Deposit of " + amount + " to " + accNo + " successful!");
            txtAmount.setText("");
            txtDescription.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaction Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnWithdrawActionPerformed() {
        String accNo = txtAccountNo.getText().trim();
        if (accNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an Account Number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!canUseAccount(accNo)) return;
        BigDecimal amount = parseValidAmount();
        if (amount == null) return;

        try {
            transactionDAO.withdraw(accNo, amount, txtDescription.getText());
            JOptionPane.showMessageDialog(this, "Withdrawal of " + amount + " from " + accNo + " successful!");
            txtAmount.setText("");
            txtDescription.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transaction Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnTransferActionPerformed() {
        String fromAcc = txtAccountNo.getText().trim();
        String toAcc = txtTargetAccountNo.getText().trim();
        if (fromAcc.isEmpty() || toAcc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Both source and target account numbers are required for a transfer.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!canUseAccount(fromAcc)) return;
        BigDecimal amount = parseValidAmount();
        if (amount == null) return;

        try {
            transactionDAO.transferMoney(fromAcc, toAcc, amount, txtDescription.getText());
            JOptionPane.showMessageDialog(this, "Transferred " + amount + " from " + fromAcc + " to " + toAcc + "!");
            txtAmount.setText("");
            txtDescription.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Transfer Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void navigateBack() {
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            new AdminDashboardFrame(currentUser).setVisible(true);
        } else {
            new CustomerDashboardFrame(currentUser).setVisible(true);
        }
        this.dispose();
    }
}