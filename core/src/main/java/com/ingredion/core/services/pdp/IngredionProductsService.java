package com.ingredion.core.services.pdp;

import com.ingredion.core.services.taxonomy.models.*;

import java.io.InputStream;
import java.util.List;

public interface IngredionProductsService {
    public abstract Region getRegion();

    public abstract void importProductData();

}

