package com.bank.account.service;

import com.bank.account.entity.AccountEntity;
import com.bank.account.model.AccountModel;
import com.bank.account.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${spring.dependencies.notification.apiUrl}")
    private String notificationServiceUrl;

    @Transactional
    public AccountEntity createAccount(String customerId) {
        AccountEntity account = new AccountEntity();
        String newAccountId = generateSequentialAccountId();
        account.setAccountId(newAccountId);
        account.setBalance(0F);
        account.setIfscCode("DBSB0001234");
        account.setBranchName("Mumbai Main Branch");
        account.setCustomerId(customerId);
        account.setAccountType("Savings");
        account.setAccountOpenDate(LocalDate.now());
        account.setAccountCloseDate(null);
        account.setAccountStatus("OPEN");
        account.setTransactionBlock(false);
        account.setDailyLimit(2000.00f);
        account.setLastUpdatedDateTime(LocalDateTime.now());

        AccountEntity savedAccount = accountRepository.save(account);
        logger.info("Account created with ID: {}", savedAccount.getAccountId());

        // Send only accountId to notification API
        try {
            sendAccountIdNotification(savedAccount.getAccountId());
            logger.info("Sent account notification for account ID: {}", savedAccount.getAccountId());
        } catch (Exception e) {
            logger.error("Failed to send account notification for account ID {}: {}", savedAccount.getAccountId(), e.getMessage(), e);
        }

        return savedAccount;
    }

    private void sendAccountIdNotification(String accountId) {
        String url = notificationServiceUrl;
        String endpoint = "/emailAccountDetails";

        Map<String, String> payload = new HashMap<>();
        payload.put("accountId", accountId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(payload, headers);
        logger.info("Calling notification service at URL: {}{}", url, endpoint);
        restTemplate.postForEntity(url + endpoint, request, Void.class);
        logger.info("Notification service call completed for accountId: {}", accountId);
    }

    private String generateSequentialAccountId() {
        String maxAccountId = accountRepository.findMaxAccountId();
        long nextSeq = 1L;
        if (maxAccountId != null && !maxAccountId.isEmpty()) {
            try {
                nextSeq = Long.parseLong(maxAccountId) + 1;
                logger.info("Next account sequence number: {}", nextSeq);
            } catch (NumberFormatException e) {
                logger.error("Invalid max account ID format: {}, resetting to 1", maxAccountId, e);
                nextSeq = 1L;
            }
        } else {
            logger.info("No existing account IDs found, starting from 1");
        }
        return String.format("%012d", nextSeq);
    }

    public AccountEntity getAccount(String accountId) {
        return accountRepository.findById(accountId).orElse(null);
    }

    public List<String> getAccountIdsByCustomerId(String customerId) {
        return accountRepository.findAllByCustomerId(customerId)
                .stream()
                .map(AccountEntity::getAccountId)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountEntity updateAccount(String accountId, AccountModel updateModel) {
        Optional<AccountEntity> existingOpt = accountRepository.findById(accountId);
        if (existingOpt.isEmpty()) {
            logger.warn("Account with ID {} not found for update", accountId);
            return null;
        }
        AccountEntity existing = existingOpt.get();
        // Update fields
        existing.setBalance(updateModel.getBalance());
        existing.setIfscCode(updateModel.getIfscCode());
        existing.setBranchName(updateModel.getBranchName());
        existing.setAccountType(updateModel.getAccountType());
        existing.setAccountCloseDate(existing.getAccountCloseDate());  // Not updated here
        existing.setAccountStatus(updateModel.getAccountStatus());
        existing.setTransactionBlock(updateModel.getTransactionBlock());
        existing.setDailyLimit(updateModel.getDailyLimit());
        existing.setLastUpdatedDateTime(updateModel.getLastUpdatedDateTime() != null ? updateModel.getLastUpdatedDateTime() : LocalDateTime.now());

        try {
            sendAccountUpdateNotification(updateModel);
            logger.info("Sent account update notification for account ID: {}", accountId);
        } catch (Exception e) {
            logger.error("Failed to send account update notification for account ID {}: {}", accountId, e.getMessage(), e);
        }
        AccountEntity updated = accountRepository.save(existing);
        logger.info("Account updated with ID: {}", accountId);
        return updated;
    }

    private void sendAccountUpdateNotification(AccountModel updateModel) {
        String url = notificationServiceUrl;
        String endpoint = "/accountDetailsNotifier";
        Map<String, Object> payload = new HashMap<>();
        payload.put("ifsccode", updateModel.getIfscCode());
        payload.put("branchName", updateModel.getBranchName());
        payload.put("accountType", updateModel.getAccountType());
        payload.put("accountStatus", updateModel.getAccountStatus());
        payload.put("transactionBlock", updateModel.getTransactionBlock());
        payload.put("dailyLimit", updateModel.getDailyLimit());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        logger.info("Calling notification service for account update with URL: {}{}", url, endpoint);
        restTemplate.postForEntity(url + endpoint, request, Void.class);
        logger.info("Notification service call completed for account update");
    }

    public void deleteAccount(String accountId) {
        accountRepository.deleteById(accountId);
        logger.info("Deleted account with ID: {}", accountId);
    }
}
