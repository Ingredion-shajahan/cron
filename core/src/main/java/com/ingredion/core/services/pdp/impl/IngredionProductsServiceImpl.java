package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import com.google.common.cache.LoadingCache;
import com.ingredion.core.services.pdp.ContentFragmentService;
import com.ingredion.core.services.pdp.IngredionProductsService;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.sharepoint.impl.SharePointConfig;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Component(
        service = IngredionProductsService.class,
        immediate = true
)
public class IngredionProductsServiceImpl implements IngredionProductsService {
    private static final Logger LOG = LoggerFactory.getLogger(IngredionProductsService.class);
    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    private ResourceResolver resourceResolver;
    String parentFolderPath = "/content/dam/content-fragments/";
    @Reference
    private ContentFragmentService contentFragmentService;
    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();
    private Region region;
    private LoadingCache<String, Object> cache;
    private volatile String sharePointUrl;
    private volatile int sharePointMaxResults;
    private volatile String regionName, regionTitle;

    @Override
    public Region getRegion() {
        region = new Region(regionName, regionName, regionTitle);
        LOG.info("regionName {}, regionName {}, regionTitle {}", regionName, regionName, regionTitle);
        return region;
    }


    @Override
    public void importProductData() {
        LOG.info("inside importProductData");

        List<Application> applications = null;
        List<SubApplication> subApplications = null;
        List<Attribute> attributes = null;
        List<DocumentType> documentType = null;
        List<Product> products = null;


        String applicationsCfmPath = "/conf/ingredion/pdp/settings/dam/cfm/models/applications";
        String subApplicationsCfmPath = "/conf/ingredion/pdp/settings/dam/cfm/models/subapplications";
        String attributesCfmPath = "/conf/ingredion/pdp/settings/dam/cfm/models/attributes";
        String docTypeCfmPath = "/conf/ingredion/pdp/settings/dam/cfm/models/document-types";
        String productsCfmPath = "/conf/ingredion/pdp/settings/dam/cfm/models/products";



        String region = StringUtils.EMPTY;
        List<Map<String, Object>> applicationsMaps = null;
        List<Map<String, Object>> subApplicationsMaps = null;
        List<Map<String, Object>> attributesMaps = null;
        List<Map<String, Object>> documentTypeMaps = null;
        List<Map<String, Object>> productMaps = null;

        for (IngredionSharePointService sharePointService : sharePointServices) {
            try {
                region = sharePointService.getRegion().getName();
                applications = sharePointService.getApplications();
                subApplications = sharePointService.getSubApplications();
                attributes = sharePointService.getAttributes();
                documentType = sharePointService.getDocumentTypes();
                products = sharePointService.getProducts();
            } catch (ClassCastException e) {
                LOG.error("Failed to get items from cache : {}",  e.getMessage(), e);
            }
            try {
                LOG.info("Creating Applications Content Fragment.");

                applicationsMaps = getApplicationsAsMap(applications);
                doCreateContentFragments(applicationsMaps, applicationsCfmPath, region, parentFolderPath + "applications");

                LOG.info("Creating Sub Applications Content Fragment.");
                subApplicationsMaps = getSubApplicationsAsMap(subApplications);
                doCreateContentFragments(subApplicationsMaps, subApplicationsCfmPath, region, parentFolderPath + "sub-applications");

                LOG.info("Creating Attributes Content Fragment.");
                attributesMaps = getAttributesAsMap(attributes);
                doCreateContentFragments(attributesMaps, attributesCfmPath, region, parentFolderPath + "attributes");

                LOG.info("Creating Document Types Content Fragment.");
                documentTypeMaps = getDocTypeAsMap(documentType);
                doCreateContentFragments(documentTypeMaps, docTypeCfmPath, region, parentFolderPath + "document-type");

                LOG.info("Creating Products Content Fragment.");
                productMaps = getProductsAsMap(products);
                doCreateContentFragments(productMaps, productsCfmPath, region, parentFolderPath + "products");
                
            } catch (ContentFragmentException e) {
                LOG.error("Error creating content fragment: {}", e.getMessage(), e);
            }

        }
        try {
            if (resourceResolver != null && resourceResolver.isLive() && resourceResolver.hasChanges()) {
                resourceResolver.commit();
                resourceResolver.refresh();
                LOG.info("ResourceResolver changes committed successfully.");
            }
        } catch (PersistenceException e) {
            LOG.error("Error committing the changes: {}", e.getMessage(), e);
            resourceResolver.revert();
        }

    }

