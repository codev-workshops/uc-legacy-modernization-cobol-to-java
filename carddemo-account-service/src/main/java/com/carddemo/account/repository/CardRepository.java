package com.carddemo.account.repository;

import com.carddemo.account.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Read-only repository replacing VSAM CARDDAT / CARDAIX lookups.
 */
public interface CardRepository extends JpaRepository<Card, String> {

    List<Card> findByAcctId(Long acctId);

    List<Card> findAllByOrderByCardNumAsc();
}
