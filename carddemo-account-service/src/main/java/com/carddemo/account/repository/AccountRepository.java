package com.carddemo.account.repository;

import com.carddemo.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Replaces EXEC CICS READ/REWRITE on VSAM ACCTDAT.
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findAllByOrderByAcctIdAsc();
}
