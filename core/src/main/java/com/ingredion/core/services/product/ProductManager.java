package com.ingredion.core.services.product;

import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;

import java.util.List;

public interface ProductManager {
    /**
     * Get all product pages for a region.
     *
     * @param region the region
     * @return list of product pages
     */
    List<ProductContentFragment> getProductPages(Region region);
    /**
     * Persist all changes.
     */
    void commit();

    /**
     * Revert all pending changes.
     */
    void revert();
}
