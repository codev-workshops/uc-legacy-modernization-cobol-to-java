package com.carddemo.account.parity;

import com.carddemo.account.dto.AccountViewResponse;
import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.DisclosureGroup;
import com.carddemo.account.entity.DisclosureGroupId;
import com.carddemo.account.entity.InterestTransaction;
import com.carddemo.account.entity.TransactionCategoryBalance;
import com.carddemo.account.entity.TransactionCategoryBalanceId;
import com.carddemo.account.exception.CobolMessages;
import com.carddemo.account.loader.SampleDataLoader;
import com.carddemo.account.repository.AccountRepository;
import com.carddemo.account.repository.CardRepository;
import com.carddemo.account.repository.CardXrefRepository;
import com.carddemo.account.repository.CustomerRepository;
import com.carddemo.account.repository.DisclosureGroupRepository;
import com.carddemo.account.repository.InterestTransactionRepository;
import com.carddemo.account.repository.TransactionCategoryBalanceRepository;
import com.carddemo.account.service.AccountViewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parity and Batch integration tests run directly against the real CardDemo ASCII sample files
 * in app/data/ASCII/ (50 accounts, 50 customers, 50 xrefs, 50 cards, tcatbal, discgrp).
 */
@SpringBootTest
@AutoConfigureMockMvc
class CobolParityAndBatchIntegrationTest {

    private static final Path ASCII_DATA_DIR = Path.of("..", "app", "data", "ASCII");

    @Autowired
    private SampleDataLoader sampleDataLoader;

    @Autowired
    private AccountViewService accountViewService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CardXrefRepository cardXrefRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransactionCategoryBalanceRepository tcatBalRepository;

    @Autowired
    private DisclosureGroupRepository disclosureGroupRepository;

    @Autowired
    private InterestTransactionRepository interestTransactionRepository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void loadRealCardDemoDataset() throws Exception {
        interestTransactionRepository.deleteAll();
        tcatBalRepository.deleteAll();
        disclosureGroupRepository.deleteAll();
        cardRepository.deleteAll();
        cardXrefRepository.deleteAll();
        accountRepository.deleteAll();
        customerRepository.deleteAll();

        sampleDataLoader.loadAllFromDirectory(ASCII_DATA_DIR);
    }

    @Test
    void parity_coactvwcViewMatchesSampleAsciiData() {
        assertThat(accountRepository.count()).isEqualTo(50);
        assertThat(customerRepository.count()).isEqualTo(50);
        assertThat(cardXrefRepository.count()).isEqualTo(50);
        assertThat(cardRepository.count()).isEqualTo(50);

        // Account 00000000001 -> Immanuel Madeline Kessler
        AccountViewResponse acct1 = accountViewService.getAccountView("00000000001");
        assertThat(acct1.getAcctId()).isEqualTo("00000000001");
        assertThat(acct1.getActiveStatus()).isEqualTo("Y");
        assertThat(acct1.getCurrBal()).isEqualByComparingTo("194.00");
        assertThat(acct1.getCreditLimit()).isEqualByComparingTo("2020.00");
        assertThat(acct1.getCashCreditLimit()).isEqualByComparingTo("1020.00");
        assertThat(acct1.getGroupId()).isEqualTo("A000000000");
        assertThat(acct1.getCustId()).isEqualTo(1L);
        assertThat(acct1.getFirstName()).isEqualTo("Immanuel");
        assertThat(acct1.getMiddleName()).isEqualTo("Madeline");
        assertThat(acct1.getLastName()).isEqualTo("Kessler");
        assertThat(acct1.getSsn()).isEqualTo("020-97-3888");
        assertThat(acct1.getStateCode()).isEqualTo("NC");
        assertThat(acct1.getPhoneNum1()).isEqualTo("(908)119-8310");
        assertThat(acct1.getInfoMessage()).isEqualTo(CobolMessages.VIEW_INFORM_OUTPUT);

        // Account 00000000002 -> Enrico April Rosenbaum
        AccountViewResponse acct2 = accountViewService.getAccountView("00000000002");
        assertThat(acct2.getAcctId()).isEqualTo("00000000002");
        assertThat(acct2.getCurrBal()).isEqualByComparingTo("158.00");
        assertThat(acct2.getCreditLimit()).isEqualByComparingTo("6130.00");
        assertThat(acct2.getFirstName()).isEqualTo("Enrico");
        assertThat(acct2.getLastName()).isEqualTo("Rosenbaum");
        assertThat(acct2.getSsn()).isEqualTo("587-51-8382");
    }

