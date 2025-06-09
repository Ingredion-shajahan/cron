package com.ingredion.core.services.executor;

import com.ingredion.core.services.options.ImporterOptions;

/**
 * Executor service for import processes.
 /
 */
public interface ImporterExecutorService {
    /**
     * Run an import with the provided options.
     *
     * @param options import options
     */
    public abstract void runImport(ImporterOptions options);

    /**
     * Check if an import process is active.
     *
     * @return true if import is active
     */
    public abstract boolean isActive();
}
