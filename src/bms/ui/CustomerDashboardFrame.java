package bms.ui;

import bms.dao.AccountDAO;
import bms.model.Account;
import bms.model.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CustomerDashboardFrame extends JFrame {

    private final User currentUser;
    private final AccountDAO accountDAO = new AccountDAO();

    private JTable tblMyAccounts;
    private DefaultTableModel accountsModel;
    private JLabel lblTotalBalance;
    private JButton btnTransaction;
    private JButton btnViewHistory;
    private JButton btnRefresh;
    private JButton btnLogout;

    public CustomerDashboardFrame(User currentUser) {
        this.currentUser = currentUser;
        initComponents();
        loadMyAccountsTable();
    }

    private void initComponents() {
        setTitle("Customer Dashboard - Bank Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(740, 420);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblWelcome = new JLabel("Welcome, " + currentUser.getFullName());
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogout = new JButton("Logout");
        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);
        root.add(topPanel, BorderLayout.NORTH);

        accountsModel = new DefaultTableModel(
                new Object[]{"ID", "Account No", "Type", "Balance", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblMyAccounts = new JTable(accountsModel);
        tblMyAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(new JScrollPane(tblMyAccounts), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnTransaction = new JButton("Deposit / Withdraw / Transfer");
        btnViewHistory = new JButton("Transaction History");
        btnRefresh = new JButton("Refresh");
        actionsPanel.add(btnTransaction);
        actionsPanel.add(btnViewHistory);
        actionsPanel.add(btnRefresh);

        lblTotalBalance = new JLabel("Total Balance: 0.00");
        lblTotalBalance.setFont(new Font("Segoe UI", Font.BOLD, 14));

        bottomPanel.add(actionsPanel, BorderLayout.WEST);
        bottomPanel.add(lblTotalBalance, BorderLayout.EAST);
        root.add(bottomPanel, BorderLayout.SOUTH);

        btnTransaction.addActionListener(e -> {
            int row = tblMyAccounts.getSelectedRow();
            String accNo = row >= 0 ? accountsModel.getValueAt(row, 1).toString() : "";
            new TransactionFrame(currentUser, accNo).setVisible(true);
            this.dispose();
        });

        btnViewHistory.addActionListener(e -> btnViewHistoryActionPerformed());
        btnRefresh.addActionListener(e -> loadMyAccountsTable());

        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        add(root);
    }

    public final void loadMyAccountsTable() {
        accountsModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(currentUser.getUserId());
            for (Account acc : accounts) {
                accountsModel.addRow(new Object[]{
                    acc.getAccountId(),
                    acc.getAccountNumber(),
                    acc.getAccountType(),
                    acc.getBalance(),
                    acc.getStatus()
                });
                total = total.add(acc.getBalance());
            }
            lblTotalBalance.setText("Total Balance: " + total.toPlainString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnViewHistoryActionPerformed() {
        int row = tblMyAccounts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int accountId = (int) accountsModel.getValueAt(row, 0);
        String accountNo = accountsModel.getValueAt(row, 1).toString();
        new HistoryFrame(accountId, accountNo).setVisible(true);
    }
}
