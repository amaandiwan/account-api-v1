package com.bank.account.model;

import java.time.LocalDateTime;

public class AccountModel {

    private String accountId;
    private String customerId;
    private float balance;
    private String ifscCode;
    private String branchName;
    private String accountType;
    private String accountStatus; // OPEN, CLOSED, HOLD
    private Boolean transactionBlock; // true or false
    private Float dailyLimit;
    private LocalDateTime lastUpdatedDateTime;

    // Getters and Setters

    public String getAccountId() {
        return accountId;
    }
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public float getBalance() {
        return balance;
    }
    public void setBalance(float balance) {
        this.balance = balance;
    }

    public String getIfscCode() {
        return ifscCode;
    }
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    public String getBranchName() {
        return branchName;
    }
    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getAccountType() {
        return accountType;
    }
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Boolean getTransactionBlock() {
        return transactionBlock;
    }
    public void setTransactionBlock(Boolean transactionBlock) {
        this.transactionBlock = transactionBlock;
    }

    public Float getDailyLimit() {
        return dailyLimit;
    }
    public void setDailyLimit(Float dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public LocalDateTime getLastUpdatedDateTime() {
        return lastUpdatedDateTime;
    }
    public void setLastUpdatedDateTime(LocalDateTime lastUpdatedDateTime) {
        this.lastUpdatedDateTime = lastUpdatedDateTime;
    }
}
