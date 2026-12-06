package com.carddemo.account.repository;

import com.carddemo.account.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Replaces EXEC CICS READ/REWRITE on VSAM CUSTDAT.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