    @Test
    void batch_cbact01cToCbact03cExecuteViaRestForAdminOnly() throws Exception {
        // Regular USER cannot trigger batch endpoints
        mockMvc.perform(post("/api/batch/cbact01c")
                        .with(httpBasic("USER0001", "PASSWORD")))
                .andExpect(status().isForbidden());

        // CBACT01C (READACCT.jcl)
        mockMvc.perform(post("/api/batch/cbact01c")
                        .with(httpBasic("ADMIN001", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.summary.accountsProcessed").value(50))
                .andExpect(jsonPath("$.summary.vbRecordsGenerated").value(100));

        // CBACT02C (READCARD.jcl)
        mockMvc.perform(post("/api/batch/cbact02c")
                        .with(httpBasic("ADMIN001", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.summary.cardsProcessed").value(50));

        // CBACT03C (READXREF.jcl)
        mockMvc.perform(post("/api/batch/cbact03c")
                        .with(httpBasic("ADMIN001", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.summary.xrefsProcessed").value(50));
    }

    @Test
    void parity_cbact04cInterestCalculationMatchesCobolFormula() throws Exception {
        // Set non-zero category balances on Account 1 (group A000000000, rate 15.00% for type 01 / cat 0001)
        // and Account 2 (unknown group -> falls back to DEFAULT disclosure group)
        tcatBalRepository.deleteAll();
        tcatBalRepository.save(new TransactionCategoryBalance(
                new TransactionCategoryBalanceId(1L, "01", 1), new BigDecimal("1200.00")));
        tcatBalRepository.save(new TransactionCategoryBalance(
                new TransactionCategoryBalanceId(2L, "01", 1), new BigDecimal("2400.00")));

        Account acct1Before = accountRepository.findById(1L).orElseThrow();
        acct1Before.setCurrCycCredit(new BigDecimal("50.00"));
        acct1Before.setCurrCycDebit(new BigDecimal("75.00"));
        accountRepository.save(acct1Before);

        Account acct2Before = accountRepository.findById(2L).orElseThrow();
        acct2Before.setGroupId("UNKNOWNGP");
        accountRepository.save(acct2Before);

        // Ensure DEFAULT disclosure group exists for fallback check (1200-A-GET-DEFAULT-INT-RATE)
        disclosureGroupRepository.save(new DisclosureGroup(
                new DisclosureGroupId("DEFAULT", "01", 1), new BigDecimal("18.00")));

        // Expected COBOL interest:
        // Acct 1: (1200.00 * 15.00) / 1200 = 15.00 -> new bal = 194.00 + 15.00 = 209.00
        // Acct 2: (2400.00 * 18.00) / 1200 = 36.00 -> new bal = 158.00 + 36.00 = 194.00
        mockMvc.perform(post("/api/batch/cbact04c")
                        .param("runDate", "2022071800")
                        .with(httpBasic("ADMIN001", "PASSWORD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.summary.accountsUpdated").value(2))
                .andExpect(jsonPath("$.summary.transactionsCreated").value(2))
                .andExpect(jsonPath("$.summary.totalInterestPosted").value("51.00"));

        Account acct1After = accountRepository.findById(1L).orElseThrow();
        assertThat(acct1After.getCurrBal()).isEqualByComparingTo("209.00");
        assertThat(acct1After.getCurrCycCredit()).isEqualByComparingTo("0.00");
        assertThat(acct1After.getCurrCycDebit()).isEqualByComparingTo("0.00");

        Account acct2After = accountRepository.findById(2L).orElseThrow();
        assertThat(acct2After.getCurrBal()).isEqualByComparingTo("194.00");

        List<InterestTransaction> txs = interestTransactionRepository.findAllByOrderByTranIdAsc();
        assertThat(txs).hasSize(2);
        assertThat(txs.get(0).getTranId()).isEqualTo("2022071800000001");
        assertThat(txs.get(0).getTranTypeCd()).isEqualTo("01");
        assertThat(txs.get(0).getTranCatCd()).isEqualTo(5);
        assertThat(txs.get(0).getTranSource()).isEqualTo("System");
        assertThat(txs.get(0).getTranDesc()).isEqualTo("Int. for a/c 00000000001");
        assertThat(txs.get(0).getTranAmt()).isEqualByComparingTo("15.00");

        assertThat(txs.get(1).getTranId()).isEqualTo("2022071800000002");
        assertThat(txs.get(1).getTranDesc()).isEqualTo("Int. for a/c 00000000002");
        assertThat(txs.get(1).getTranAmt()).isEqualByComparingTo("36.00");
    }
}
