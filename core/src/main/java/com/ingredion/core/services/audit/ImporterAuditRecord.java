package com.ingredion.core.services.audit;

import com.day.cq.commons.jcr.JcrConstants;
import com.google.common.base.Splitter;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sharepoint.impl.DefaultIngredionSharePointService;

import javax.jcr.*;


import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ingredion.core.services.constants.IngredionImporterConstants.PROPERTY_DURATION;
import static com.ingredion.core.services.constants.IngredionImporterConstants.PROPERTY_EXCEPTION_STACK_TRACE;
import static com.ingredion.core.services.constants.IngredionImporterConstants.PROPERTY_RESULTS;

/**
 * Represents an audit record for importer operations.
 */
public class ImporterAuditRecord {
    
    private static final Logger LOG = LoggerFactory.getLogger(ImporterAuditRecord.class);

    /**
     * Creates an ImporterAuditRecord from a JCR node with option to load results.
     *
     * @param node The JCR node
     * @param loadResults Whether to load results
     * @return The ImporterAuditRecord
     */
    public static ImporterAuditRecord fromNode(Node node, boolean loadResults) {
        try {
            long duration = 0L;
            if (node.hasProperty(PROPERTY_DURATION)) {
                Property prop = node.getProperty(PROPERTY_DURATION);
                duration = Long.parseLong(prop.getValue().getString());
            }

            Calendar date = null;
            if (node.hasProperty(JcrConstants.JCR_CREATED)) {
                Property props = node.getProperty(JcrConstants.JCR_CREATED);
                date = props.getValue().getDate();
            }

            String exceptionStackTrace = "";
            if (node.hasProperty(PROPERTY_EXCEPTION_STACK_TRACE)) {
                Property prop = node.getProperty(PROPERTY_EXCEPTION_STACK_TRACE);
                exceptionStackTrace = prop.getValue().getString();
            }

            String[] resultsValue = new String[0];
            if (node.hasProperty(PROPERTY_RESULTS)) {
                Property prop = node.getProperty(PROPERTY_RESULTS);
                if (prop.isMultiple()) {
                    Value[] values = prop.getValues();
                    resultsValue = new String[values.length];
                    for (int i = 0; i < values.length; i++) {
                        resultsValue[i] = values[i].getString();
                    }
                } else {
                    resultsValue = new String[]{prop.getValue().getString()};
                }
            }

            int count = resultsValue.length;

            List<ImporterResult> results = new ArrayList<>();
            if (loadResults) {
            	LOG.info("resultsValue in AuditRecord: {}", Arrays.toString(resultsValue));
                for (String value : resultsValue) {
                	LOG.info("Value: {}", value);
                	//Map<String, String> map = (Map<String, String>) MAP_SPLITTER.split(value);
					Map<String, String> map = new HashMap<>();
					String[] parts = value.split("\\|");
					for (String part : parts) {
						String[] keyValue = part.split(":", 2);
						if (keyValue.length == 2) {
							map.put(keyValue[0], keyValue[1]);
						}
					}
                    results.add(ImporterResult.fromMap(map));
                    LOG.info("result in AuditRecord: {}", results.toString());
                }
            }

            return new ImporterAuditRecord(node.getPath(), date, duration, count, results, exceptionStackTrace);
        } catch (ValueFormatException | PathNotFoundException e) {
            throw new RuntimeException("Error Reading AuditRecord from node", e);
        } catch (RepositoryException e) {
            throw new RuntimeException("Error creating ImporterAuditRecord from node", e);
        }
    }

    /**
     * Creates an ImporterAuditRecord from a JCR node without loading results.
     *
     * @param node The JCR node
     * @return The ImporterAuditRecord
     */
    public static ImporterAuditRecord fromNode(Node node) {
        return fromNode(node, false);
    }

    private String path;
    private Calendar date;
    private Long duration;
    private Integer count;
    private List<ImporterResult> results;
    private String exceptionStackTrace;

    /**
     * Constructor for ImporterAuditRecord.
     *
     * @param path The path
     * @param date The date
     * @param duration The duration
     * @param count The count
     * @param results The results
     * @param exceptionStackTrace The exception stack trace
     */
    public ImporterAuditRecord(String path, Calendar date, Long duration, Integer count,
                               List<ImporterResult> results, String exceptionStackTrace) {
        this.path = path;
        this.date = date;
        this.duration = duration;
        this.count = count;
        this.results = results;
        this.exceptionStackTrace = exceptionStackTrace;
    }

    /**
     * Gets the status counts.
     *
     * @return The status counts
     */
    public Map<String, Integer> getStatusCounts() {
        Map<String, Integer> statusCounts = new HashMap<>();
        for (ImportStatus status : ImportStatus.values()) {
            int count = 0;
            for (ImporterResult result : results) {
                if (result.getStatus() == status) {
                    count++;
                }
            }
            statusCounts.put(status.name(), count);
        }
        return statusCounts;
    }

    /**
     * Gets the path.
     *
     * @return The path
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the path.
     *
     * @param path The path
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Gets the date.
     *
     * @return The date
     */
    public Calendar getDate() {
        return date;
    }

    /**
     * Sets the date.
     *
     * @param date The date
     */
    public void setDate(Calendar date) {
        this.date = date;
    }

    /**
     * Gets the duration.
     *
     * @return The duration
     */
    public Long getDuration() {
        return duration;
    }

    /**
     * Sets the duration.
     *
     * @param duration The duration
     */
    public void setDuration(Long duration) {
        this.duration = duration;
    }

    /**
     * Gets the count.
     *
     * @return The count
     */
    public Integer getCount() {
        return count;
    }

    /**
     * Sets the count.
     *
     * @param count The count
     */
    public void setCount(Integer count) {
        this.count = count;
    }

    /**
     * Gets the results.
     *
     * @return The results
     */
    public List<ImporterResult> getResults() {
        return results;
    }

    /**
     * Sets the results.
     *
     * @param results The results
     */
    public void setResults(List<ImporterResult> results) {
        this.results = results;
    }

    /**
     * Gets the exception stack trace.
     *
     * @return The exception stack trace
     */
    public String getExceptionStackTrace() {
        return exceptionStackTrace;
    }

    /**
     * Sets the exception stack trace.
     *
     * @param exceptionStackTrace The exception stack trace
     */
    public void setExceptionStackTrace(String exceptionStackTrace) {
        this.exceptionStackTrace = exceptionStackTrace;
    }

	/*
	 * @Override public String toString() { return Objects.toStringHelper(this)
	 * .add("path", path) .add("results", results.size()) .toString(); }
	 */
    
    /*
    @Override
    public String toString() {
        return "AuditRecord{" +
                "path=" + path +
                ", results=" + results.size() +
                '}';
    }   */
    
    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("path", path)
                .append("results", results.size())
                .toString();
    }
    
	    
}
