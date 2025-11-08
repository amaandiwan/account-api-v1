package com.bank.account.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.bank.common_domain.entity.AccountEntity;

public interface AccountRepository extends JpaRepository<AccountEntity, String> {
	@Query("SELECT MAX(a.accountId) FROM AccountEntity a")
	String findMaxAccountId();
	List<AccountEntity> findAllByCustomerId(String customerId);
}
