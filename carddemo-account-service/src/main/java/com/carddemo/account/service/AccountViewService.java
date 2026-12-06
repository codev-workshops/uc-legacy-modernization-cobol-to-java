package com.carddemo.account.service;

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

/**
 * Ports COBOL program COACTVWC.cbl (CICS transaction CAVW - Account View).
 *
 * Execution flow:
 * 1. Validate 11-digit non-zero account ID (2210-EDIT-ACCOUNT)
 * 2. Read CardXref by account ID via CXACAIX alternate index (9200-GETCARDXREF-BYACCT)
 * 3. Read Account master record from ACCTDAT (9300-GETACCTDATA-BYACCT)
 * 4. Read Customer master record from CUSTDAT (9400-GETCUSTDATA-BYCUST)
 * 5. Return combined view DTO matching COACTVW.bms screen fields
 */
@Service
public class AccountViewService {

    private final AccountValidator validator;
    private final CardXrefRepository cardXrefRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountViewService(
            AccountValidator validator,
            CardXrefRepository cardXrefRepository,
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {
        this.validator = validator;
        this.cardXrefRepository = cardXrefRepository;
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public AccountViewResponse getAccountView(String rawAcctId) {
        Long acctId = validator.validateAndParseAccountId(rawAcctId);

        CardXref xref = cardXrefRepository.findFirstByAcctIdOrderByCardNumAsc(acctId)
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_ACCT_IN_CARDXREF));

        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_ACCT_IN_ACCTDAT));

        Customer customer = customerRepository.findById(xref.getCustId())
                .orElseThrow(() -> new AccountNotFoundException(CobolMessages.DID_NOT_FIND_CUST_IN_CUSTDAT));

        return toViewResponse(account, customer, CobolMessages.VIEW_INFORM_OUTPUT);
    }

    public static AccountViewResponse toViewResponse(Account account, Customer customer, String infoMessage) {
        AccountViewResponse resp = new AccountViewResponse();
        resp.setAcctId(AccountValidator.formatAccountId(account.getAcctId()));
        resp.setActiveStatus(account.getActiveStatus());
        resp.setCurrBal(account.getCurrBal());
        resp.setCreditLimit(account.getCreditLimit());
        resp.setCashCreditLimit(account.getCashCreditLimit());
        resp.setOpenDate(account.getOpenDate());
        resp.setExpirationDate(account.getExpirationDate());
        resp.setReissueDate(account.getReissueDate());
        resp.setCurrCycCredit(account.getCurrCycCredit());
        resp.setCurrCycDebit(account.getCurrCycDebit());
        resp.setGroupId(account.getGroupId());

        resp.setCustId(customer.getCustId());
        resp.setSsn(AccountValidator.formatSsnForDisplay(customer.getSsn()));
        resp.setDob(customer.getDob());
        resp.setFicoCreditScore(customer.getFicoCreditScore());
        resp.setFirstName(customer.getFirstName());
        resp.setMiddleName(customer.getMiddleName());
        resp.setLastName(customer.getLastName());
        resp.setAddrLine1(customer.getAddrLine1());
        resp.setAddrLine2(customer.getAddrLine2());
        resp.setCity(customer.getAddrLine3());
        resp.setStateCode(customer.getAddrStateCd());
        resp.setZipCode(customer.getAddrZip());
        resp.setCountryCode(customer.getAddrCountryCd());
        resp.setPhoneNum1(customer.getPhoneNum1());
        resp.setPhoneNum2(customer.getPhoneNum2());
        resp.setGovtIssuedId(customer.getGovtIssuedId());
        resp.setEftAccountId(customer.getEftAccountId());
        resp.setPrimaryCardHolderInd(customer.getPriCardHolderInd());

        resp.setInfoMessage(infoMessage);
        return resp;
    }
}
