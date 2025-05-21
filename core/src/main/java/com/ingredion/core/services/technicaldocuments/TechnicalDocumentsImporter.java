package com.ingredion.core.services.technicaldocuments;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;

import java.util.List;

public interface TechnicalDocumentsImporter  {
    public abstract List<ImporterResult> importTechnicalDocuments(ImporterOptions options);
}
