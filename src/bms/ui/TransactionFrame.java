package bms.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import bms.dao.TransactionDAO;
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
        setResizable(false);

        txtAccountNo = new JTextField(24);
        UI.placeholder(txtAccountNo, "ACC1001");
        txtTargetAccountNo = new JTextField(24);
        UI.placeholder(txtTargetAccountNo, "Only needed for transfers");
        txtAmount = new JTextField(24);
        UI.placeholder(txtAmount, "0.00");
        txtDescription = new JTextField(24);
        UI.placeholder(txtDescription, "Optional");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UI.cardBorder());
        UI.field(form, "ACCOUNT NUMBER", txtAccountNo, 0, 0, 1);
        UI.field(form, "TARGET ACCOUNT (TRANSFERS)", txtTargetAccountNo, 0, 1, 1);
        UI.field(form, "AMOUNT", txtAmount, 0, 2, 1);
        UI.field(form, "DESCRIPTION", txtDescription, 0, 3, 1);

        btnDeposit = UI.primary("Deposit");
        btnDeposit.setBackground(UI.GREEN);
        btnWithdraw = UI.primary("Withdraw");
        btnWithdraw.setBackground(UI.RED);
        btnTransfer = UI.primary("Transfer");
        btnBack = UI.button("Back");
        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 0));
        actions.setOpaque(false);
        actions.add(btnDeposit);
        actions.add(btnWithdraw);
        actions.add(btnTransfer);
        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        btnPanel.setOpaque(false);
        btnPanel.add(actions);
        btnPanel.add(btnBack);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UI.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        content.add(form, BorderLayout.CENTER);
        content.add(btnPanel, BorderLayout.SOUTH);

        btnDeposit.addActionListener(e -> btnDepositActionPerformed());
        btnWithdraw.addActionListener(e -> btnWithdrawActionPerformed());
        btnTransfer.addActionListener(e -> btnTransferActionPerformed());
        btnBack.addActionListener(e -> navigateBack());

        add(UI.header("Transaction", "Deposit, withdraw or transfer money", null), BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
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
