package com.bank.account.controller;

import com.bank.account.entity.AccountEntity;
import com.bank.account.model.AccountModel;
import com.bank.account.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bank/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountEntity> createAccount(@RequestBody AccountModel request) {
        AccountEntity createdAccount = accountService.createAccount(request.getCustomerId());
        return ResponseEntity.ok(createdAccount);
    }

    @GetMapping("/{accountID}")
    public ResponseEntity<AccountEntity> getAccount(@PathVariable String accountID) {
        AccountEntity account = accountService.getAccount(accountID);
        if (account == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{accountID}")
    public ResponseEntity<AccountEntity> updateAccount(@PathVariable String accountID, @RequestBody AccountModel request) {
        AccountEntity updatedAccount = accountService.updateAccount(accountID, request);
        if (updatedAccount == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedAccount);
    }

    @DeleteMapping("/{accountID}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountID) {
        accountService.deleteAccount(accountID);
        return ResponseEntity.noContent().build();
    }
}
