package bms.ui;

import java.awt.GridLayout;
import java.math.BigDecimal;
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

    private JLabel lblAccountCount;
    private JLabel lblActiveCount;
    private JLabel lblTotalBalance;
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
        setSize(940, 620);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.BACKGROUND);

        btnLogout = UI.button("Logout");
        root.add(UI.header("Admin Dashboard", "Welcome, " + adminUser.getFullName(), btnLogout),
                BorderLayout.NORTH);

        accountsModel = new DefaultTableModel(
                new Object[]{"ID", "Account No", "Customer Name", "Type", "Balance", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAccounts = new JTable(accountsModel);
        tblAccounts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        lblAccountCount = new JLabel("0");
        lblActiveCount = new JLabel("0");
        lblTotalBalance = new JLabel("0.00");
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(UI.statCard("Total Accounts", lblAccountCount));
        cards.add(UI.statCard("Active Accounts", lblActiveCount));
        cards.add(UI.statCard("Total Balance", lblTotalBalance));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 24, 18, 24));
        content.add(cards, BorderLayout.NORTH);
        content.add(UI.table(tblAccounts), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottomPanel.setOpaque(false);
        btnCreateAccount = UI.primary("+ Create Account");
        btnToggleStatus = UI.button("Freeze / Activate");
        btnTransaction = UI.button("Perform Transaction");
        btnViewHistory = UI.button("View History");
        btnRefresh = UI.button("Refresh");

        bottomPanel.add(btnCreateAccount);
        bottomPanel.add(btnToggleStatus);
        bottomPanel.add(btnTransaction);
        bottomPanel.add(btnViewHistory);
        bottomPanel.add(btnRefresh);
        content.add(bottomPanel, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);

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
            int active = 0;
            BigDecimal total = BigDecimal.ZERO;
            for (Account acc : accounts) {
                if ("ACTIVE".equals(acc.getStatus())) {
                    active++;
                }
                total = total.add(acc.getBalance());
                accountsModel.addRow(new Object[]{
                    acc.getAccountId(),
                    acc.getAccountNumber(),
                    acc.getOwnerFullName(),
                    acc.getAccountType(),
                    acc.getBalance(),
                    acc.getStatus()
                });
            }
            lblAccountCount.setText(String.valueOf(accounts.size()));
            lblActiveCount.setText(String.valueOf(active));
            lblTotalBalance.setText(UI.money(total));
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
