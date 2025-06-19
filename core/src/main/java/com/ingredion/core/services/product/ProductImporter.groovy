

import com.ingredion.core.services.options.ImporterOptions
import com.ingredion.core.services.result.ImporterResult

interface ProductImporter {

    /**
     * Import products from SharePoint.
     *
     * @param options importer options
     * @return list of importer results
     */
    List<ImporterResult> importProducts(ImporterOptions options)
}