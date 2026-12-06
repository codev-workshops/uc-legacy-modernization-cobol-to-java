package com.carddemo.account.dto;

import java.util.Map;

public class BatchJobResponse {

    private String jobName;
    private Long executionId;
    private String status;
    private String exitCode;
    private Map<String, Object> summary;

    public BatchJobResponse() {
    }

    public BatchJobResponse(String jobName, Long executionId, String status, String exitCode, Map<String, Object> summary) {
        this.jobName = jobName;
        this.executionId = executionId;
        this.status = status;
        this.exitCode = exitCode;
        this.summary = summary;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public Long getExecutionId() {
        return executionId;
    }

    public void setExecutionId(Long executionId) {
        this.executionId = executionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExitCode() {
        return exitCode;
    }

    public void setExitCode(String exitCode) {
        this.exitCode = exitCode;
    }

    public Map<String, Object> getSummary() {
        return summary;
    }

    public void setSummary(Map<String, Object> summary) {
        this.summary = summary;
    }
}
