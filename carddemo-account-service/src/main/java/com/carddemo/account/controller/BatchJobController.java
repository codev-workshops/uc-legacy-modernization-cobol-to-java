package com.carddemo.account.controller;

import com.carddemo.account.dto.BatchJobResponse;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST endpoints to trigger migrated COBOL batch jobs (CBACT01C-CBACT04C),
 * replacing JCL job submissions (READACCT.jcl, READCARD.jcl, READXREF.jcl, INTCALC.jcl).
 */
@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    private final JobLauncher jobLauncher;
    private final Job cbact01cJob;
    private final Job cbact02cJob;
    private final Job cbact03cJob;
    private final Job cbact04cJob;

    public BatchJobController(
            JobLauncher jobLauncher,
            @Qualifier("cbact01cJob") Job cbact01cJob,
            @Qualifier("cbact02cJob") Job cbact02cJob,
            @Qualifier("cbact03cJob") Job cbact03cJob,
            @Qualifier("cbact04cJob") Job cbact04cJob) {
        this.jobLauncher = jobLauncher;
        this.cbact01cJob = cbact01cJob;
        this.cbact02cJob = cbact02cJob;
        this.cbact03cJob = cbact03cJob;
        this.cbact04cJob = cbact04cJob;
    }

    @PostMapping("/cbact01c")
    public ResponseEntity<BatchJobResponse> runCbact01c() throws Exception {
        return ResponseEntity.ok(launch(cbact01cJob, baseParams().toJobParameters()));
    }

    @PostMapping("/cbact02c")
    public ResponseEntity<BatchJobResponse> runCbact02c() throws Exception {
        return ResponseEntity.ok(launch(cbact02cJob, baseParams().toJobParameters()));
    }

    @PostMapping("/cbact03c")
    public ResponseEntity<BatchJobResponse> runCbact03c() throws Exception {
        return ResponseEntity.ok(launch(cbact03cJob, baseParams().toJobParameters()));
    }

    @PostMapping("/cbact04c")
    public ResponseEntity<BatchJobResponse> runCbact04c(
            @RequestParam(value = "runDate", required = false) String runDate) throws Exception {
        String effectiveRunDate = (runDate == null || runDate.isBlank())
                ? LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "00"
                : runDate.trim();
        JobParameters params = baseParams()
                .addString("runDate", effectiveRunDate)
                .toJobParameters();
        return ResponseEntity.ok(launch(cbact04cJob, params));
    }

    private JobParametersBuilder baseParams() {
        return new JobParametersBuilder()
                .addLong("runTimestamp", System.currentTimeMillis());
    }

    private BatchJobResponse launch(Job job, JobParameters params) throws Exception {
        JobExecution execution = jobLauncher.run(job, params);
        Map<String, Object> summary = new LinkedHashMap<>();
        execution.getExecutionContext().entrySet()
                .forEach(entry -> summary.put(entry.getKey(), entry.getValue()));
        return new BatchJobResponse(
                job.getName(),
                execution.getId(),
                execution.getStatus().name(),
                execution.getExitStatus().getExitCode(),
                summary
        );
    }
}
