package com.ingredion.core.services.product.impl;

import com.day.cq.commons.Filter;
import com.day.cq.commons.jcr.JcrConstants;
import com.day.cq.commons.jcr.JcrUtil;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.taxonomy.models.Application;
import com.ingredion.core.services.taxonomy.models.Attribute;
import com.ingredion.core.services.taxonomy.models.ListItem;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SubApplication;
import com.ingredion.core.services.taxonomy.services.TaxonomyManager;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Default implementation of the ProductPageManager interface.
 */
@Component(
    service = ProductPageManager.class
)
public class DefaultProductPageManager implements ProductPageManager {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultProductPageManager.class);

    protected static final String INGREDIENTS_ROOT_PATH = "/content/ingredion-com/ingredients";
    protected static final String TEMPLATE_INGREDIENT_DETAIL = "/conf/ingredion-com/settings/wcm/templates/product-detail-page-template";

    private static final Filter<Page> PRODUCTS = new Filter<Page>() {
        @Override
        public boolean includes(Page page) {
            /*if(page!=null) {
                return page.getTemplate().getPath().equals(TEMPLATE_INGREDIENT_DETAIL);
            }*/
            return true;
        }
    };

    @Reference
    private TaxonomyManager taxonomyManager;

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    private ResourceResolver resourceResolver;

    @Override
    public ProductPage getProductPage(Region region, Integer id) {
        List<ProductPage> pages = getProductPages(region);
        return pages.stream()
            .filter(productPage -> productPage.getProduct().getId().equals(id))
            .findFirst()
            .orElse(null);
    }

    @Override
    public ProductPage getProductPage(Region region, Product product) {
        return getProductPage(region, product.getId());
    }

    @Override
    public List<ProductPage> getProductPages(Region region) {
        resourceResolver.refresh();

        List<Application> applications = taxonomyManager.getApplications(region);
        List<SubApplication> subApplications = taxonomyManager.getSubApplications(region);
        List<Attribute> attributes = taxonomyManager.getAttributes(region);

        Page parentPage = getParentPage(region);
        List<ProductPage> productPages = new ArrayList<>();

        if (parentPage != null) {
            Iterator<Page> children = parentPage.listChildren(PRODUCTS);
            for (Iterator<Page> it = children; it.hasNext(); ) {
                Page page = it.next();
                productPages.add(buildProductPage(page, applications, subApplications, attributes));
            }
        }

        return productPages;
    }

    @Override
    public ProductPage createProductPage(Region region, Product product) {
        String name = JcrUtil.createValidName(product.getTitle().replace(" - ", " ").replaceAll("[^a-zA-Z0-9 ]+", ""),
                JcrUtil.HYPHEN_LABEL_CHAR_MAPPING);

        Page page = getPageManager().getPage(INGREDIENTS_ROOT_PATH + "/" + region.getName() + "/" + name);

        if (page == null) {
            try {
                page = getPageManager().create(INGREDIENTS_ROOT_PATH + "/" + region.getName(), name, TEMPLATE_INGREDIENT_DETAIL,
                        product.getTitle(), false);
            } catch (WCMException e) {
                throw new RuntimeException(e);
            }

            createDefaultContent(region, page);
        }

        return new ProductPage(page, product);
    }

    private void createDefaultContent(Region region, Page page) {
        resourceResolver.refresh();

        Page defaultContentPage = getPageManager().getPage(INGREDIENTS_ROOT_PATH + "/" + region.getName());

        Node content = defaultContentPage.getContentResource().adaptTo(Node.class);
        Node par = null;
        
        try {
            if (content.hasNode("par")) {
                par = content.getNode("par");
            }

            if (par != null) {
                JcrUtil.copy(par, page.getContentResource().adaptTo(Node.class), par.getName());
            } else {
                LOG.warn("no default content found for page = {}", defaultContentPage.getPath());
            }
        } catch (Exception e) {
            LOG.error("Error creating default content", e);
        }
    }

    @Override
    public void updateProductPageProperties(ProductPage productPage, Product product) {
        try {
            Node content = productPage.getPage().getContentResource().adaptTo(Node.class);

            content.setProperty(JcrConstants.JCR_TITLE, product.getTitle());
            content.setProperty(IngredionImporterConstants.PROPERTY_ID, product.getId());
            content.setProperty(IngredionImporterConstants.PROPERTY_PUBLIC, product.isPublick());
            content.setProperty(IngredionImporterConstants.PROPERTY_EXTRANET, product.isExtranet());
            
            // Convert lists to String arrays
            String[] applicationTitles = product.getApplications().stream()
                .map(Application::getTitle)
                .toArray(String[]::new);
            content.setProperty(IngredionImporterConstants.PROPERTY_APPLICATION_IDS, applicationTitles);
            
            String[] subApplicationTitles = product.getSubApplications().stream()
                .map(SubApplication::getTitle)
                .toArray(String[]::new);
            content.setProperty(IngredionImporterConstants.PROPERTY_SUBAPPLICATION_IDS, subApplicationTitles);
            
            String[] attributeTitles = product.getAttributes().stream()
                .map(Attribute::getTitle)
                .toArray(String[]::new);
            content.setProperty(IngredionImporterConstants.PROPERTY_ATTRIBUTE_IDS, attributeTitles);
            
            content.setProperty(IngredionImporterConstants.PROPERTY_LAST_MODIFIED, product.getModified());
            content.setProperty(IngredionImporterConstants.PROPERTY_BRAND, product.getBrand());
            content.setProperty(IngredionImporterConstants.PROPERTY_EXTERNAL_URL, product.getExternalUrl());
            content.setProperty(IngredionImporterConstants.PROPERTY_DESCRIPTION, product.getDescription());
            content.setProperty(IngredionImporterConstants.PROPERTY_PRODUCTFAMILY, product.getProductFamily());
            content.setProperty(IngredionImporterConstants.PROPERTY_PRODUCTTYPE, product.getProductType());
            content.setProperty(IngredionImporterConstants.PROPERTY_COUNTRY, product.getCountry());
            content.setProperty(IngredionImporterConstants.PROPERTY_GROWTHPLATFORM, product.getGrowthPlatform());
        } catch (Exception e) {
            LOG.error("Error updating product page properties", e);
        }
    }

    @Override
    public void deleteProductPage(Region region, Product product) {
        ProductPage productPage = getProductPage(region, product);
        try {
            getPageManager().delete(productPage.getPage(), false);
        } catch (WCMException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void commit() {
        LOG.info("committing...");
        try {
            resourceResolver.commit();
        } catch (Exception e) {
            LOG.error("Error committing changes", e);
        }
    }

    @Override
    public void revert() {
        resourceResolver.revert();
    }

    @Activate
    protected void activate() {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "productPageManager");
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
        } catch (Exception e) {
            LOG.error("Error activating DefaultProductPageManager", e);
        }
    }

    @Deactivate
    protected void deactivate() {
        if (resourceResolver != null && resourceResolver.isLive()) {
            resourceResolver.close();
        }
    }

    private ProductPage buildProductPage(Page page, List<Application> applications,
                                         List<SubApplication> subApplications, List<Attribute> attributes) {
        ValueMap properties = page.getProperties();

        Integer id = properties.get(IngredionImporterConstants.PROPERTY_ID, Integer.class);
        Calendar lastModified = properties.get(IngredionImporterConstants.PROPERTY_LAST_MODIFIED, Calendar.class);
        boolean isPublic = properties.get(IngredionImporterConstants.PROPERTY_PUBLIC, false);
        boolean isExtranet = properties.get(IngredionImporterConstants.PROPERTY_EXTRANET, false);
        
        List<Application> applicationsForProduct = findListItems(properties, applications, IngredionImporterConstants.PROPERTY_APPLICATION_IDS);
        List<SubApplication> subApplicationsForProduct = findListItems(properties, subApplications, IngredionImporterConstants.PROPERTY_SUBAPPLICATION_IDS);
        List<Attribute> attributesForProduct = findListItems(properties, attributes, IngredionImporterConstants.PROPERTY_ATTRIBUTE_IDS);
        
        String brand = properties.get(IngredionImporterConstants.PROPERTY_BRAND, String.class);
        String externalUrl = properties.get(IngredionImporterConstants.PROPERTY_EXTERNAL_URL, String.class);
        String description = properties.get(IngredionImporterConstants.PROPERTY_DESCRIPTION, String.class);
        String[] productFamily = properties.get(IngredionImporterConstants.PROPERTY_PRODUCTFAMILY, String[].class);
        String[] productType = properties.get(IngredionImporterConstants.PROPERTY_PRODUCTTYPE, String[].class);
        String[] country = properties.get(IngredionImporterConstants.PROPERTY_COUNTRY, String[].class);
        String[] growthPlatform = properties.get(IngredionImporterConstants.PROPERTY_GROWTHPLATFORM, String[].class);

        Product product = new Product(id, page.getTitle(), lastModified, null, isPublic, isExtranet,
                applicationsForProduct, subApplicationsForProduct, attributesForProduct, brand, externalUrl, 
                description, productFamily, productType, country, growthPlatform);

        return new ProductPage(page, product);
    }

    private Page getParentPage(Region region) {
        return getPageManager().getPage(INGREDIENTS_ROOT_PATH + "/" + region.getName());
    }

    private PageManager getPageManager() {
        return resourceResolver.adaptTo(PageManager.class);
    }

    private <T extends ListItem> List<T> findListItems(ValueMap properties, List<T> items, String propertyName) {
        // Get the property values as String array
        String[] ids = properties.get(propertyName, String[].class);
        
        if (ids == null) {
            return new ArrayList<>();
        }
        
        // Filter items that match the IDs
        List<String> idList = List.of(ids);
        return items.stream()
            .filter(item -> idList.contains(item.getId().toString()))
            .collect(Collectors.toList());
    }
}
