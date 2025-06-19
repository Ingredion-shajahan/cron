package com.ingredion.core.services.product.impl;

import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.product.ProductImporter;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.replication.ImporterReplicationService;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.traits.ImporterLoggingTrait;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Default implementation of the ProductImporter interface.
 */
@Component(
    immediate = true,
    service = ProductImporter.class
)
public class DefaultProductImporter implements ProductImporter, ImporterLoggingTrait {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultProductImporter.class);

    @Reference(
            cardinality = ReferenceCardinality.MULTIPLE,
            policy = ReferencePolicy.DYNAMIC,
            service = IngredionSharePointService.class
    )
    private volatile List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    @Reference
    private ProductPageManager productPageManager;

    @Reference
    private ImporterReplicationService replicationService;

    @Override
    public List<ImporterResult> importProducts(ImporterOptions options) {
        List<ImporterResult> allResults = new ArrayList<>();
        
        for (IngredionSharePointService sharePointService : sharePointServices) {
            // only import public products
            List<Product> products = sharePointService.getProducts().stream()
                .filter(Product::isPublick)
                .collect(Collectors.toList());
                
            Region region = sharePointService.getRegion();
            List<ProductPage> productPages = productPageManager.getProductPages(region);

            List<ImporterResult> results = new ArrayList<>();
            
            for (Product product : products) {
                results.add(importProduct(region, productPages, product, options.isReplicate(), options.isForce()));
            }

            productPageManager.commit();

            results.addAll(deleteProducts(region, products));
            
            allResults.addAll(results);
        }

        logResults(allResults);
        
        return allResults;
    }

    protected synchronized void bindIngredionSharePointService(IngredionSharePointService sharePointService) {
        LOG.info("adding sharepoint service for region = {}", sharePointService.getRegion().getTitle());
        sharePointServices.add(sharePointService);
    }

    protected synchronized void unbindIngredionSharePointService(IngredionSharePointService sharePointService) {
        LOG.info("removing sharepoint service for region = {}", sharePointService.getRegion().getTitle());
        sharePointServices.remove(sharePointService);
    }

    private ImporterResult importProduct(Region region, List<ProductPage> productPages, Product product,
            boolean startWorkflow, boolean force) {
        
        ProductPage productPage = productPages.stream()
            .filter(pp -> pp.getProduct().getId().equals(product.getId()))
            .findFirst()
            .orElse(null);

        ImportStatus status;

        if (productPage != null) {
            if (force) {
                status = ImportStatus.UPDATED;
                LOG.debug("forcing update of existing product page = {}", productPage.getPage().getPath());
            } else {
                status = product.getModified().after(productPage.getProduct().getModified()) ?
                    ImportStatus.UPDATED : ImportStatus.IGNORED;

                if (status == ImportStatus.UPDATED) {
                    LOG.debug("updating existing product page = {}", productPage.getPage().getPath());
                } else {
                    LOG.trace("ignoring existing product page = {}", productPage.getPage().getPath());
                }
            }
        } else {
            productPage = productPageManager.createProductPage(region, product);
            LOG.debug("created product page = {}", productPage.getPage().getPath());
            status = ImportStatus.CREATED;
        }

        if (status != ImportStatus.IGNORED) {
            productPageManager.updateProductPageProperties(productPage, product);

            if (startWorkflow) {
                // page created/updated, initiate workflow
                replicationService.startRequestForActivationWorkflow(productPage.getPage().getPath());
            }
        }

        return ImporterResult.fromPage(productPage.getPage(), status);
    }

    private List<ImporterResult> deleteProducts(Region region, List<Product> products) {
        List<ImporterResult> results = new ArrayList<>();

        List<Integer> ids = products.stream()
            .map(Product::getId)
            .collect(Collectors.toList());

        for (ProductPage productPage : productPageManager.getProductPages(region)) {
            if (!ids.contains(productPage.getProduct().getId())) {
                LOG.info("deleting product page = {}", productPage.getPage().getPath());
                results.add(ImporterResult.fromPage(productPage.getPage(), ImportStatus.DELETED));
                productPageManager.deleteProductPage(region, productPage.getProduct());
            }
        }

        productPageManager.commit();

        return results;
    }
}
