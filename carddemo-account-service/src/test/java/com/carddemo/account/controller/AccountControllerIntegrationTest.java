package com.carddemo.account.controller;

import com.carddemo.account.dto.AccountUpdateRequest;
import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.CardXref;
import com.carddemo.account.entity.Customer;
import com.carddemo.account.exception.CobolMessages;
import com.carddemo.account.repository.AccountRepository;
import com.carddemo.account.repository.CardXrefRepository;
import com.carddemo.account.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CardXrefRepository cardXrefRepository;

    @BeforeEach
    void setUp() {
        cardXrefRepository.deleteAll();
        accountRepository.deleteAll();
        customerRepository.deleteAll();

        Account acct = new Account();
        acct.setAcctId(100L);
        acct.setActiveStatus("Y");
        acct.setCurrBal(new BigDecimal("500.00"));
        acct.setCreditLimit(new BigDecimal("5000.00"));
        acct.setCashCreditLimit(new BigDecimal("1000.00"));
        acct.setOpenDate(LocalDate.of(2020, 1, 15));
        acct.setExpirationDate(LocalDate.of(2028, 1, 15));
        acct.setReissueDate(LocalDate.of(2025, 1, 15));
        acct.setCurrCycCredit(new BigDecimal("100.00"));
        acct.setCurrCycDebit(new BigDecimal("250.00"));
        acct.setGroupId("A000000000");
        accountRepository.save(acct);

        Customer cust = new Customer();
        cust.setCustId(200L);
        cust.setFirstName("Jane");
        cust.setMiddleName("Marie");
        cust.setLastName("Doe");
        cust.setAddrLine1("100 Main St");
        cust.setAddrLine2("Suite 4");
        cust.setAddrLine3("New York");
        cust.setAddrStateCd("NY");
        cust.setAddrCountryCd("USA");
        cust.setAddrZip("10001");
        cust.setPhoneNum1("(212)555-1234");
        cust.setPhoneNum2("(646)555-5678");
        cust.setSsn("123456789");
        cust.setGovtIssuedId("DL123456");
        cust.setDob(LocalDate.of(1985, 5, 20));
        cust.setEftAccountId("0012345678");
        cust.setPriCardHolderInd("Y");
        cust.setFicoCreditScore(750);
        customerRepository.save(cust);

        cardXrefRepository.save(new CardXref("4000123456789012", 200L, 100L));
    }

    @Test
    void getAccount_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/accounts/00000000100"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAccount_returnsCombinedViewMatchingCoactvwc() throws Exception {
        mockMvc.perform(get("/api/accounts/00000000100")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acctId").value("00000000100"))
                .andExpect(jsonPath("$.activeStatus").value("Y"))
                .andExpect(jsonPath("$.currBal").value(500.00))
                .andExpect(jsonPath("$.creditLimit").value(5000.00))
                .andExpect(jsonPath("$.custId").value(200))
                .andExpect(jsonPath("$.ssn").value("123-45-6789"))
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.infoMessage").value(CobolMessages.VIEW_INFORM_OUTPUT));
    }

    @Test
    void getAccount_returns400ForInvalidIdAnd404ForMissingRecords() throws Exception {
        mockMvc.perform(get("/api/accounts/00000000000")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(CobolMessages.ACCT_NOT_VALID_11_DIGITS));

        mockMvc.perform(get("/api/accounts/00000000999")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(CobolMessages.DID_NOT_FIND_ACCT_IN_CARDXREF));

        // Xref exists, Account master missing
        cardXrefRepository.save(new CardXref("4000999999999999", 200L, 101L));
        mockMvc.perform(get("/api/accounts/00000000101")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(CobolMessages.DID_NOT_FIND_ACCT_IN_ACCTDAT));

        // Xref and Account exist, Customer master missing
        Account orphan = new Account();
        orphan.setAcctId(102L);
        orphan.setActiveStatus("Y");
        orphan.setCurrBal(BigDecimal.ZERO);
        orphan.setCreditLimit(BigDecimal.TEN);
        orphan.setCashCreditLimit(BigDecimal.TEN);
        orphan.setCurrCycCredit(BigDecimal.ZERO);
        orphan.setCurrCycDebit(BigDecimal.ZERO);
        accountRepository.save(orphan);
        cardXrefRepository.save(new CardXref("4000888888888888", 999L, 102L));
        mockMvc.perform(get("/api/accounts/00000000102")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(CobolMessages.DID_NOT_FIND_CUST_IN_CUSTDAT));
    }

    @Test
    void updateAccount_commitsAccountAndCustomerAtomically() throws Exception {
        AccountUpdateRequest req = buildRequestFromFixture();
        req.setCreditLimit(new BigDecimal("7500.00"));
        req.setLastName("Smith");
        req.setFicoCreditScore("790");

        mockMvc.perform(put("/api/accounts/00000000100")
                        .with(httpBasic("USER0001", "PASSWORD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditLimit").value(7500.00))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.ficoCreditScore").value(790))
                .andExpect(jsonPath("$.infoMessage").value(CobolMessages.UPDATE_CONFIRM_SUCCESS));

        Account updatedAcct = accountRepository.findById(100L).orElseThrow();
        Customer updatedCust = customerRepository.findById(200L).orElseThrow();
        assertThat(updatedAcct.getCreditLimit()).isEqualByComparingTo("7500.00");
        assertThat(updatedCust.getLastName()).isEqualTo("Smith");
        assertThat(updatedCust.getFicoCreditScore()).isEqualTo(790);
    }

    @Test
    void updateAccount_detectsNoChangesAndRejectsInvalidInput() throws Exception {
        AccountUpdateRequest unchanged = buildRequestFromFixture();
        mockMvc.perform(put("/api/accounts/00000000100")
                        .with(httpBasic("USER0001", "PASSWORD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(unchanged)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.infoMessage").value(CobolMessages.NO_CHANGES_DETECTED));

        AccountUpdateRequest invalid = buildRequestFromFixture();
        invalid.setPhoneNum1("(999)555-1234");
        mockMvc.perform(put("/api/accounts/00000000100")
                        .with(httpBasic("USER0001", "PASSWORD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Phone Number 1: Not valid North America general purpose area code"));
    }

    private AccountUpdateRequest buildRequestFromFixture() {
        AccountUpdateRequest req = new AccountUpdateRequest();
        req.setActiveStatus("Y");
        req.setCurrBal(new BigDecimal("500.00"));
        req.setCreditLimit(new BigDecimal("5000.00"));
        req.setCashCreditLimit(new BigDecimal("1000.00"));
        req.setOpenDate("2020-01-15");
        req.setExpirationDate("2028-01-15");
        req.setReissueDate("2025-01-15");
        req.setCurrCycCredit(new BigDecimal("100.00"));
        req.setCurrCycDebit(new BigDecimal("250.00"));
        req.setGroupId("A000000000");

        req.setSsn("123-45-6789");
        req.setDob("1985-05-20");
        req.setFicoCreditScore("750");
        req.setFirstName("Jane");
        req.setMiddleName("Marie");
        req.setLastName("Doe");
        req.setAddrLine1("100 Main St");
        req.setAddrLine2("Suite 4");
        req.setCity("New York");
        req.setStateCode("NY");
        req.setZipCode("10001");
        req.setCountryCode("USA");
        req.setPhoneNum1("(212)555-1234");
        req.setPhoneNum2("(646)555-5678");
        req.setGovtIssuedId("DL123456");
        req.setEftAccountId("0012345678");
        req.setPrimaryCardHolderInd("Y");
        return req;
    }
}
