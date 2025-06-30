package com.ingredion.core.services.product;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;

import java.util.List;

/**
 * Interface for importing products from SharePoint.
 */
public interface ProductImporter {

    /**
     * Import products from SharePoint.
     *
     * @param options importer options
     * @return list of importer results
     */
    List<ImporterResult> importProducts(ImporterOptions options);
}
