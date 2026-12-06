package com.carddemo.account.batch;

import com.carddemo.account.entity.Account;
import com.carddemo.account.entity.Card;
import com.carddemo.account.entity.CardXref;
import com.carddemo.account.entity.DisclosureGroup;
import com.carddemo.account.entity.DisclosureGroupId;
import com.carddemo.account.entity.InterestTransaction;
import com.carddemo.account.entity.TransactionCategoryBalance;
import com.carddemo.account.repository.AccountRepository;
import com.carddemo.account.repository.CardRepository;
import com.carddemo.account.repository.CardXrefRepository;
import com.carddemo.account.repository.DisclosureGroupRepository;
import com.carddemo.account.repository.InterestTransactionRepository;
import com.carddemo.account.repository.TransactionCategoryBalanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Spring Batch job definitions replacing legacy COBOL batch programs and JCL:
 * - cbact01cJob -> CBACT01C.cbl / READACCT.jcl (Account master sequential extract)
 * - cbact02cJob -> CBACT02C.cbl / READCARD.jcl (Card master sequential read)
 * - cbact03cJob -> CBACT03C.cbl / READXREF.jcl (Card Xref sequential read)
 * - cbact04cJob -> CBACT04C.cbl / INTCALC.jcl  (Monthly interest calculation & account balance update)
 */
@Configuration
public class AccountBatchConfig {

    private static final Logger log = LoggerFactory.getLogger(AccountBatchConfig.class);
    private static final BigDecimal TWELVE_HUNDRED = new BigDecimal("1200");
    private static final BigDecimal DEFAULT_DEBIT_REPLACEMENT = new BigDecimal("2525.00");
    private static final DateTimeFormatter DB2_TS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.000000");

    @Bean
    public Job cbact01cJob(JobRepository jobRepository, Step cbact01cStep) {
        return new JobBuilder("cbact01cJob", jobRepository)
                .start(cbact01cStep)
                .build();
    }

