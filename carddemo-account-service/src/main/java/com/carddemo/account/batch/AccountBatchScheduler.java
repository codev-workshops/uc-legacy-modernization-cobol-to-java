package com.carddemo.account.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Optional scheduler for monthly interest calculation (CBACT04C / INTCALC.jcl).
 * Enable via carddemo.batch.scheduling.enabled=true.
 */
@Component
@ConditionalOnProperty(name = "carddemo.batch.scheduling.enabled", havingValue = "true")
public class AccountBatchScheduler {

    private static final Logger log = LoggerFactory.getLogger(AccountBatchScheduler.class);

    private final JobLauncher jobLauncher;
    private final Job cbact04cJob;

    public AccountBatchScheduler(JobLauncher jobLauncher, @Qualifier("cbact04cJob") Job cbact04cJob) {
        this.jobLauncher = jobLauncher;
        this.cbact04cJob = cbact04cJob;
    }

    @Scheduled(cron = "${carddemo.batch.scheduling.interest-cron:0 0 2 1 * *}")
    public void runMonthlyInterestCalculation() {
        try {
            String runDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "00";
            JobParameters params = new JobParametersBuilder()
                    .addLong("runTimestamp", System.currentTimeMillis())
                    .addString("runDate", runDate)
                    .toJobParameters();
            jobLauncher.run(cbact04cJob, params);
        } catch (Exception e) {
            log.error("Scheduled CBACT04C interest calculation failed", e);
        }
    }
}
