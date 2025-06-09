package com.ingredion.core.services.traits;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public interface ImporterLoggingTrait {

    Logger LOG = LoggerFactory.getLogger(ImporterLoggingTrait.class);

    default List<ImporterResult> logResults(List<ImporterResult> results) {
        return logResults(results, 0L);
    }

    default List<ImporterResult> logResults(List<ImporterResult> results, long elapsedTimeInSeconds) {
        if (LOG.isInfoEnabled()) {

            // Count occurrences for each ImportStatus
            Map<ImportStatus, Integer> statusCounts = new EnumMap<>(ImportStatus.class);
            for (ImportStatus status : ImportStatus.values()) {
                int count = (int) results.stream().filter(r -> r.getStatus() == status).count();
                statusCounts.put(status, count);
            }

            if (elapsedTimeInSeconds > 0) {
                LOG.info("imported {} items in {}s, status counts = {}", results.size(), elapsedTimeInSeconds, statusCounts);
            } else {
                LOG.info("imported {} items, status counts = {}", results.size(), statusCounts);
            }
        }
        return results;
    }
}