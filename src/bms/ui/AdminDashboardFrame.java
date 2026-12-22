package bms.ui;

import bms.dao.AccountDAO;
import bms.model.Account;
import bms.model.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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

public class AdminDashboardFrame extends JFrame {

    private final User adminUser;
    private final AccountDAO accountDAO = new AccountDAO();

    private JTable tblAccounts;
    private DefaultTableModel accountsModel;
    private JButton btnCreateAccount;
    private JButton btnToggleStatus;
    private JButton btnViewHistory;
    private JButton btnTransaction;
    private JButton btnRefresh;
    private JButton btnLogout;

    public AdminDashboardFrame(User adminUser) {
        this.adminUser = adminUser;
        initComponents();
        loadAccountsTable();
    }

    private void initComponents() {
        setTitle("Admin Dashboard - Bank Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 480);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblWelcome = new JLabel("Welcome, " + adminUser.getFullName() + " (Admin)");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogout = new JButton("Logout");
        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);
        root.add(topPanel, BorderLayout.NORTH);

        accountsModel = new DefaultTableModel(
                new Object[]{"ID", "Account No", "Customer Name", "Type", "Balance", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAccounts = new JTable(accountsModel);
        tblAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(new JScrollPane(tblAccounts), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnCreateAccount = new JButton("Create Account");
        btnToggleStatus = new JButton("Freeze / Activate");
        btnTransaction = new JButton("Perform Transaction");
        btnViewHistory = new JButton("View History");
        btnRefresh = new JButton("Refresh");

        bottomPanel.add(btnCreateAccount);
        bottomPanel.add(btnToggleStatus);
        bottomPanel.add(btnTransaction);
        bottomPanel.add(btnViewHistory);
        bottomPanel.add(btnRefresh);
        root.add(bottomPanel, BorderLayout.SOUTH);

        btnCreateAccount.addActionListener(e -> {
            new CreateAccountFrame(adminUser).setVisible(true);
            this.dispose();
        });

        btnToggleStatus.addActionListener(e -> btnToggleStatusActionPerformed());

        btnTransaction.addActionListener(e -> {
            String selectedAcc = getSelectedAccountNumber();
            new TransactionFrame(adminUser, selectedAcc).setVisible(true);
            this.dispose();
        });

        btnViewHistory.addActionListener(e -> btnViewHistoryActionPerformed());
        btnRefresh.addActionListener(e -> loadAccountsTable());

        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        add(root);
    }

    public final void loadAccountsTable() {
        accountsModel.setRowCount(0);
        try {
            List<Account> accounts = accountDAO.getAllAccountsWithOwners();
            for (Account acc : accounts) {
                accountsModel.addRow(new Object[]{
                    acc.getAccountId(),
                    acc.getAccountNumber(),
                    acc.getOwnerFullName(),
                    acc.getAccountType(),
                    acc.getBalance(),
                    acc.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading accounts: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedAccountNumber() {
        int row = tblAccounts.getSelectedRow();
        return row >= 0 ? accountsModel.getValueAt(row, 1).toString() : "";
    }

    private void btnToggleStatusActionPerformed() {
        int row = tblAccounts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int accountId = (int) accountsModel.getValueAt(row, 0);
        String currentStatus = accountsModel.getValueAt(row, 5).toString();
        String nextStatus = "ACTIVE".equals(currentStatus) ? "FROZEN" : "ACTIVE";

        try {
            if (accountDAO.updateAccountStatus(accountId, nextStatus)) {
                loadAccountsTable();
                JOptionPane.showMessageDialog(this, "Account status updated to " + nextStatus + ".");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnViewHistoryActionPerformed() {
        int row = tblAccounts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account to view its history.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int accountId = (int) accountsModel.getValueAt(row, 0);
        String accountNo = accountsModel.getValueAt(row, 1).toString();
        new HistoryFrame(accountId, accountNo).setVisible(true);
    }
}
