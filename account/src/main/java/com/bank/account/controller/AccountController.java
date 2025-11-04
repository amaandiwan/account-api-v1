package com.bank.account.controller;

import com.bank.account.service.AccountService;
import com.bank.common_domain.entity.AccountEntity;
import com.bank.common_domain.model.AccountModel;
import com.bank.common_domain.model.CustomerAccountResponse;
import java.util.HashMap;
import java.util.Map;
import javax.security.auth.login.AccountNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bank/account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // Common method to normalize accountId to 12-digit zero-padded string
    private String normalizeAccountId(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            return null;
        }
        String trimmed = accountId.trim();
        try {
            long numericValue = Long.parseLong(trimmed);
            return String.format("%012d", numericValue);
        } catch (NumberFormatException e) {
            // Could log or handle error if needed
            return null;
        }
    }

    @PostMapping
    public ResponseEntity<AccountEntity> createAccount(@RequestBody AccountModel request) {
        AccountEntity createdAccount = accountService.createAccount(request.getCustomerId());
        return ResponseEntity.ok(createdAccount);
    }

    @GetMapping("/{accountID}")
    public ResponseEntity<AccountEntity> getAccount(@PathVariable String accountID) throws AccountNotFoundException {
        String normalizedAccountId = normalizeAccountId(accountID);
        if (normalizedAccountId == null) {
            return ResponseEntity.badRequest().build();
        }
        AccountEntity account = accountService.getAccount(normalizedAccountId);
        if (account == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(account);
    }

    @GetMapping
    public ResponseEntity<CustomerAccountResponse> getAccountsByFilter(@RequestParam(value = "filter[customerId]", required = false) String customerId) throws AccountNotFoundException {
        if (customerId == null || customerId.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        String normalizedCustomerId = customerId.trim();
        // If customerId also requires zero-padding similar logic can be added here

        CustomerAccountResponse response = accountService.getAccountsByFilter(normalizedCustomerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{accountID}")
    public ResponseEntity<AccountEntity> updateAccount(@PathVariable String accountID, @RequestBody AccountModel request) {
        String normalizedAccountId = normalizeAccountId(accountID);
        if (normalizedAccountId == null) {
            return ResponseEntity.badRequest().build();
        }

        AccountEntity updatedAccount = accountService.updateAccount(normalizedAccountId, request);
        if (updatedAccount == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedAccount);
    }

    @DeleteMapping("/{accountID}")
    public ResponseEntity<Map<String, String>> deleteAccount(@PathVariable String accountID) throws AccountNotFoundException {
        // Normalize accountID to 12-digit zero-padded string
        String normalizedAccountId;
        try {
            long numericId = Long.parseLong(accountID.trim());
            normalizedAccountId = String.format("%012d", numericId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid accountID format");
        }

        String message = accountService.deleteAccount(normalizedAccountId);
        Map<String, String> response = new HashMap<>();
        response.put("message", message);
        return ResponseEntity.ok(response);
    }

}