    public List<Map<String, Object>> getProductsAsMap(List<Product> products) {
        List<Map<String, Object>> productMap = products.stream().map(product -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", product.getId());
            map.put("modified", product.getModified());
            map.put("productWssid", product.getTaxonomyId());
            map.put("public", product.isPublick());
            map.put("extranet", product.isExtranet());
            map.put("product_x0020_name", product.getTitle());
            map.put("document_x0020_type", product.getTaxonomyId());
            //Extract Application IDs
            /*List<String> applicationIds = product.getApplications()
                    .stream()
                    .map(Application::getTitle)
                    .collect(Collectors.toList());
            map.put("applicationsId", applicationIds);

            // Extract SubApplication IDs
            List<String> subApplicationIds = product.getSubApplications()
                    .stream()
                    .map(SubApplication::getTitle)
                    .collect(Collectors.toList());
            map.put("subApplicationsId", subApplicationIds);

            // Extract Attribute IDs
            List<String> attributeIds = product.getAttributes()
                    .stream()
                    .map(Attribute::getTitle)
                    .collect(Collectors.toList());
            map.put("attributesId", attributeIds);*/

            map.put("brand", product.getBrand());
            map.put("externalUrl", product.getExternalUrl());
            map.put("description", product.getDescription());
            map.put("productFamily", product.getProductFamily());
            map.put("productType", product.getProductType());
            map.put("country", product.getCountry());
            map.put("growthPlatform", product.getGrowthPlatform());
            return map;
        }).collect(Collectors.toList());
        return productMap;
    }

    public List<Map<String, Object>> getAttributesAsMap(List<Attribute> attributes) {
        List<Map<String, Object>> attributesMap =  attributes.stream()
                .map(attr -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", attr.getId());
                    map.put("title", attr.getTitle());
                    map.put("modified", attr.getModified());
                    List<Integer> subApplicationIds = attr.getSubApplications().stream()
                            .map(SubApplication::getId)
                            .collect(Collectors.toList());
                    map.put("subApplicationsId", subApplicationIds);
                    return map;
                })
                .collect(Collectors.toList());
        return attributesMap;
    }

    public List<Map<String, Object>> getApplicationsAsMap(List<Application> applications) {
        List<Map<String, Object>> applicationsMap = applications.stream()
                .map(app -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", app.getId());
                    map.put("title", app.getTitle());
                    map.put("modified", app.getModified());
                    return map;
                })
                .collect(Collectors.toList());
        return applicationsMap;
    }

    public List<Map<String, Object>> getSubApplicationsAsMap(List<SubApplication> subApplications) {
        List<Map<String, Object>> subApplicationsMap = subApplications.stream()
                .map(sa -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", sa.getId());
                    map.put("title", sa.getTitle());
                    map.put("modified", sa.getModified());
                    List<Integer> applicationIds = sa.getApplications().stream()
                            .map(Application::getId)
                            .collect(Collectors.toList());
                    map.put("applicationIds", applicationIds);
                    return map;
                })
                .collect(Collectors.toList());
        return subApplicationsMap;
    }
    public List<Map<String, Object>> getDocTypeAsMap(List<DocumentType> documentTypes) {
        List<Map<String, Object>> documentTypeMap =  documentTypes.stream().map(dt -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", dt.getId());
                map.put("title", dt.getTitle());
                map.put("modified", dt.getModified());
                map.put("wssId", dt.getTaxonomyId());
                map.put("displayName", dt.getDisplayName());
                map.put("public", dt.isPublick());
                map.put("extranet", dt.isExtranet());
                return map;
            }).collect(Collectors.toList());
        return documentTypeMap;
    }

    public void doCreateContentFragments(List<Map<String, Object>> applicationsMaps, String cfModelPath, String region, String parentCfPath) throws ContentFragmentException {
        LOG.info("inside doCreateContentFragments");

        FragmentTemplate fragmentTemplate = contentFragmentService.getFragmentTpl(resourceResolver, cfModelPath);
        if (fragmentTemplate == null) {
            throw new IllegalStateException("CF Model not found at " + cfModelPath);
        }
        for (Map<String, Object> appMap : applicationsMaps) {
            String fragmentName = appMap.get("id").toString();
            if (fragmentName == null || fragmentName.isEmpty()) {
                LOG.warn("Skipping application with missing id: {}", appMap);
                continue;
            }

            ContentFragment fragment = contentFragmentService.getOrCreateFragment(
                    resourceResolver, parentCfPath + "/" + region, fragmentName, fragmentTemplate);

            if (fragment == null) {
                throw new IllegalStateException("Failed to create CF for " + fragmentName);
            }

            contentFragmentService.populateContentFragment(resourceResolver, fragment, fragmentTemplate, appMap);
            LOG.info("Fragment created: {}", fragment.getName());
        }
    }

    @Activate
    public synchronized void activate(SharePointConfig config) throws LoginException {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
        LOG.info("Activation Completed ");
    }

    @Modified
    public synchronized void modified(SharePointConfig configuration) {
        try {
            regionTitle = configuration.region_title();
            regionName = configuration.region_name();
            getRegion();
        } catch (Exception e) {
            LOG.error("Error updating SharePoint service configuration: {}", e.getMessage(), e);
        }
    }

    @Deactivate
    public void deactivate() {
        cache = null;
        LOG.info("SharePoint service deactivated.");
    }


}
