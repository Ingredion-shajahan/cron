package com.ingredion.core.services.product;

import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;

import java.util.List;

/**
 * Interface for managing product pages.
 */
public interface ProductPageManager {

    /**
     * Get a product page by region and ID.
     *
     * @param region the region
     * @param id the product ID
     * @return the product page
     */
    ProductPage getProductPage(Region region, Integer id);

    /**
     * Get a product page by region and product.
     *
     * @param region the region
     * @param product the product
     * @return the product page
     */
    ProductPage getProductPage(Region region, Product product);

    /**
     * Get all product pages for a region.
     *
     * @param region the region
     * @return list of product pages
     */
    List<ProductPage> getProductPages(Region region);

    /**
     * Create a new product page.
     *
     * @param region the region
     * @param product the product
     * @return the created product page
     */
    ProductPage createProductPage(Region region, Product product);

    /**
     * Update product page properties.
     *
     * @param productPage the product page
     * @param product the product
     */
    void updateProductPageProperties(ProductPage productPage, Product product);

    /**
     * Delete a product page.
     *
     * @param region the region
     * @param product the product
     */
    void deleteProductPage(Region region, Product product);

    /**
     * Persist all changes.
     */
    void commit();

    /**
     * Revert all pending changes.
     */
    void revert();
}
