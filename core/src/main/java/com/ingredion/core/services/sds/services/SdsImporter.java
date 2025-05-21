package com.ingredion.core.services.sds.services;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;

import java.util.List;

public interface SdsImporter{
    /**
     * Import SDS documents into the DAM.
     *
     * @param options importer options
     * @return list of importer results
     */
    public abstract List<ImporterResult> importSdsDocuments(ImporterOptions options);

    /**
     * Import SDS locales from the SDS database into the JCR.
     *
     * @return list of importer results
     */
    public abstract List<ImporterResult> importSdsLocales();
}
