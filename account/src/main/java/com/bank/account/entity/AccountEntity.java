package com.bank.account.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "account")
public class AccountEntity {
	@Id
	@Column(length = 12)
	private String accountId;

	@Column(nullable = false)
	private float balance = 0;

	@Column(length = 11, nullable = false)
	private String ifscCode = "DBSB0001234";

	@Column(length = 25, nullable = false)
	private String branchName = "Mumbai Main Branch";

	@Column(length = 10, nullable = false)
	private String customerId;

	/*
	 * @Column(length = 40, nullable = false) private String accountHolderName;
	 */

	@Column(length = 30, nullable = false)
	private String accountType;

	@Column(name = "account_open_date", nullable = false)
	private LocalDate accountOpenDate;

	@Column(name = "account_close_date")
	private LocalDate accountCloseDate;

	@Column(length = 10, nullable = false)
	private String accountStatus; // OPEN, CLOSED, HOLD

	@Column(nullable = false)
	private Boolean transactionBlock; // true or false

	@Column(nullable = false)
	private Float dailyLimit = 2000.00f;

	@Column(nullable = true)
	private LocalDateTime lastUpdatedDateTime;

	// Getters and setters for all fields

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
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

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public LocalDate getAccountOpenDate() {
		return accountOpenDate;
	}

	public void setAccountOpenDate(LocalDate accountOpenDate) {
		this.accountOpenDate = accountOpenDate;
	}

	public LocalDate getAccountCloseDate() {
		return accountCloseDate;
	}

	public void setAccountCloseDate(LocalDate accountCloseDate) {
		this.accountCloseDate = accountCloseDate;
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
