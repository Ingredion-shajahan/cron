package com.ingredion.core.services.product;

import com.day.cq.search.QueryBuilder;
import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.services.taxonomy.models.ProductSummary;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;

import java.util.List;

public interface ProductManager {
    /**
     * Get all product pages for a region.
     *
     * @param region the region
     * @return list of product pages
     */
    List<ProductContentFragment> getProductPages(Region region);

    List<String> getCfIds(Region region, String rootpath);

    ProductSummary getProduct(String region, String id, QueryBuilder queryBuilder, SlingHttpServletRequest request);
    List<ProductSummary> getProducts(String region, String id, QueryBuilder queryBuilder, SlingHttpServletRequest request);
    /**
     * Persist all changes.
     */
    void commit();

    /**
     * Revert all pending changes.
     */
    void revert();
}
