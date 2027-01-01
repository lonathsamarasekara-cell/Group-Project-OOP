package bms.ui;

import bms.dao.TransactionDAO;
import bms.model.Transaction;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class HistoryFrame extends JFrame {

    private final int accountId;
    private final String accountNumber;
    private final TransactionDAO transactionDAO = new TransactionDAO();

    private JTable tblTransactions;
    private DefaultTableModel transactionsModel;
    private JButton btnRefresh;
    private JButton btnClose;

    public HistoryFrame(int accountId, String accountNumber) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        initComponents();
        loadTransactionsTable();
    }

    private void initComponents() {
        setTitle("Transaction History - " + accountNumber);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 520);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.BACKGROUND);
        root.add(UI.header("Transaction History", "Account " + accountNumber, null), BorderLayout.NORTH);

        transactionsModel = new DefaultTableModel(
                new Object[]{"Tx ID", "Type", "Amount", "Balance After", "Related Account", "Description", "Date / Time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTransactions = new JTable(transactionsModel);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 24, 18, 24));
        content.add(UI.table(tblTransactions), BorderLayout.CENTER);
        tblTransactions.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblTransactions.getColumnModel().getColumn(5).setPreferredWidth(160);
        tblTransactions.getColumnModel().getColumn(6).setPreferredWidth(170);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomPanel.setOpaque(false);
        btnRefresh = UI.button("Refresh");
        btnClose = UI.primary("Close");
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClose);
        content.add(bottomPanel, BorderLayout.SOUTH);
        root.add(content, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadTransactionsTable());
        btnClose.addActionListener(e -> this.dispose());

        add(root);
    }

    public final void loadTransactionsTable() {
        transactionsModel.setRowCount(0);
        try {
            List<Transaction> list = transactionDAO.getTransactionsByAccountId(accountId);
            for (Transaction tx : list) {
                transactionsModel.addRow(new Object[]{
                    tx.getTransactionId(),
                    tx.getTransactionType(),
                    tx.getAmount(),
                    tx.getBalanceAfter(),
                    tx.getRelatedAccountNumber() != null ? tx.getRelatedAccountNumber() : "-",
                    tx.getDescription(),
                    tx.getCreatedAt()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading transaction history: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
