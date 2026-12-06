package com.carddemo.account.service;

import com.carddemo.account.dto.AccountUpdateRequest;
import com.carddemo.account.dto.AccountViewResponse;
import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.CardXref;
import com.carddemo.account.entity.Customer;
import com.carddemo.account.exception.AccountNotFoundException;
import com.carddemo.account.exception.CobolMessages;
import com.carddemo.account.repository.AccountRepository;
import com.carddemo.account.repository.CardXrefRepository;
import com.carddemo.account.repository.CustomerRepository;
import com.carddemo.account.validation.AccountValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Ports COBOL program COACTUPC.cbl (CICS transaction CAUP - Account & Customer Update).
 *
 * Replaces the CICS two-phase F5-confirm flow with a single atomic @Transactional update:
 * 1. Validate 11-digit non-zero account ID (1210-EDIT-ACCOUNT)
 * 2. Fetch CardXref -> Account -> Customer (9000-READ-ACCT)
 * 3. Detect if any field changed (1205-COMPARE-OLD-NEW)
 * 4. Validate all editable account & customer fields (1200-EDIT-MAP-INPUTS)
 * 5. Persist both Account and Customer in one transaction (9600-WRITE-PROCESSING)
 */
@Service
public class AccountUpdateService {

    private final AccountValidator validator;
    private final CardXrefRepository cardXrefRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountUpdateService(
            AccountValidator validator,
            CardXrefRepository cardXrefRepository,
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {
        this.validator = validator;
        this.cardXrefRepository = cardXrefRepository;
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountViewResponse updateAccount(String rawAcctId, AccountUpdateRequest request) {
        Long acctId = validator.validateAndParseAccountId(rawAcctId);

        CardXref xref = cardXrefRepository.findFirstByAcctIdOrderByCardNumAsc(acctId)
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_ACCT_IN_CARDXREF));

        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_ACCT_IN_ACCTDAT));

        Customer customer = customerRepository.findById(xref.getCustId())
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_CUST_IN_CUSTDAT));

        validator.validateUpdateRequest(request);

        LocalDate openDate = parseDate(request.getOpenDate());
        LocalDate expirationDate = parseDate(request.getExpirationDate());
        LocalDate reissueDate = parseDate(request.getReissueDate());
        LocalDate dob = parseDate(request.getDob());

        String newActiveStatus = request.getActiveStatus().trim().toUpperCase();
        String newGroupId = safeTrim(request.getGroupId());
        String newSsn = AccountValidator.normalizeSsnDigits(request.getSsn());
        Integer newFico = Integer.valueOf(request.getFicoCreditScore().trim());
        String newPhone1 = AccountValidator.normalizePhoneForStorage(request.getPhoneNum1());
        String newPhone2 = AccountValidator.normalizePhoneForStorage(request.getPhoneNum2());
        String newPriInd = request.getPrimaryCardHolderInd().trim().toUpperCase();

        if (!hasChanges(account, customer, request, openDate, expirationDate, reissueDate, dob,
                newActiveStatus, newGroupId, newSsn, newFico, newPhone1, newPhone2, newPriInd)) {
            return AccountViewService.toViewResponse(account, customer, CobolMessages.NO_CHANGES_DETECTED);
        }

        // Apply Account updates (9600-WRITE-PROCESSING)
        account.setActiveStatus(newActiveStatus);
        account.setCurrBal(scale2(request.getCurrBal()));
        account.setCreditLimit(scale2(request.getCreditLimit()));
        account.setCashCreditLimit(scale2(request.getCashCreditLimit()));
        account.setOpenDate(openDate);
        account.setExpirationDate(expirationDate);
        account.setReissueDate(reissueDate);
        account.setCurrCycCredit(scale2(request.getCurrCycCredit()));
        account.setCurrCycDebit(scale2(request.getCurrCycDebit()));
        if (request.getGroupId() != null) {
            account.setGroupId(newGroupId);
        }

        // Apply Customer updates (9600-WRITE-PROCESSING)
        customer.setFirstName(safeTrim(request.getFirstName()));
        customer.setMiddleName(safeTrim(request.getMiddleName()));
        customer.setLastName(safeTrim(request.getLastName()));
        customer.setAddrLine1(safeTrim(request.getAddrLine1()));
        customer.setAddrLine2(safeTrim(request.getAddrLine2()));
        customer.setAddrLine3(safeTrim(request.getCity()));
        customer.setAddrStateCd(safeTrim(request.getStateCode()).toUpperCase());
        customer.setAddrCountryCd(safeTrim(request.getCountryCode()).toUpperCase());
        customer.setAddrZip(safeTrim(request.getZipCode()));
        customer.setPhoneNum1(newPhone1);
        customer.setPhoneNum2(newPhone2);
        customer.setSsn(newSsn);
        customer.setGovtIssuedId(safeTrim(request.getGovtIssuedId()));
        customer.setDob(dob);
        customer.setEftAccountId(safeTrim(request.getEftAccountId()));
        customer.setPriCardHolderInd(newPriInd);
        customer.setFicoCreditScore(newFico);

        accountRepository.save(account);
        customerRepository.save(customer);

        return AccountViewService.toViewResponse(account, customer, CobolMessages.UPDATE_CONFIRM_SUCCESS);
    }

    private boolean hasChanges(
            Account account,
            Customer customer,
            AccountUpdateRequest req,
            LocalDate openDate,
            LocalDate expirationDate,
            LocalDate reissueDate,
            LocalDate dob,
            String newActiveStatus,
            String newGroupId,
            String newSsn,
            Integer newFico,
            String newPhone1,
            String newPhone2,
            String newPriInd) {
        return !eqIgnoreCase(account.getActiveStatus(), newActiveStatus)
                || !eqDecimal(account.getCurrBal(), req.getCurrBal())
                || !eqDecimal(account.getCreditLimit(), req.getCreditLimit())
                || !eqDecimal(account.getCashCreditLimit(), req.getCashCreditLimit())
                || !Objects.equals(account.getOpenDate(), openDate)
                || !Objects.equals(account.getExpirationDate(), expirationDate)
                || !Objects.equals(account.getReissueDate(), reissueDate)
                || !eqDecimal(account.getCurrCycCredit(), req.getCurrCycCredit())
                || !eqDecimal(account.getCurrCycDebit(), req.getCurrCycDebit())
                || (req.getGroupId() != null && !eqIgnoreCase(account.getGroupId(), newGroupId))
                || !eqIgnoreCase(customer.getFirstName(), safeTrim(req.getFirstName()))
                || !eqIgnoreCase(customer.getMiddleName(), safeTrim(req.getMiddleName()))
                || !eqIgnoreCase(customer.getLastName(), safeTrim(req.getLastName()))
                || !eqIgnoreCase(customer.getAddrLine1(), safeTrim(req.getAddrLine1()))
                || !eqIgnoreCase(customer.getAddrLine2(), safeTrim(req.getAddrLine2()))
                || !eqIgnoreCase(customer.getAddrLine3(), safeTrim(req.getCity()))
                || !eqIgnoreCase(customer.getAddrStateCd(), safeTrim(req.getStateCode()))
                || !eqIgnoreCase(customer.getAddrCountryCd(), safeTrim(req.getCountryCode()))
                || !eqIgnoreCase(customer.getAddrZip(), safeTrim(req.getZipCode()))
                || !Objects.equals(safeTrim(customer.getPhoneNum1()), newPhone1)
                || !Objects.equals(safeTrim(customer.getPhoneNum2()), newPhone2)
                || !Objects.equals(safeTrim(customer.getSsn()), newSsn)
                || !eqIgnoreCase(customer.getGovtIssuedId(), safeTrim(req.getGovtIssuedId()))
                || !Objects.equals(customer.getDob(), dob)
                || !Objects.equals(safeTrim(customer.getEftAccountId()), safeTrim(req.getEftAccountId()))
                || !eqIgnoreCase(customer.getPriCardHolderInd(), newPriInd)
                || !Objects.equals(customer.getFicoCreditScore(), newFico);
    }

    private static LocalDate parseDate(String raw) {
        String trimmed = raw.trim();
        if (trimmed.contains("-")) {
            String[] p = trimmed.split("-");
            return LocalDate.of(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
        }
        return LocalDate.of(
                Integer.parseInt(trimmed.substring(0, 4)),
                Integer.parseInt(trimmed.substring(4, 6)),
                Integer.parseInt(trimmed.substring(6, 8)));
    }

    private static BigDecimal scale2(BigDecimal val) {
        return val.setScale(2, RoundingMode.HALF_UP);
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean eqIgnoreCase(String a, String b) {
        return safeTrim(a).equalsIgnoreCase(safeTrim(b));
    }

    private static boolean eqDecimal(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.compareTo(b) == 0;
    }
}
