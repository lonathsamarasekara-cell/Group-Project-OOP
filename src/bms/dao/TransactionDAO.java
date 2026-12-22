package bms.dao;

import bms.db.DBConnection;
import bms.model.Transaction;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void deposit(String accountNumber, BigDecimal amount, String description) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Deposit amount must be greater than zero.");
        }

        String lockSql = "SELECT account_id, balance, status FROM accounts WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, related_account_number, description) "
                           + "VALUES (?, 'DEPOSIT', ?, ?, NULL, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int accountId;
            BigDecimal currentBalance;
            String status;

            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Account not found: " + accountNumber);
                    }
                    accountId = rs.getInt("account_id");
                    currentBalance = rs.getBigDecimal("balance");
                    status = rs.getString("status");
                }
            }

            if (!"ACTIVE".equals(status)) {
                throw new SQLException("Account " + accountNumber + " is " + status + " and cannot accept deposits.");
            }

            BigDecimal newBalance = currentBalance.add(amount);

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newBalance);
                ps.setInt(2, accountId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(insertTxSql)) {
                ps.setInt(1, accountId);
                ps.setBigDecimal(2, amount);
                ps.setBigDecimal(3, newBalance);
                ps.setString(4, (description == null || description.trim().isEmpty()) ? "Cash deposit" : description.trim());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void withdraw(String accountNumber, BigDecimal amount, String description) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Withdrawal amount must be greater than zero.");
        }

        String lockSql = "SELECT account_id, balance, status FROM accounts WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, related_account_number, description) "
                           + "VALUES (?, 'WITHDRAWAL', ?, ?, NULL, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int accountId;
            BigDecimal currentBalance;
            String status;

            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Account not found: " + accountNumber);
                    }
                    accountId = rs.getInt("account_id");
                    currentBalance = rs.getBigDecimal("balance");
                    status = rs.getString("status");
                }
            }

            if (!"ACTIVE".equals(status)) {
                throw new SQLException("Account " + accountNumber + " is " + status + " and cannot process withdrawals.");
            }
            if (currentBalance.compareTo(amount) < 0) {
                throw new SQLException("Insufficient funds. Available balance: " + currentBalance);
            }

            BigDecimal newBalance = currentBalance.subtract(amount);

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newBalance);
                ps.setInt(2, accountId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(insertTxSql)) {
                ps.setInt(1, accountId);
                ps.setBigDecimal(2, amount);
                ps.setBigDecimal(3, newBalance);
                ps.setString(4, (description == null || description.trim().isEmpty()) ? "Cash withdrawal" : description.trim());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public void transferMoney(String fromAccountNo, String toAccountNo, BigDecimal amount, String description) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Transfer amount must be greater than zero.");
        }
        if (fromAccountNo.equalsIgnoreCase(toAccountNo)) {
            throw new SQLException("Source and destination accounts cannot be the same.");
        }

        String lockSql = "SELECT account_id, account_number, balance, status FROM accounts WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, related_account_number, description) "
                           + "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String firstLock = fromAccountNo.compareTo(toAccountNo) < 0 ? fromAccountNo : toAccountNo;
            String secondLock = firstLock.equals(fromAccountNo) ? toAccountNo : fromAccountNo;

            int fromId = 0, toId = 0;
            BigDecimal fromBalance = null, toBalance = null;
            String fromStatus = null, toStatus = null;

            for (String accNo : new String[]{firstLock, secondLock}) {
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setString(1, accNo);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Account not found: " + accNo);
                        }
                        if (accNo.equalsIgnoreCase(fromAccountNo)) {
                            fromId = rs.getInt("account_id");
                            fromBalance = rs.getBigDecimal("balance");
                            fromStatus = rs.getString("status");
                        } else {
                            toId = rs.getInt("account_id");
                            toBalance = rs.getBigDecimal("balance");
                            toStatus = rs.getString("status");
                        }
                    }
                }
            }

            if (!"ACTIVE".equals(fromStatus)) {
                throw new SQLException("Source account " + fromAccountNo + " is " + fromStatus + ".");
            }
            if (!"ACTIVE".equals(toStatus)) {
                throw new SQLException("Destination account " + toAccountNo + " is " + toStatus + ".");
            }
            if (fromBalance.compareTo(amount) < 0) {
                throw new SQLException("Insufficient funds in " + fromAccountNo + ". Available: " + fromBalance);
            }

            BigDecimal newFromBalance = fromBalance.subtract(amount);
            BigDecimal newToBalance = toBalance.add(amount);
            String note = (description == null || description.trim().isEmpty()) ? "Fund transfer" : description.trim();

            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newFromBalance);
                ps.setInt(2, fromId);
                ps.executeUpdate();

                ps.setBigDecimal(1, newToBalance);
                ps.setInt(2, toId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(insertTxSql)) {
                ps.setInt(1, fromId);
                ps.setString(2, "TRANSFER_OUT");
                ps.setBigDecimal(3, amount);
                ps.setBigDecimal(4, newFromBalance);
                ps.setString(5, toAccountNo);
                ps.setString(6, note);
                ps.executeUpdate();

                ps.setInt(1, toId);
                ps.setString(2, "TRANSFER_IN");
                ps.setBigDecimal(3, amount);
                ps.setBigDecimal(4, newToBalance);
                ps.setString(5, fromAccountNo);
                ps.setString(6, note);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public List<Transaction> getTransactionsByAccountId(int accountId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC, transaction_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Transaction> getTransactionsByUserId(int userId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.* FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "WHERE a.user_id = ? ORDER BY t.created_at DESC, t.transaction_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId(rs.getInt("transaction_id"));
        t.setAccountId(rs.getInt("account_id"));
        t.setTransactionType(rs.getString("transaction_type"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setRelatedAccountNumber(rs.getString("related_account_number"));
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try { conn.rollback(); } catch (SQLException ignored) {}
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
        }
    }
}
