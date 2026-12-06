package com.carddemo.account.repository;

import com.carddemo.account.entity.CardXref;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Replaces EXEC CICS READ on VSAM CARDXREF and alternate index CXACAIX.
 */
public interface CardXrefRepository extends JpaRepository<CardXref, String> {

    Optional<CardXref> findFirstByAcctIdOrderByCardNumAsc(Long acctId);

    List<CardXref> findByAcctId(Long acctId);

    List<CardXref> findAllByOrderByCardNumAsc();
}
