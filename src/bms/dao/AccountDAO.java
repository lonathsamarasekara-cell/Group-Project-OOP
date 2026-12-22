package bms.dao;

import bms.db.DBConnection;
import bms.model.Account;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public String generateNextAccountNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(account_id), 0) + 1001 AS next_num FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return "ACC" + rs.getInt("next_num");
            }
        }
        return "ACC1001";
    }

    public boolean createAccount(Account account) throws SQLException {
        String insertAccSql = "INSERT INTO accounts (account_number, user_id, account_type, balance, status) "
                            + "VALUES (?, ?, ?, ?, ?)";
        String insertTxSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after, related_account_number, description) "
                           + "VALUES (?, 'DEPOSIT', ?, ?, NULL, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedAccountId = -1;
            try (PreparedStatement ps = conn.prepareStatement(insertAccSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, account.getAccountNumber());
                ps.setInt(2, account.getUserId());
                ps.setString(3, account.getAccountType());
                ps.setBigDecimal(4, account.getBalance());
                ps.setString(5, account.getStatus() != null ? account.getStatus() : "ACTIVE");
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedAccountId = keys.getInt(1);
                    }
                }
            }

            if (generatedAccountId > 0 && account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                try (PreparedStatement psTx = conn.prepareStatement(insertTxSql)) {
                    psTx.setInt(1, generatedAccountId);
                    psTx.setBigDecimal(2, account.getBalance());
                    psTx.setBigDecimal(3, account.getBalance());
                    psTx.setString(4, "Initial opening deposit");
                    psTx.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    public List<Account> getAccountsByUserId(int userId) throws SQLException {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT a.*, u.full_name FROM accounts a "
                   + "JOIN users u ON a.user_id = u.user_id "
                   + "WHERE a.user_id = ? ORDER BY a.account_id ASC";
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

    public List<Account> getAllAccountsWithOwners() throws SQLException {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT a.*, u.full_name FROM accounts a "
                   + "JOIN users u ON a.user_id = u.user_id "
                   + "ORDER BY a.account_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT a.*, u.full_name FROM accounts a "
                   + "JOIN users u ON a.user_id = u.user_id "
                   + "WHERE a.account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean updateAccountStatus(int accountId, String newStatus) throws SQLException {
        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        Account a = new Account();
        a.setAccountId(rs.getInt("account_id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setUserId(rs.getInt("user_id"));
        a.setAccountType(rs.getString("account_type"));
        a.setBalance(rs.getBigDecimal("balance"));
        a.setStatus(rs.getString("status"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        a.setOwnerFullName(rs.getString("full_name"));
        return a;
    }
}
