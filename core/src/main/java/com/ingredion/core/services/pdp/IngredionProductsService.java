package com.ingredion.core.services.pdp;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.taxonomy.models.*;

import java.io.InputStream;
import java.util.List;

public interface IngredionProductsService {
    public abstract Region getRegion();

    public abstract List<ImporterResult> importProductData(ImporterOptions options);

}

