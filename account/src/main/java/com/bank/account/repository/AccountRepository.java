package com.bank.account.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.bank.account.entity.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {
	@Query("SELECT MAX(a.accountId) FROM AccountEntity a")
	String findMaxAccountId();
}
