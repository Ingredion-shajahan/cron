package com.ingredion.core.services.product.impl;


import com.adobe.cq.dam.cfm.ContentFragment;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Default implementation of the ProductPageManager interface.
 */
@Component(
        service = ProductManager.class
)

public class ProductManagerImpl implements ProductManager {
    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    private static final Logger LOG = LoggerFactory.getLogger(ProductManagerImpl.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    private ResourceResolver resourceResolver;

    @Override

    public List<ProductContentFragment> getProductPages(Region region) {
        resourceResolver.refresh();
        List<Application> applications = new ArrayList<>();
        List<SubApplication> subApplications = new ArrayList<>();
        List<Attribute> attributes = new ArrayList<>();
        for (IngredionSharePointService sharepointService : sharePointServices) {
            if (sharepointService.getRegion().getName().equalsIgnoreCase(region.getName())) {
                applications = sharepointService.getApplications();
                subApplications = sharepointService.getSubApplications();
                attributes = sharepointService.getAttributes();
                break;
            }
        }

        String cfFolderPath = "/content/dam/content-fragments/products/" + region.getName();
        Resource cfFolder = resourceResolver.getResource(cfFolderPath);
        List<ProductContentFragment> productContentFragments = new ArrayList<>();
        Resource cfRoot = resourceResolver.getResource(cfFolderPath);
        if (cfRoot != null) {
            if (cfFolder != null) {
                for (Resource cfResource : cfFolder.getChildren()) {
                    Resource jcrContent = cfResource.getChild("jcr:content");
                    if (jcrContent != null && Boolean.TRUE.equals(jcrContent.getValueMap().get("contentFragment", Boolean.class))) {
                        Resource dataResource = jcrContent.getChild("data");
                        if (dataResource != null) {
                            Product product = buildProductFromContentFragment(dataResource, applications, subApplications, attributes);
                            productContentFragments.add(new ProductContentFragment(dataResource.adaptTo(ContentFragment.class), product,cfResource));
                        }
                    }
                }
            }

        }
        return productContentFragments;

    }
    @Override
    public ProductSummary getProduct(String region, String id, QueryBuilder queryBuilder, final SlingHttpServletRequest req) {

        String productsCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_PRODUCTS + region;
        Map<String, String> predicates = new HashMap<>();
        predicates.put("type", "dam:Asset");
        predicates.put("property", "jcr:content/data/master/id");
        predicates.put("property.value", id);
        predicates.put("path", productsCfPath);
        predicates.put("p.limit", "1");
        LOG.info("Query generated getProduct() --- {}", Collections.singletonList(predicates));
        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicates), session);
        SearchResult result = query.getResult();

        for (Hit hit : result.getHits()) {
            Resource cfResource = null;
            try {
                cfResource = hit.getResource();
            } catch (RepositoryException e) {
                throw new RuntimeException(e);
            }
            return mapResourceToProductSummary(cfResource);
        }
        return null;
    }

    private ProductSummary mapResourceToProductSummary(Resource cfResource) {
        if (cfResource == null) return null;
        String cfPath = cfResource.getPath();
        String cfName = cfResource.getName();

        Resource master = cfResource.getChild("jcr:content/data/master");
        if (master == null) return null;
        ValueMap props = master.getValueMap();

        Integer id = props.get("id", Integer.class);
        String name = props.get("productName", String.class);

        return new ProductSummary(id, name, cfName, cfPath);
    }
    public List<ProductSummary> getProducts(String region, QueryBuilder queryBuilder, SlingHttpServletRequest request) {
        Session session = request.adaptTo(Session.class);

        String appsCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_APPLICATIONS + region;
        String attrsCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_ATTRIBUTES + region;
        String docTypeCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_DOCUMENT_TYPE + region;
        String subApplicationsCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_SUB_APPLICATIONS + region;
        String productsCfPath = IngredionImporterConstants.CONTENT_FRAGMENTS_PRODUCTS + region;

        Map<String, String> predicates = new HashMap<>();
        predicates.put("type", "dam:Asset");
        predicates.put("property", "jcr:content/contentFragment");
        predicates.put("property.value", "true");
        predicates.put("group.p.or", "true");
        predicates.put("group.1_path", appsCfPath);
        predicates.put("group.2_path", attrsCfPath);
        predicates.put("group.3_path", docTypeCfPath);
        predicates.put("group.4_path", subApplicationsCfPath);
        predicates.put("group.5_path", productsCfPath);

        predicates.put("p.limit", "-1");

        Query query = queryBuilder.createQuery(PredicateGroup.create(predicates), session);
        SearchResult result = query.getResult();

        List<ProductSummary> products = new ArrayList<>();
        for (Hit hit : result.getHits()) {
            try {
                Resource cfResource = hit.getResource();
                ProductSummary summary = mapResourceToProductSummary(cfResource);
                if (summary != null) {
                    products.add(summary);
                }
            } catch (RepositoryException e) {
                throw new RuntimeException(e);
            }
        }
        return products;
    }

    @Override
public List<String> getCfIds(Region region, String rootpath) {
        String cfFolderPath = rootpath +"/"+ region.getName();
        Resource cfFolder = resourceResolver.getResource(cfFolderPath);
        List<String> cfIds = new ArrayList<>();
            if (cfFolder != null) {
                for (Resource cfResource : cfFolder.getChildren()) {
                    cfIds.add(cfResource.getPath());
                        }
                    }

        return cfIds;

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

    private Product buildProductFromContentFragment(Resource cfDataResource, List<Application> applications,
                                                    List<SubApplication> subApplications, List<Attribute> attributes) {
        if (cfDataResource == null) return null;

        Resource master = cfDataResource.getChild("master");
        if (master == null) return null;
        ValueMap properties = master.getValueMap();

        Integer id = properties.get("id", Integer.class);
        Calendar lastModified = properties.get("modified", Calendar.class);
        boolean isPublic = properties.get("public", false);
        boolean isExtranet = properties.get("extranet", false);

        List<Application> applicationsForProduct = findListItems(properties, applications, "applicationIds");
        List<SubApplication> subApplicationsForProduct = findListItems(properties, subApplications, "subApplicationIds");
        List<Attribute> attributesForProduct = findListItems(properties, attributes, "attributeIds");

        String brand = properties.get("brand", String.class);
        String productName = properties.get("productName", String.class);
        Integer taxonomyId = properties.get("taxonomyId", Integer.class);
        String externalUrl = properties.get("externalUrl", String.class);
        String description = properties.get("description", String.class);
        String[] productFamily = properties.get("productFamily", String[].class);
        String[] productType = properties.get("productType", String[].class);
        String[] country = properties.get("country", String[].class);
        String[] growthPlatform = properties.get("growthPlatform", String[].class);

        return new Product(id, productName, lastModified, taxonomyId, isPublic, isExtranet,
                applicationsForProduct, subApplicationsForProduct, attributesForProduct, brand, externalUrl,
                description, productFamily, productType, country, growthPlatform);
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

