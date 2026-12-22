package bms.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Account {

    private int accountId;
    private String accountNumber;
    private int userId;
    private String accountType;
    private BigDecimal balance;
    private String status;
    private Timestamp createdAt;
    private String ownerFullName;

    public Account() {
    }

    public Account(int accountId, String accountNumber, int userId, String accountType,
                   BigDecimal balance, String status, Timestamp createdAt) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getOwnerFullName() { return ownerFullName; }
    public void setOwnerFullName(String ownerFullName) { this.ownerFullName = ownerFullName; }

    @Override
    public String toString() {
        return accountNumber + " (" + accountType + ")";
    }
}
