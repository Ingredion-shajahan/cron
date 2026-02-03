package com.ingredion.core.services.product;

import com.day.cq.search.QueryBuilder;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;

import java.util.List;
import java.util.Map;

public interface ProductManager {
    /**
     * Get all product pages for a region.
     *
     * @param region the region
     * @return list of product pages
     */
    List<ProductContentFragment> getProductPages(Region region);

    List<String> getCfIds(Region region, String rootpath);

    List<Product> getProducts(Region region);

    List<Application> getApplications(Region region);

    List<SubApplication> getSubApplications(Region region);

    List<Attribute> getAttributes(Region region);

    List<DocumentType> getDocumentTypes(Region region);

    DocumentType getDocumentType(Region region, String docType);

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

	Map<Integer, Resource> getCfIdsCon(Region region, String rootpath);
}
