package com.carddemo.account.repository;

import com.carddemo.account.entity.DisclosureGroup;
import com.carddemo.account.entity.DisclosureGroupId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Replaces VSAM DISCGRP random lookup in CBACT04C.
 */
public interface DisclosureGroupRepository extends JpaRepository<DisclosureGroup, DisclosureGroupId> {
}
