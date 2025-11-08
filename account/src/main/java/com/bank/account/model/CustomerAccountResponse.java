package com.bank.account.model;

import java.util.List;

public class CustomerAccountResponse {

    private int totalAccounts;
    private List<AccountModel> accounts;

    public CustomerAccountResponse(int totalAccounts, List<AccountModel> accounts) {
        this.totalAccounts = totalAccounts;
        this.accounts = accounts;
    }

    public int getTotalAccounts() {
        return totalAccounts;
    }

    public void setTotalAccounts(int totalAccounts) {
        this.totalAccounts = totalAccounts;
    }

    public List<AccountModel> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<AccountModel> accounts) {
        this.accounts = accounts;
    }
}