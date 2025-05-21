package com.ingredion.core.services.result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

public class ImporterExecutionResult {
    private static final Logger LOG = LoggerFactory.getLogger(ImporterExecutionResult.class);

    private List<ImporterResult> results;
    private long duration;

    public ImporterExecutionResult(List<ImporterResult> results, long duration) {
        this.setResults(results);
        this.setDuration(duration);
    }

    public List<ImporterResult> getResults() {
        try {
            return results;
        } catch (NullPointerException e) {
            LOG.error("NullPointerException in getResults(): {}", e.getMessage(), e);
            return null;
        }
    }

    public void setResults(List<ImporterResult> results) {
        try {
            this.results = results;
        } catch (NullPointerException e) {
            LOG.error("NullPointerException in setResults(): {}", e.getMessage(), e);
        }
    }

    public long getDuration() {
        try {
            return duration;
        } catch (Exception e) {
            LOG.error("Exception in getDuration(): {}", e.getMessage(), e);
            return 0L;
        }
    }

    public void setDuration(long duration) {
        try {
            this.duration = duration;
        } catch (Exception e) {
            LOG.error("Exception in setDuration(): {}", e.getMessage(), e);
        }
    }
}
