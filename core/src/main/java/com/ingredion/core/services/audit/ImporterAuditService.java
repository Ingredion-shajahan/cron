package com.ingredion.core.services.audit;

import com.ingredion.core.services.result.ImporterExecutionResult;


import java.util.Calendar;
import java.util.List;

/**
 * Service for auditing importer operations.
 */
public interface ImporterAuditService {

    /**
     * Creates an audit record for the given execution result.
     *
     * @param result The execution result to audit
     */
    void createAuditRecord(ImporterExecutionResult result);

    /**
     * Creates an audit record for the given throwable.
     *
     * @param throwable The throwable to audit
     */
    void createAuditRecord(Throwable throwable);

    /**
     * Gets an audit record by path.
     *
     * @param path The path of the audit record
     * @return The audit record
     */
    ImporterAuditRecord getAuditRecord(String path);

    /**
     * Gets all audit records.
     *
     * @return The list of audit records
     */
    List<ImporterAuditRecord> getAuditRecords();

    /**
     * Gets audit records within the given date range.
     *
     * @param startDate The start date
     * @param endDate The end date
     * @return The list of audit records
     */
    List<ImporterAuditRecord> getAuditRecords(Calendar startDate, Calendar endDate);
}

