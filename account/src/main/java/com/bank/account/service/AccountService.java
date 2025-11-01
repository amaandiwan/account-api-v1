package com.bank.account.service;

import com.bank.account.entity.AccountEntity;
import com.bank.account.model.AccountModel;
import com.bank.account.model.CustomerAccountResponse;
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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.security.auth.login.AccountNotFoundException;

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
        try {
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

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        sendAccountIdNotification(savedAccount.getAccountId());
                        logger.info("Sent account notification for account ID: {}", savedAccount.getAccountId());
                    } catch (Exception e) {
                        logger.error("Failed to send account notification for account ID {}: {}", savedAccount.getAccountId(), e.getMessage(), e);
                    }
                }
            });
            return savedAccount;
        } catch (Exception e) {
            logger.error("Failed to create account for customer ID {}: {}", customerId, e.getMessage(), e);
            throw e;
        }
    }

    private void sendAccountIdNotification(String accountId) {
        try {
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
        } catch (RestClientException e) {
            logger.error("Notification service call failed for accountId {}: {}", accountId, e.getMessage(), e);
            throw e;
        }
    }

    private String generateSequentialAccountId() {
        try {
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
        } catch (Exception e) {
            logger.error("Failed to generate sequential account ID: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public AccountEntity updateAccount(String accountId, AccountModel updateModel) {
        try {
            Optional<AccountEntity> existingOpt = accountRepository.findById(accountId);
            if (existingOpt.isEmpty()) {
                logger.warn("Account with ID {} not found for update", accountId);
                return null;
            }
            AccountEntity existing = existingOpt.get();

            // Update allowable fields and track if updated
            boolean isUpdated = false;
            if (updateModel.getBalance() != existing.getBalance()) {
                existing.setBalance(updateModel.getBalance());
                isUpdated = true;
            }
            if (updateModel.getIfscCode() != null && !updateModel.getIfscCode().equals(existing.getIfscCode())) {
                existing.setIfscCode(updateModel.getIfscCode());
                isUpdated = true;
            }
            if (updateModel.getBranchName() != null && !updateModel.getBranchName().equals(existing.getBranchName())) {
                existing.setBranchName(updateModel.getBranchName());
                isUpdated = true;
            }
            if (updateModel.getAccountType() != null && !updateModel.getAccountType().equals(existing.getAccountType())) {
                existing.setAccountType(updateModel.getAccountType());
                isUpdated = true;
            }
            if (updateModel.getAccountStatus() != null && !updateModel.getAccountStatus().equals(existing.getAccountStatus())) {
                existing.setAccountStatus(updateModel.getAccountStatus());
                isUpdated = true;
            }
            if (updateModel.getTransactionBlock() != null && !updateModel.getTransactionBlock().equals(existing.getTransactionBlock())) {
                existing.setTransactionBlock(updateModel.getTransactionBlock());
                isUpdated = true;
            }
            if (updateModel.getDailyLimit() != null && !updateModel.getDailyLimit().equals(existing.getDailyLimit())) {
                existing.setDailyLimit(updateModel.getDailyLimit());
                isUpdated = true;
            }
            existing.setLastUpdatedDateTime(LocalDateTime.now());

            AccountEntity updated = existing;
            if (isUpdated) {
                updated = accountRepository.save(existing);
                sendUpdatedAccountNotification(existing, updateModel);
                logger.info("Account updated with ID: {}", accountId);
            } else {
                logger.info("No updates detected for account ID: {}", accountId);
            }
            return updated;
        } catch (Exception e) {
            logger.error("Failed to update account with ID {}: {}", accountId, e.getMessage(), e);
            throw e;
        }
    }

    private void sendUpdatedAccountNotification(AccountEntity existingEntity, AccountModel updateModel) {
        try {
            String url = notificationServiceUrl;
            String endpoint = "/emailUpdatedAccountDetails";

            Map<String, Object> payload = new HashMap<>();
            payload.put("accountId", existingEntity.getAccountId());

            if (updateModel.getBalance() != existingEntity.getBalance()) {
                payload.put("balance", updateModel.getBalance());
            }
            if (updateModel.getIfscCode() != null && !updateModel.getIfscCode().equals(existingEntity.getIfscCode())) {
                payload.put("ifscCode", updateModel.getIfscCode());
            }
            if (updateModel.getBranchName() != null && !updateModel.getBranchName().equals(existingEntity.getBranchName())) {
                payload.put("branchName", updateModel.getBranchName());
            }
            if (updateModel.getAccountType() != null && !updateModel.getAccountType().equals(existingEntity.getAccountType())) {
                payload.put("accountType", updateModel.getAccountType());
            }
            if (updateModel.getAccountStatus() != null && !updateModel.getAccountStatus().equals(existingEntity.getAccountStatus())) {
                payload.put("accountStatus", updateModel.getAccountStatus());
            }
            if (updateModel.getTransactionBlock() != null && !updateModel.getTransactionBlock().equals(existingEntity.getTransactionBlock())) {
                payload.put("transactionBlock", updateModel.getTransactionBlock());
            }
            if (updateModel.getDailyLimit() != null && !updateModel.getDailyLimit().equals(existingEntity.getDailyLimit())) {
                payload.put("dailyLimit", updateModel.getDailyLimit());
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            logger.info("Calling notification service for updated account with URL: {}{}", url, endpoint);
            restTemplate.postForEntity(url + endpoint, request, Void.class);
            logger.info("Notification service call completed for updated account");
        } catch (RestClientException e) {
            logger.error("Failed to call notification service for updated account: {}", e.getMessage(), e);
        }
    }

    public AccountEntity getAccount(String accountId) throws AccountNotFoundException {
        try {
            return accountRepository.findById(accountId)
                    .orElseThrow(() -> new AccountNotFoundException("Account not found for accountId: " + accountId));
        } catch (AccountNotFoundException e) {
            logger.error("Account not found with ID {}: {}", accountId, e.getMessage());
            throw e;  // Propagate to be handled by global handler
        } catch (Exception e) {
            logger.error("Failed to get account with ID {}: {}", accountId, e.getMessage(), e);
            throw e;
        }
    }

    public CustomerAccountResponse getAccountsByFilter(String customerId) throws AccountNotFoundException {
        List<AccountEntity> accounts = accountRepository.findAllByCustomerId(customerId);
        if (accounts == null || accounts.isEmpty()) {
            throw new AccountNotFoundException("No accounts found for customerId: " + customerId);
        }
        List<AccountModel> accountModels = accounts.stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
        return new CustomerAccountResponse(accountModels.size(), accountModels);
    }

    private AccountModel convertToModel(AccountEntity entity) {
        AccountModel model = new AccountModel();

        model.setAccountId(entity.getAccountId());
        model.setCustomerId(entity.getCustomerId());
        model.setBalance(entity.getBalance());
        model.setIfscCode(entity.getIfscCode());
        model.setBranchName(entity.getBranchName());
        model.setAccountType(entity.getAccountType());
        model.setAccountStatus(entity.getAccountStatus());
        model.setTransactionBlock(entity.getTransactionBlock());
        model.setDailyLimit(entity.getDailyLimit());

        if (entity.getLastUpdatedDateTime() != null) {
            model.setLastUpdatedDateTime(entity.getLastUpdatedDateTime());
        }

        return model;
    }

    @Transactional
    public String deleteAccount(String accountId) throws AccountNotFoundException {
        try {
            Optional<AccountEntity> existingOpt = accountRepository.findById(accountId);
            if (existingOpt.isEmpty()) {
                logger.warn("Account with ID {} not found for deletion", accountId);
                throw new AccountNotFoundException("Account not found for accountId: " + accountId);
            }
            AccountEntity existing = existingOpt.get();
            existing.setAccountStatus("CLOSED");
            existing.setAccountCloseDate(LocalDate.now());
            existing.setLastUpdatedDateTime(LocalDateTime.now());

            accountRepository.save(existing);

            sendDeleteAccountNotification(existing);

            logger.info("Marked account as CLOSED with ID: {}", accountId);
            return "Account closed successfully";
        } catch (AccountNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to close (delete) account with ID {}: {}", accountId, e.getMessage(), e);
            throw e;
        }
    }

    private void sendDeleteAccountNotification(AccountEntity existingEntity) {
        try {
            String url = notificationServiceUrl;
            String endpoint = "/emailDeleteAccount";

            Map<String, Object> payload = new HashMap<>();
            payload.put("accountId", existingEntity.getAccountId());
            payload.put("accountStatus", existingEntity.getAccountStatus());
            payload.put("accountCloseDate", existingEntity.getAccountCloseDate());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            logger.info("Calling notification service for delete account with URL: {}{}", url, endpoint);
            restTemplate.postForEntity(url + endpoint, request, Void.class);
            logger.info("Notification service call completed for delete account");
        } catch (RestClientException e) {
            logger.error("Failed to call notification service for delete account: {}", e.getMessage(), e);
        }
    }
}
