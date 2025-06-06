package com.ingredion.core.services.replication;

import com.ingredion.core.services.result.ImporterResult;
import org.osgi.annotation.versioning.ConsumerType;
import java.util.List;

/**
 * Replication service for imported taxonomy items and assets.
 */
@ConsumerType
public interface ImporterReplicationService {

    /**
     * Send replication requests for the given list of results.
     *
     * @param results importer results
     */
    void replicate(List<ImporterResult> results);

    /**
     * Create and start a new Request for Activation workflow for a page.
     *
     * @param pagePath page path
     */
    void startRequestForActivationWorkflow(String pagePath);
}