    @Bean
    public Step cbact01cStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            AccountRepository accountRepository) {
        return new StepBuilder("cbact01cStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("START OF EXECUTION OF PROGRAM CBACT01C");
                    List<Account> accounts = accountRepository.findAllByOrderByAcctIdAsc();
                    int defaultedDebitCount = 0;
                    int vbRecordsWritten = 0;

                    for (Account acct : accounts) {
                        BigDecimal outDebit = acct.getCurrCycDebit() != null
                                && acct.getCurrCycDebit().compareTo(BigDecimal.ZERO) == 0
                                ? DEFAULT_DEBIT_REPLACEMENT
                                : acct.getCurrCycDebit();
                        if (acct.getCurrCycDebit() != null
                                && acct.getCurrCycDebit().compareTo(BigDecimal.ZERO) == 0) {
                            defaultedDebitCount++;
                        }
                        // Mirrors VBRC-REC1 (acctId + status) and VBRC-REC2 (acctId + bal + limit + reissue year)
                        vbRecordsWritten += 2;
                        log.debug("CBACT01C ACCT-ID={} STATUS={} BAL={} OUT-DEBIT={}",
                                String.format("%011d", acct.getAcctId()),
                                acct.getActiveStatus(),
                                acct.getCurrBal(),
                                outDebit);
                    }

                    ExecutionContext jobCtx = chunkContext.getStepContext()
                            .getStepExecution().getJobExecution().getExecutionContext();
                    jobCtx.putInt("accountsProcessed", accounts.size());
                    jobCtx.putInt("defaultedDebitCount", defaultedDebitCount);
                    jobCtx.putInt("vbRecordsGenerated", vbRecordsWritten);
                    log.info("END OF EXECUTION OF PROGRAM CBACT01C (accounts={})", accounts.size());
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job cbact02cJob(JobRepository jobRepository, Step cbact02cStep) {
        return new JobBuilder("cbact02cJob", jobRepository)
                .start(cbact02cStep)
                .build();
    }

    @Bean
    public Step cbact02cStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            CardRepository cardRepository) {
        return new StepBuilder("cbact02cStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("START OF EXECUTION OF PROGRAM CBACT02C");
                    List<Card> cards = cardRepository.findAllByOrderByCardNumAsc();
                    for (Card card : cards) {
                        log.debug("CBACT02C CARD-NUM={} ACCT-ID={} STATUS={}",
                                card.getCardNum(), card.getAcctId(), card.getActiveStatus());
                    }
                    ExecutionContext jobCtx = chunkContext.getStepContext()
                            .getStepExecution().getJobExecution().getExecutionContext();
                    jobCtx.putInt("cardsProcessed", cards.size());
                    log.info("END OF EXECUTION OF PROGRAM CBACT02C (cards={})", cards.size());
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job cbact03cJob(JobRepository jobRepository, Step cbact03cStep) {
        return new JobBuilder("cbact03cJob", jobRepository)
                .start(cbact03cStep)
                .build();
    }

    @Bean
    public Step cbact03cStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            CardXrefRepository cardXrefRepository) {
        return new StepBuilder("cbact03cStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("START OF EXECUTION OF PROGRAM CBACT03C");
                    List<CardXref> xrefs = cardXrefRepository.findAllByOrderByCardNumAsc();
                    for (CardXref xref : xrefs) {
                        log.debug("CBACT03C CARD-NUM={} CUST-ID={} ACCT-ID={}",
                                xref.getCardNum(), xref.getCustId(), xref.getAcctId());
                    }
                    ExecutionContext jobCtx = chunkContext.getStepContext()
                            .getStepExecution().getJobExecution().getExecutionContext();
                    jobCtx.putInt("xrefsProcessed", xrefs.size());
                    log.info("END OF EXECUTION OF PROGRAM CBACT03C (xrefs={})", xrefs.size());
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job cbact04cJob(JobRepository jobRepository, Step cbact04cStep) {
        return new JobBuilder("cbact04cJob", jobRepository)
                .start(cbact04cStep)
                .build();
    }

    @Bean
    public Step cbact04cStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            TransactionCategoryBalanceRepository tcatBalRepository,
            AccountRepository accountRepository,
            CardXrefRepository cardXrefRepository,
            DisclosureGroupRepository disclosureGroupRepository,
            InterestTransactionRepository interestTransactionRepository) {
        return new StepBuilder("cbact04cStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    log.info("START OF EXECUTION OF PROGRAM CBACT04C");

                    String runDate = chunkContext.getStepContext().getJobParameters()
                            .getOrDefault("runDate",
                                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "00")
                            .toString();
                    if (runDate.length() > 10) {
                        runDate = runDate.substring(0, 10);
                    }

                    List<TransactionCategoryBalance> records =
                            tcatBalRepository.findAllByOrderByIdAcctIdAscIdTranTypeCdAscIdTranCatCdAsc();

                    Long currentAcctId = null;
                    Account currentAccount = null;
                    CardXref currentXref = null;
                    BigDecimal totalIntForAccount = BigDecimal.ZERO;

                    int tranIdSuffix = 0;
                    int accountsUpdated = 0;
                    int transactionsCreated = 0;
                    BigDecimal grandTotalInterest = BigDecimal.ZERO;

                    for (TransactionCategoryBalance tcb : records) {
                        Long acctId = tcb.getId().getAcctId();

                        if (currentAcctId == null || !acctId.equals(currentAcctId)) {
                            if (currentAccount != null) {
                                updateAccountBalance(currentAccount, totalIntForAccount, accountRepository);
                                accountsUpdated++;
                            }
                            totalIntForAccount = BigDecimal.ZERO;
                            currentAcctId = acctId;
                            currentAccount = accountRepository.findById(acctId)
                                    .orElseThrow(() -> new IllegalStateException("ACCOUNT NOT FOUND: " + acctId));
                            currentXref = cardXrefRepository.findFirstByAcctIdOrderByCardNumAsc(acctId)
                                    .orElseThrow(() -> new IllegalStateException("XREF NOT FOUND FOR ACCT: " + acctId));
                        }

                        // 1200-GET-INTEREST-RATE + 1200-A-GET-DEFAULT-INT-RATE
                        String groupId = currentAccount.getGroupId() == null ? "" : currentAccount.getGroupId().trim();
                        BigDecimal intRate = resolveInterestRate(
                                disclosureGroupRepository,
                                groupId,
                                tcb.getId().getTranTypeCd(),
                                tcb.getId().getTranCatCd());

                        if (intRate.compareTo(BigDecimal.ZERO) != 0) {
                            // 1300-COMPUTE-INTEREST: (TRAN-CAT-BAL * DIS-INT-RATE) / 1200
                            BigDecimal monthlyInt = tcb.getTranCatBal()
                                    .multiply(intRate)
                                    .divide(TWELVE_HUNDRED, 2, RoundingMode.HALF_UP);

                            totalIntForAccount = totalIntForAccount.add(monthlyInt);
                            grandTotalInterest = grandTotalInterest.add(monthlyInt);

                            // 1300-B-WRITE-TX
                            tranIdSuffix++;
                            String tranId = runDate + String.format("%06d", tranIdSuffix);
                            String ts = LocalDateTime.now().format(DB2_TS_FORMATTER);

                            InterestTransaction tx = new InterestTransaction();
                            tx.setTranId(tranId);
                            tx.setTranTypeCd("01");
                            tx.setTranCatCd(5);
                            tx.setTranSource("System");
                            tx.setTranDesc("Int. for a/c " + String.format("%011d", currentAccount.getAcctId()));
                            tx.setTranAmt(monthlyInt);
                            tx.setMerchantId(0L);
                            tx.setMerchantName("");
                            tx.setMerchantCity("");
                            tx.setMerchantZip("");
                            tx.setCardNum(currentXref.getCardNum());
                            tx.setOrigTs(ts);
                            tx.setProcTs(ts);

                            interestTransactionRepository.save(tx);
                            transactionsCreated++;
                        }
                    }

                    // Final account update at EOF (matches COBOL ELSE PERFORM 1050-UPDATE-ACCOUNT)
                    if (currentAccount != null) {
                        updateAccountBalance(currentAccount, totalIntForAccount, accountRepository);
                        accountsUpdated++;
                    }

                    ExecutionContext jobCtx = chunkContext.getStepContext()
                            .getStepExecution().getJobExecution().getExecutionContext();
                    jobCtx.putInt("recordsProcessed", records.size());
                    jobCtx.putInt("accountsUpdated", accountsUpdated);
                    jobCtx.putInt("transactionsCreated", transactionsCreated);
                    jobCtx.putString("totalInterestPosted", grandTotalInterest.setScale(2, RoundingMode.HALF_UP).toPlainString());
                    jobCtx.putString("runDate", runDate);

                    log.info("END OF EXECUTION OF PROGRAM CBACT04C (records={}, accountsUpdated={}, txCreated={}, totalInterest={})",
                            records.size(), accountsUpdated, transactionsCreated, grandTotalInterest);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    private void updateAccountBalance(Account account, BigDecimal totalInterest, AccountRepository accountRepository) {
        // 1050-UPDATE-ACCOUNT
        account.setCurrBal(account.getCurrBal().add(totalInterest).setScale(2, RoundingMode.HALF_UP));
        account.setCurrCycCredit(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        account.setCurrCycDebit(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        accountRepository.save(account);
    }

    private BigDecimal resolveInterestRate(
            DisclosureGroupRepository repo,
            String groupId,
            String tranTypeCd,
            Integer tranCatCd) {
        Optional<DisclosureGroup> exact = repo.findById(new DisclosureGroupId(groupId, tranTypeCd, tranCatCd));
        if (exact.isPresent()) {
            return exact.get().getIntRate();
        }
        return repo.findById(new DisclosureGroupId("DEFAULT", tranTypeCd, tranCatCd))
                .map(DisclosureGroup::getIntRate)
                .orElseThrow(() -> new IllegalStateException(
                        "ERROR READING DEFAULT DISCLOSURE GROUP for type=" + tranTypeCd + ", cat=" + tranCatCd));
    }
}
