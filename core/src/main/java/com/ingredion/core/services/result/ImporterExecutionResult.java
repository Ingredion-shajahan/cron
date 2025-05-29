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
        return results != null ? new java.util.ArrayList<>(results) : null;
    }

    public void setResults(List<ImporterResult> results) {
        this.results = results != null ? new java.util.ArrayList<>(results) : null;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }
}
