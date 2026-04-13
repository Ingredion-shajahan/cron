package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.pdp.ContentFragmentService;
import com.ingredion.core.services.pdp.IngredionProductsService;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.sharepoint.impl.SharePointConfig;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.*;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
/**
 * Implements IngredionProductsService to support product data import from SharePoint
 * to AEM Content Fragments.
 */
@Component(
        service = IngredionProductsService.class,
        immediate = true
)
public class IngredionProductsServiceImpl implements IngredionProductsService {
    private static final Logger LOG = LoggerFactory.getLogger(IngredionProductsService.class);
    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    private ResourceResolver resourceResolver;

    @Reference
    private ContentFragmentService contentFragmentService;
    @Reference
    private ProductManager productManager;
    @Reference
    private IngredionAssetManager assetManager;
    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();
    private Region region;
    //private LoadingCache<String, Object> cache;
    private volatile String regionName, regionTitle;
    /**
     * Returns the Region object with current region name and title.
     * @return Region object representing region config
     */
    @Override
    public Region getRegion() {
        region = new Region(regionName, regionName, regionTitle);
        LOG.info("regionName {}, regionName {}, regionTitle {}", regionName, regionName, regionTitle);
        return region;
    }
    /**
     * Orchestrates the import of product and configuration data from SharePoint
     * into corresponding AEM Content Fragments.
     * Handles mapping, fragment creation, and commits changes with error handling.
     */
    ImporterOptions options ;

