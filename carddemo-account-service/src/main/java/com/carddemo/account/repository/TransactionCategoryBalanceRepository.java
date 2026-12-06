package com.carddemo.account.repository;

import com.carddemo.account.entity.TransactionCategoryBalance;
import com.carddemo.account.entity.TransactionCategoryBalanceId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Replaces sequential VSAM TCATBALF access in CBACT04C.
 */
public interface TransactionCategoryBalanceRepository
        extends JpaRepository<TransactionCategoryBalance, TransactionCategoryBalanceId> {

    List<TransactionCategoryBalance> findAllByOrderByIdAcctIdAscIdTranTypeCdAscIdTranCatCdAsc();
}
