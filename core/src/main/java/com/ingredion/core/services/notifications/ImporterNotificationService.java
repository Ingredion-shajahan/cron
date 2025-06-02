package com.ingredion.core.services.notifications;

import com.ingredion.core.services.result.ImporterExecutionResult;
/**
 * Notification service for importer results.
 */
public interface ImporterNotificationService {

    /**
     * Send a notification of a completed import.
     *
     * @param result execution result
     */
    void notify(ImporterExecutionResult result);

    /**
     * Send a notification for an import failure due to unexpected exception.
     *
     * @param throwable error
     */
    void notify(Throwable throwable);
}