    @Override
    public List<ImporterResult> importProductData(ImporterOptions options) {
    this.options = options;
    List<ImporterResult> results = new ArrayList<>();
        LOG.info("my inside importProductData");
        List<Application> applications = null;
        List<SubApplication> subApplications = null;
        List<Attribute> attributes = null;
        List<DocumentType> documentType = null;
        List<Product> products = null;

        String region = StringUtils.EMPTY;
        List<Map<String, Object>> applicationsMaps = null;
        List<Map<String, Object>> subApplicationsMaps = null;
        List<Map<String, Object>> attributesMaps = null;
        List<Map<String, Object>> documentTypeMaps = null;
        List<Map<String, Object>> productMaps = null;
        try {
            for (IngredionSharePointService sharePointService : sharePointServices) {
            	LOG.info("inside for loop");
                region = sharePointService.getRegion().getName();
                applications = sharePointService.getApplications();
                subApplications = sharePointService.getSubApplications();
                attributes = sharePointService.getAttributes();
                documentType = sharePointService.getDocumentTypes();
                products = sharePointService.getProducts();
                String cfNodeName = "id";
                LOG.info("my region is {}",region);
                List<String> applicationCfList = productManager.getCfIds(sharePointService.getRegion(),IngredionImporterConstants.CF_PARENT_FOLDER + "applications");
                List<String> subApplicationCfList = productManager.getCfIds(sharePointService.getRegion(),IngredionImporterConstants.CF_PARENT_FOLDER + "sub-applications");
                List<String> attributeCfList = productManager.getCfIds(sharePointService.getRegion(),IngredionImporterConstants.CF_PARENT_FOLDER + "attributes");
                List<String> documentTypeCfList = productManager.getCfIds(sharePointService.getRegion(),IngredionImporterConstants.CF_PARENT_FOLDER + "document-type");
                LOG.info("my document type CF is {}",documentTypeCfList);
                List<String> applicationSharepointIds = applications.stream()
                        .map(Application::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                List<String> subApplicationSharepointIds = subApplications.stream()
                        .map(SubApplication::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                List<String> attributeSharepointIds = attributes.stream()
                        .map(Attribute::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                List<String> documentTypeSharepointIds = documentType.stream()
                        .map(DocumentType::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                                
                List<String> productSpIds = products.stream()
                        .map(Product::getId)
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                LOG.info("my documenttypes are {}",documentTypeSharepointIds);
                
                List<String> productsCfList = productManager.getCfIds(sharePointService.getRegion(),IngredionImporterConstants.CF_PARENT_FOLDER + "products");

                applicationsMaps = getApplicationsAsMap(applications);
                results.addAll(doCreateContentFragments(resourceResolver, cfNodeName, applicationsMaps, IngredionImporterConstants.APPLICATIONS_CFM_PATH, region, IngredionImporterConstants.CF_PARENT_FOLDER + "applications"));

                subApplicationsMaps = getSubApplicationsAsMap(subApplications);
                results.addAll(doCreateContentFragments(resourceResolver, cfNodeName, subApplicationsMaps, IngredionImporterConstants.SUB_APPLICATIONS_CFM_PATH, region, IngredionImporterConstants.CF_PARENT_FOLDER + "sub-applications"));

                attributesMaps = getAttributesAsMap(attributes);
                results.addAll(doCreateContentFragments(resourceResolver, cfNodeName, attributesMaps, IngredionImporterConstants.ATTRIBUTES_CFM_PATH, region, IngredionImporterConstants.CF_PARENT_FOLDER + "attributes"));

                documentTypeMaps = getDocTypeAsMap(documentType);
                results.addAll(doCreateContentFragments(resourceResolver, cfNodeName, documentTypeMaps, IngredionImporterConstants.DOCTYPE_CFM_PATH, region, IngredionImporterConstants.CF_PARENT_FOLDER + "document-type"));

                productMaps = getProductsAsMap(products);
                results.addAll(doCreateContentFragments(resourceResolver, "productName" , productMaps, IngredionImporterConstants.PRODUCTS_CFM_PATH, region, IngredionImporterConstants.CF_PARENT_FOLDER + "products"));

                results.addAll(deleteProducts(applicationCfList,applicationSharepointIds, resourceResolver,IngredionImporterConstants.APPLICATIONS_CFM_PATH));
                results.addAll(deleteProducts(subApplicationCfList,subApplicationSharepointIds, resourceResolver, IngredionImporterConstants.SUB_APPLICATIONS_CFM_PATH));
                results.addAll(deleteProducts(attributeCfList,attributeSharepointIds, resourceResolver, IngredionImporterConstants.ATTRIBUTES_CFM_PATH));
                results.addAll(deleteProducts(documentTypeCfList,documentTypeSharepointIds, resourceResolver, IngredionImporterConstants.DOCTYPE_CFM_PATH));
                LOG.info("before delete products method");
                results.addAll(deleteProducts(productsCfList,productSpIds, resourceResolver, IngredionImporterConstants.PRODUCTS_CFM_PATH));
                LOG.info("after delete products method");
                if (resourceResolver != null && resourceResolver.isLive() && resourceResolver.hasChanges()) {
                    resourceResolver.commit();
                    resourceResolver.refresh();
                    LOG.info("ResourceResolver changes committed successfully.");
                }
            }

        } catch (ContentFragmentException e) {
            LOG.error("Error committing the changes: {}", e.getMessage(), e);
        } catch (PersistenceException e) {
            LOG.error("Error committing the changes: {}", e.getMessage(), e);
        }
        return results;
    }

    private List<ImporterResult> deleteProducts(List<String> cfIds, List<String> sharepointIds, ResourceResolver resourceResolver, String cqModel) {
        resourceResolver.refresh();
        List<ImporterResult> results = new ArrayList<>();
        
        if(cqModel.contains("products")) {
        	
	        for (String cfpath : cfIds) {
	            Resource cfResource = resourceResolver.getResource(cfpath);
	            if (cfResource == null) continue;
	
	            Resource model = cfResource.getChild("jcr:content/data");
	            String modelPath = model == null ? null : model.getValueMap().get("cq:model", String.class);
	            String path = cfpath.substring(cfpath.lastIndexOf('/') + 1);
	            Resource data = cfResource.getChild("jcr:content/data/master");
	            String cfId= data.getValueMap().get("id", String.class);
	            LOG.info("To delete the no marked content fragment {} the id is {}", !sharepointIds.contains(cfId),cfId);
	            // If SharePoint does NOT have this ID OR the cqModel does not match, delete the content fragment
	            LOG.info("i am inside delete ");
	            if ((!sharepointIds.isEmpty() && (!sharepointIds.contains(cfId)) || (cqModel != null && !cqModel.equals(modelPath)))) {
	                results.add(new ImporterResult(cfpath, path, ImportStatus.DELETED));
	                LOG.info("CF NOT found in SharePoint IDs (marked for deletion) and the cfpath is {}.", cfId);
	                if(assetManager.deleteAssetPublish(cfResource)) {
	                	LOG.info("pre-product deleteAsset author: {} ", cfId);
	                	assetManager.deleteAsset(cfResource);
	                	LOG.info("post-product deleteAsset author: {}", cfId);
	                }else {
	                	LOG.info("no deleteAsset", cfId);
	                }
	                
	            }else {
	                LOG.info("CF with ID '{}' exists in SharePoint IDs and model matches (no action taken).", cfId);
	            }
	        }
        }else {
        	for (String cfId : cfIds) {
	            Resource cfResource = resourceResolver.getResource(cfId);
	            if (cfResource == null) continue;
	
	            Resource data = cfResource.getChild("jcr:content/data");
	            String modelPath = data == null ? null : data.getValueMap().get("cq:model", String.class);
	            String id = cfId.substring(cfId.lastIndexOf('/') + 1);
	            // If SharePoint does NOT have this ID OR the cqModel does not match, delete the content fragment
	            if (!sharepointIds.isEmpty() && (!sharepointIds.contains(id) || (cqModel != null && !cqModel.equals(modelPath)))) {
	                results.add(new ImporterResult(cfId, id, ImportStatus.DELETED));
	                LOG.info("CF with ID {} NOT found in SharePoint ID (marked for deletion).", cfId);
	                if(assetManager.deleteAssetPublish(cfResource)) {
	                	LOG.info("pre-product deleteAsset: {} ", cfId);
	                	assetManager.deleteAsset(cfResource);
	                	LOG.info("post-product deleteAsset: {}", cfId);
	                }else {
	                	LOG.info("no deleteAsset", cfId);
	                }
	                
	            }else {
	                LOG.info("CF with ID '{}' exists in SharePoint IDs and model matches (no action taken).", cfId);
	            }
	        }
        }
        return results;
    }
    /**
     * Converts a list of Product objects to a list of attribute maps suitable for content fragments.
     * @param products List of Product instances
     * @return List of attribute maps for products
     */

    public List<Map<String, Object>> getProductsAsMap(List<Product> products) {
        List<Map<String, Object>> productMap = products.stream().map(product -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", product.getId());
            map.put("modified", product.getModified());
            map.put("public", product.isPublick());
            map.put("extranet", product.isExtranet());
            map.put("productName", product.getTitle());
            map.put("taxonomyId", product.getTaxonomyId());
            //Extract Application IDs
            List<String> applicationIds = product.getApplicationTitles();
            map.put("applicationIds", applicationIds);
            LOG.info("APPLICATION IDS --{}---product name is {}- ",applicationIds,product.getTitle());

            // Extract SubApplication IDs
            List<String> subApplicationIds = product.getSubApplicationTitles();
            LOG.info("SUB-APPLICATION IDS ----- {} ",subApplicationIds);

            map.put("subApplicationIds", subApplicationIds);

            // Extract Attribute IDs
            List<String> attributeIds = product.getAttributeTitles();
            LOG.info("ATTRIBUTES IDS ----- {} ",attributeIds);
            map.put("attributeIds", attributeIds);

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
    /**
     * Converts a list of Attribute objects to a list of attribute maps.
     * @param attributes List of Attribute instances
     * @return List of attribute maps for attributes
     */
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

    /**
     * Converts a list of Application objects to a list of attribute maps.
     * @param applications List of Application instances
     * @return List of attribute maps for applications
     */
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
    /**
     * Converts a list of SubApplication objects to a list of attribute maps.
     * @param subApplications List of SubApplication instances
     * @return List of attribute maps for sub-applications
     */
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
    /**
     * Converts a list of DocumentType objects to a list of attribute maps.
     * @param documentTypes List of DocumentType instances
     * @return List of attribute maps for document types
     */
    public List<Map<String, Object>> getDocTypeAsMap(List<DocumentType> documentTypes) {
        List<Map<String, Object>> documentTypeMap =  documentTypes.stream().map(dt -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", dt.getId());
                map.put("title", dt.getTitle());
                map.put("modified", dt.getModified());
                map.put("taxonomyId", dt.getTaxonomyId());
                map.put("displayName", dt.getDisplayName());
                map.put("public", dt.isPublick());
                map.put("extranet", dt.isExtranet());
                return map;
            }).collect(Collectors.toList());
        return documentTypeMap;
    }

    /**
     * Creates or updates AEM Content Fragments for each map in the given list
     * using provided fragment model, region, and parent path.
     * @param applicationsMaps List of attribute maps for fragment data
     * @param cfModelPath Path to Content Fragment model
     * @param region Region name for content placement
     * @param parentCfPath Parent path where fragments are created
     * @throws ContentFragmentException If population or creation fails
     */

    public List<ImporterResult>  doCreateContentFragments(ResourceResolver resourceResolver, String cfNodeName, List<Map<String, Object>> applicationsMaps, String cfModelPath, String region, String parentCfPath) throws ContentFragmentException {
        LOG.info("Creating content fragment using content fragment model {}",cfModelPath);
        List<ImporterResult> results = new ArrayList<>();
        FragmentTemplate fragmentTemplate = contentFragmentService.getFragmentTpl(resourceResolver, cfModelPath);
        if (fragmentTemplate == null) {
            throw new IllegalStateException("CF Model not found at " + cfModelPath);
        }
        Map<String, Resource> cfMap = new HashMap<String, Resource>();
        if (cfNodeName.equals("productName")) {
	        Resource parentResource;
			try {
				parentResource = ResourceUtil.getOrCreateResource(resourceResolver, parentCfPath + "/" + region,
				        JcrResourceConstants.NT_SLING_FOLDER, JcrResourceConstants.NT_SLING_FOLDER, false);
				Iterable <Resource> cfResource = parentResource.getChildren();
				for (Resource resource : cfResource) {
	            	Resource meta = resource.getChild("jcr:content/data/master");
                    if (meta != null) {
                        String cfId = meta.getValueMap().get("id", String.class);
                        cfMap.put(cfId, resource);
                    }
	            }
				LOG.info("the content fragments are populated to map ");
			} catch (PersistenceException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        }
                
        for (Map<String, Object> appMap : applicationsMaps) {
            String fragmentName1 = appMap.get(cfNodeName).toString();
            String fragmentName = fragmentName1.replace(" - ", " ").replaceAll("[^a-zA-Z0-9 ]+", "").replaceAll(" ", "-").toLowerCase();

            if (fragmentName == null || fragmentName.isEmpty()) {
                LOG.warn("Skipping application with missing id: {}", appMap);
                continue;
            }
                       
            if (cfNodeName.equals("productName")) {
            	String spId =appMap.get("id").toString();
            	Resource cfResource = cfMap.get(spId);           
				if (cfResource != null) {
					LOG.info("not null");
					Resource name = cfResource.getChild("jcr:content/data/master");
	                String cfname = name.getValueMap().get(cfNodeName, String.class);
	                LOG.info("spid is {} fragname {} cfname {} path {}  ",spId, fragmentName1,cfname, cfResource.getPath());
					if (!fragmentName1.equals(cfname)) {
						LOG.info("the names are different ");
						if(assetManager.deleteAssetPublish(cfResource)) {
		                	LOG.info("pre-product deleteAsset: {} ", cfResource.getPath());
		                	assetManager.deleteAsset(cfResource);
		                	LOG.info("post-product deleteAsset: {}", cfResource.getPath());
		                }else {
		                	LOG.info("no deleteAsset", cfResource.getPath());
		                }
					}
				} 
             }
                        LOG.info("end comparision ");
                        
        ContentFragment fragment = contentFragmentService.getOrCreateFragment(
                resourceResolver, parentCfPath + "/" + region, fragmentName, fragmentTemplate, results, appMap, options);

        if (fragment == null) {
            throw new IllegalStateException("Failed to create CF for " + fragmentName);
        }

    }
    
        return results;
    }
    /**
     * OSGi activation hook that initializes the resource resolver using taxonomyManager subservice.
     * @param config SharePoint configuration object
     * @throws LoginException If cannot get a service resource resolver
     */
@Activate
    public synchronized void activate(SharePointConfig config) throws LoginException {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        try {
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
            regionTitle = config.region_title();
            regionName = config.region_name();
            getRegion();
            LOG.info("Activation Completed for IngredionProductsService ");
        } catch (LoginException e) {
            LOG.error("Error getting resource resolver: {}", e.getMessage(), e);
            throw e;
        }
    }
    /**
     * OSGi activation hook that initializes the resource resolver using taxonomyManager subservice.
     * @param configuration SharePoint configuration object
     * @throws LoginException If cannot get a service resource resolver
     */

@Modified
    public synchronized void modified(SharePointConfig configuration) {
        try {
            // Ensure resourceResolver is initialized
            if (resourceResolver == null || !resourceResolver.isLive()) {
                Map<String, Object> param = new HashMap<>();
                param.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
                resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
            }
            
            regionTitle = configuration.region_title();
            regionName = configuration.region_name();
            getRegion();
        } catch (Exception e) {
            LOG.error("Error updating SharePoint service configuration: {}", e.getMessage(), e);
        }
    }

    /**
     * OSGi deactivation hook which clears out cached data.
     */

@Deactivate
    public void deactivate() {
        if (resourceResolver != null && resourceResolver.isLive()) {
            resourceResolver.close();
        }
        LOG.info("IngredionProductsService service deactivated.");
    }
}
