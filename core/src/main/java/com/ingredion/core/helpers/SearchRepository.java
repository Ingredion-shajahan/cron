package com.ingredion.core.helpers;

import com.day.cq.dam.api.Asset;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.facets.Bucket;
import com.day.cq.search.facets.Facet;
import com.day.cq.search.result.SearchResult;
import com.google.common.net.MediaType;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ingredion.core.bean.*;
import com.ingredion.core.helpers.builders.DocumentSearchBuilder;
import com.ingredion.core.helpers.builders.IngredientSearchBuilder;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.day.cq.search.Predicate.SORT_ASCENDING;
import static com.day.cq.search.Predicate.SORT_DESCENDING;

public class SearchRepository {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    Gson gson = new Gson();

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req, Region region) throws RepositoryException {
        return GetIngredientListingItems(queryBuilder, productPageManager, assetManager, sdsLocaleService, req,  false,region);
    }

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req,  boolean allowEmptySearch,Region region) throws RepositoryException {
        JsonObject ingredientListingJsonObject = new JsonObject();

        IngredientSearchBuilder ingredientSearchBuilder = createIngredientSearchBuilder(req, region);
        SearchResult result = executeIngredientSearch(queryBuilder, req, ingredientSearchBuilder, false, allowEmptySearch);
        req.setAttribute("ingredientSearchResults", result);
        List<JsonObject> resultJsonObject = getIngredientResults(productPageManager, assetManager, sdsLocaleService, result, req, region);
        JsonObject facetsJsonObject = getIngredientFacets(result);

        SearchHelper searchHelper = new SearchHelper();
        long totalMatches = 0;
        if (null != result) {
            totalMatches = result.getTotalMatches();
        }
        int numberOfPages = (int) Math.ceil((double) totalMatches / (double) ingredientSearchBuilder.getPageSize());
        String count = searchHelper.GetCount(ingredientSearchBuilder.getPageSize(), ingredientSearchBuilder.getPageNumber(), numberOfPages, totalMatches);

        Gson gson = new Gson();
        ingredientListingJsonObject.addProperty("activePage", ingredientSearchBuilder.getPageNumber());
        ingredientListingJsonObject.addProperty("count", count);
        ingredientListingJsonObject.addProperty("perPage", ingredientSearchBuilder.getPageSize());
        ingredientListingJsonObject.addProperty("sortBy", ingredientSearchBuilder.getSearchSortBy());
        ingredientListingJsonObject.addProperty("totalItemsCount", totalMatches);
        ingredientListingJsonObject.addProperty("paginationCount", numberOfPages);
        ingredientListingJsonObject.add("facets", gson.toJsonTree(facetsJsonObject));
        ingredientListingJsonObject.add("appliedFacets", gson.toJsonTree(ingredientSearchBuilder.getAppliedFacetsJsonList()));
       ingredientListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));
        return ingredientListingJsonObject;
    }

    private IngredientSearchBuilder createIngredientSearchBuilder(final SlingHttpServletRequest req, Region region) {
        String applicationId = req.getParameter("applications");
        String subApplicationId = req.getParameter("subApplications");
        String productType = req.getParameter(IngredionImporterConstants.PRODUCT_TYPE);
        String searchText = getEncodedQueryParam(req);
        String searchSortBy = req.getParameter("sortBy");
        int pageNumber = 1;
        if (req.getParameter("activePage") != null) {
            pageNumber = Integer.parseInt(req.getParameter("activePage"));
        }
        int pageSize = 6;
        if (req.getParameter("perPage") != null) {
            pageSize = Integer.parseInt(req.getParameter("perPage"));
        }
        String ingredientSearchPath = "/content/dam/content-fragments/products" + IngredionConstants.SLASH + region.getName();
        List<String> applicationIdList = new ArrayList<String>();
        List<AppliedFacets> appliedFacetsJsonList = new ArrayList<>();
        if (applicationId != null && !StringUtils.isEmpty(applicationId)) {
            String[] appIds = applicationId.split(",");
            for (String app : appIds) {
                String decodedFacet = getDecodedString(app);
                applicationIdList.add(decodedFacet);
                AppliedFacets appliedFacets = new AppliedFacets(decodedFacet, app, 0, "applications");
                appliedFacetsJsonList.add(appliedFacets);
            }
        }

        List<String> subApplicationIdList = new ArrayList<String>();
        if (subApplicationId != null && !StringUtils.isEmpty(subApplicationId)) {
            String[] subAppIds = subApplicationId.split(",");
            for (String subApp : subAppIds) {
                String decodedFacet = getDecodedString(subApp);
                subApplicationIdList.add(decodedFacet);
                AppliedFacets appliedFacets = new AppliedFacets(decodedFacet, subApp, 0, "subApplications");
                appliedFacetsJsonList.add(appliedFacets);
            }
        }

        List<String> productTypeList = new ArrayList<String>();
        if (productType != null && !StringUtils.isEmpty(productType)) {
            String[] productTypes = productType.split(",");
            for (String prodType : productTypes) {
                String decodedFacet = getDecodedString(prodType);
                productTypeList.add(decodedFacet);
                AppliedFacets appliedFacets = new AppliedFacets(decodedFacet, prodType, 0, IngredionImporterConstants.PRODUCT_TYPE);
                appliedFacetsJsonList.add(appliedFacets);
            }
        }

        return new IngredientSearchBuilder(searchText, searchSortBy, pageNumber, pageSize, ingredientSearchPath,
                applicationIdList, appliedFacetsJsonList, subApplicationIdList, productTypeList);
    }

    private SearchResult executeIngredientSearch(QueryBuilder queryBuilder, final SlingHttpServletRequest req, IngredientSearchBuilder ingredientSearchBuilder, boolean countOnly, boolean allowEmptySearch) {
        Map<String, String> predicate = new HashMap<String, String>();
        if (!allowEmptySearch && StringUtils.isEmpty(ingredientSearchBuilder.getSearchText())) {
            // No longer allow for empty query searches.
            return null;
        }
        predicate.put("path", ingredientSearchBuilder.getIngredientSearchPath());
        predicate.put("type", "dam:Asset");
        predicate.put("contentfragment", "true");
        predicate.put(IngredionImporterConstants.PROPERTY, "jcr:content/data/cq:model");
        predicate.put("property.value", "/conf/ingredion/pdp/settings/dam/cfm/models/products");

        if (countOnly) {
            predicate.put("p.limit", "1");
        }
        predicate.put("fulltext", ingredientSearchBuilder.getSearchText());

        if (ingredientSearchBuilder.getApplicationIdList() != null && ingredientSearchBuilder.getApplicationIdList().size() > 0) {
            int i = 1;
            for (String appId : ingredientSearchBuilder.getApplicationIdList()) {
                if (ingredientSearchBuilder.getApplicationIdList().size() == 1) {
                    predicate.put("1_property", "jcr:content/data/master/applicationIds");
                    predicate.put("1_property.value", appId);
                } else {
                    predicate.put("1_group." + i + "_property", "jcr:content/data/master/applicationIds");
                    predicate.put("1_group." + i + "_property.value", appId);
                    predicate.put("1_group.p.or", "true");
                }
                i = i + 1;
            }
        } else {
            predicate.put("1_property", "jcr:content/data/master/applicationIds");
        }

        if (ingredientSearchBuilder.getSubApplicationIdList() != null && ingredientSearchBuilder.getSubApplicationIdList().size() > 0) {
            int i = 1;
            for (String subAppId : ingredientSearchBuilder.getSubApplicationIdList()) {
                if (ingredientSearchBuilder.getSubApplicationIdList().size() == 1) {
                    predicate.put("2_property", "jcr:content/data/master/subApplicationIds");
                    predicate.put("2_property.value", subAppId);
                } else {
                    predicate.put("2_group." + i + "_property", "jcr:content/data/master/subApplicationIds");
                    predicate.put("2_group." + i + "_property.value", subAppId);
                    predicate.put("2_group.p.or", "true");
                }
                i = i + 1;
            }
        } else {
            predicate.put("2_property", "jcr:content/data/master/subApplicationIds");
        }

        if (ingredientSearchBuilder.getProductTypeList() != null && ingredientSearchBuilder.getProductTypeList().size() > 0) {
            int i = 1;
            for (String prodType : ingredientSearchBuilder.getProductTypeList()) {
                if (ingredientSearchBuilder.getProductTypeList().size() == 1) {
                    predicate.put("3_property", "jcr:content/data/master/productType");
                    predicate.put("3_property.value", prodType);
                } else {
                    predicate.put("3_group." + i + "_property", "jcr:content/data/master/productType");
                    predicate.put("3_group." + i + "_property.value", prodType);
                    predicate.put("3_group.p.or", "true");
                }
                i = i + 1;
            }
        } else {
            predicate.put("3_property", "jcr:content/data/master/productType");
        }

        if (!StringUtils.isEmpty(ingredientSearchBuilder.getSearchSortBy()) && ingredientSearchBuilder.getSearchSortBy().equalsIgnoreCase("atoZ")) {
            predicate.put("orderby", "@jcr:content/jcr:title");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (!StringUtils.isEmpty(ingredientSearchBuilder.getSearchSortBy()) && ingredientSearchBuilder.getSearchSortBy().equalsIgnoreCase("ztoA")) {
            predicate.put("orderby", "@jcr:content/jcr:title");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else {
            predicate.put("orderby", "@jcr:score");
            predicate.put("orderby.sort", SORT_ASCENDING);
        }
        log.info("Query generated --- {}", Collections.singletonList(predicate));

        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);

        if (ingredientSearchBuilder.getPageNumber() > 0 && ingredientSearchBuilder.getPageSize() > 0) {
            query.setStart((ingredientSearchBuilder.getPageNumber() - 1) * ingredientSearchBuilder.getPageSize());
            query.setHitsPerPage(ingredientSearchBuilder.getPageSize());
        }
        return query.getResult();
    }

    private List<JsonObject> getIngredientResults(ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, SearchResult result, SlingHttpServletRequest req,  Region region) {
            List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null == result) {
            return resultJsonObject;
        }
        List<ProductContentFragment> productPageList = productPageManager.getProductPages(region);
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
            if (resource != null) {
                Resource masterDataResource = resource.getChild("jcr:content/data/master");
                if (masterDataResource == null) {
                    return resultJsonObject;
                }
                    ValueMap valueMap = masterDataResource.getValueMap();
                    JsonObject resultObject = new JsonObject();
                String title = "";
                if (valueMap.get(IngredionImporterConstants.PRODUCT_NAME, String.class) != null) {
                    title = valueMap.get(IngredionImporterConstants.PRODUCT_NAME, String.class);
                    resultObject.addProperty(IngredionImporterConstants.HEADING, title);
                }

                if (valueMap.get(IngredionImporterConstants.DESCRIPTION_OVERRIDE, String.class) != null) {
                    String description = valueMap.get(IngredionImporterConstants.DESCRIPTION_OVERRIDE, String.class);
                    resultObject.addProperty(IngredionImporterConstants.DESCRIPTION, description);
                } else if (valueMap.get(IngredionImporterConstants.DESCRIPTION, String.class) != null) {
                    String description = "<p>" + valueMap.get(IngredionImporterConstants.DESCRIPTION, String.class).replaceAll("\\<.*?\\>", "").replaceAll("&#160;", " ") + "</p>";
                    resultObject.addProperty(IngredionImporterConstants.DESCRIPTION, description);
                }else{
                    resultObject.addProperty(IngredionImporterConstants.DESCRIPTION, "<p></p>");
                }
                if (valueMap.get(IngredionImporterConstants.ID, String.class) != null) {
                    resultObject.addProperty(IngredionImporterConstants.PRODUCT_ID, valueMap.get(IngredionImporterConstants.ID, String.class));
                }
                if (valueMap.get(IngredionImporterConstants.PRODUCT_TYPE, String.class) != null) {
                    resultObject.addProperty(IngredionImporterConstants.PRODUCT_TYPE, valueMap.get(IngredionImporterConstants.PRODUCT_TYPE, String.class));
                    resultObject.addProperty("productTypeLabel", "Product Type");
                }
                if (valueMap.get(IngredionImporterConstants.HEADING, String.class) != null) {
                    resultObject.addProperty(IngredionImporterConstants.HEADING, valueMap.get(IngredionImporterConstants.HEADING, String.class));
                }
                if (valueMap.get(IngredionImporterConstants.SOLVESFOR, String.class) != null) {
                    resultObject.addProperty("SolvesFor", valueMap.get(IngredionImporterConstants.SOLVESFOR, String.class));
                }
                String[] links = valueMap.get(IngredionImporterConstants.RESOURCE_LINKS, String[].class);
                if (links != null) {
                    JsonArray resourceLinksArray = new JsonArray();
                    for (String link : links) {
                        JsonObject obj = new JsonObject();
                        obj.addProperty("resourceLink", link);
                        resourceLinksArray.add(obj);
                    }
                    resultObject.add(IngredionImporterConstants.RESOURCE_LINKS, resourceLinksArray);
                }

                resultObject.addProperty("primaryCtaLabel", "Add Sample");
                resultObject.addProperty("secondaryCtaLabel", "Learn More");
                String productName = title.replace(" - ", " ").replaceAll("[^a-zA-Z0-9 ]+", "");
                resultObject.addProperty("secondaryCtaUrl", productName.replaceAll(" ", "-").toLowerCase());
                resultObject.addProperty("baseUrl", "/bin/ingredion-com/documents-download."+region.getName() + ".download.zip?documentType=all&productId="+valueMap.get(IngredionImporterConstants.ID, String.class));
                resultObject.addProperty("documentsUrl", "/bin/ingredion-com/documents."+region.getName() +  ".view.json?productId="+valueMap.get(IngredionImporterConstants.ID, String.class));
                resultObject.addProperty(IngredionImporterConstants.PRODUCT_NAME,productName.replaceAll(" ", "-").toLowerCase());

             /*   if (req.getResourceResolver() != null && !StringUtils.isEmpty(cf.getPath())) {
                    Resource childResource = req.getResourceResolver().getResource(page.getPath());
                    Node childNode = null;
                    if (childResource != null) {
                        childNode = childResource.adaptTo(Node.class);
                    }
                    Node jcrContent = null;
                    if (childNode != null) {
                        jcrContent = childNode.getNode("jcr:content");
                        NodeIterator childrenNodes = jcrContent.getNodes();
                        while (childrenNodes.hasNext()) {
                            Node next = childrenNodes.nextNode();
                            if (next.hasProperty("sling:resourceType")) {
                                String resourceType = next.getProperty("sling:resourceType").getString();
                                if (resourceType.equalsIgnoreCase("ingredion-com/components/content/productDetailHeader")) {
                                    if (next.hasProperty("solvesFor")) {
                                        resultObject.addProperty("solvesFor", next.getProperty("solvesFor").getString());
                                        resultObject.addProperty("solvesForLabel", i18n.get("Solves For"));
                                    }
                                    if (next.hasProperty("heading")) {
                                        title = next.getProperty("heading").getString();
                                        resultObject.addProperty("heading", title);
                                    }
                                    if (next.hasProperty("description")) {
                                        resultObject.addProperty("description", next.getProperty("description").getString());
                                    }
                                }
                            }
                        }
                    }
                }*/

                if (StringUtils.isNotEmpty(valueMap.get(IngredionImporterConstants.ID, String.class))) {
                    String productId = valueMap.get(IngredionImporterConstants.ID, String.class);
                    List<TechnicalDocumentsView> technicalDocumentAssetsViewList = new ArrayList<>();
                    List<SdsDocumentView> sdsAssetsViewList = new ArrayList<>();
                    int productIdInInt = Integer.parseInt(productId);
                    Product thisProduct = productPageList.stream()
                            .filter(product -> product.getProduct().getId().equals(productIdInInt))
                            .findAny()
                            .orElse(null).getProduct();
                    IngredientAssets ingredientAssets = new IngredientAssets();
                    technicalDocumentAssetsViewList = ingredientAssets.getTechnicalDocumentAssetsViewList(assetManager, region, thisProduct);
                    sdsAssetsViewList = ingredientAssets.getSdsAssetsViewList(assetManager, thisProduct, sdsLocaleService);
                    resultObject.addProperty("numberOfDocuments", technicalDocumentAssetsViewList.size() + sdsAssetsViewList.size());
                }

                resultJsonObject.add(resultObject);
            }
            if (!resources.hasNext()) {
                resource.getResourceResolver().close();
                log.debug(" -- resource resolver is closed in getIngredientResults method - {}", resource);
            }
        }
        return resultJsonObject;
    }

    private JsonObject getIngredientFacets(SearchResult result) {
        JsonObject facetsJsonObject = new JsonObject();
        if (null == result) {
            return facetsJsonObject;
        }
        try {
            Map<String, Facet> facets = result.getFacets();
            Map<String, List<SearchFacet>> facetsListMap = new HashMap<String, List<SearchFacet>>();
            for (String key : facets.keySet()) {
                Facet facet = facets.get(key);
                if (facet.getContainsHit()) {
                    List<SearchFacet> facetList = new ArrayList<SearchFacet>();
                    for (Bucket bucket : facet.getBuckets()) {
                        Map<String, String> params = bucket.getPredicate().getParameters();
                        String encodedBucketValue = getEncodedString(bucket.getValue());
                        SearchFacet searchFacet = new SearchFacet(bucket.getValue(), encodedBucketValue, bucket.getCount());
                        if (params != null && params.containsKey(IngredionImporterConstants.PROPERTY)) {
                            if (params.get(IngredionImporterConstants.PROPERTY).contains(IngredionImporterConstants.APPLICATION_IDS)
                                    || params.get(IngredionImporterConstants.PROPERTY).contains(IngredionImporterConstants.SUB_APPLICATION_IDS)
                                    || params.get(IngredionImporterConstants.PROPERTY).contains(IngredionImporterConstants.PRODUCT_TYPE)
                                    || params.get(IngredionImporterConstants.PROPERTY).contains(IngredionImporterConstants.PRODUCT_FAMILY)) {
                                facetList.add(searchFacet);
                            }
                        }
                    }
                    facetsListMap.put(key, facetList);
                }
            }

            Iterator<Map.Entry<String, List<SearchFacet>>> facetIterator = facetsListMap.entrySet().iterator();
            while (facetIterator.hasNext()) {
                Map.Entry<String, List<SearchFacet>> entry = facetIterator.next();
                if (entry.getKey().contains("1_property") || entry.getKey().contains("1_group")) {
                    JsonObject applicationFacetsJsonObject = new JsonObject();
                    applicationFacetsJsonObject.addProperty("label", "Applications");
                    applicationFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("applications", gson.toJsonTree(applicationFacetsJsonObject));
                } else if (entry.getKey().contains("2_property") || entry.getKey().contains("2_group")) {
                    JsonObject subApplicationFacetsJsonObject = new JsonObject();
                    subApplicationFacetsJsonObject.addProperty("label", "Sub Applications");
                    subApplicationFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("subApplications", gson.toJsonTree(subApplicationFacetsJsonObject));
                } else if (entry.getKey().contains("3_property") || entry.getKey().contains("3_group")) {
                    JsonObject prodTypeFacetsJsonObject = new JsonObject();
                    prodTypeFacetsJsonObject.addProperty("label", "Product Type");
                    prodTypeFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add(IngredionImporterConstants.PRODUCT_TYPE, gson.toJsonTree(prodTypeFacetsJsonObject));
                } else if (entry.getKey().contains("4_property")) {
                    JsonObject prodFamilyFacetsJsonObject = new JsonObject();
                    prodFamilyFacetsJsonObject.addProperty("label", "Product Family");
                    prodFamilyFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add(IngredionImporterConstants.PRODUCT_FAMILY, gson.toJsonTree(prodFamilyFacetsJsonObject));
                }
            }
        } catch (RepositoryException e) {
            log.error("RepositoryException" + e.getMessage());
        }
        return facetsJsonObject;
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, final SlingHttpServletRequest req, Region region) throws RepositoryException {
        return GetSearchListingItemsByTechAndSdsDocuments(queryBuilder, req, region, false);
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, final SlingHttpServletRequest req, Region region, boolean allowEmptySearch) throws RepositoryException {
        JsonObject searchListingJsonObject = new JsonObject();

        DocumentSearchBuilder documentSearchBuilder = createDocumentSearchBuilder(req, region);
        SearchResult result = executeDocumentSearch(queryBuilder, req, documentSearchBuilder, false, allowEmptySearch);
        req.setAttribute("documentSearchResults", result);

        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();
        String noResultMessage = "";
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }

        JsonObject facetsJsonObject = getSearchListingFacetsByTechnicalandSdsDocuments(result);
        List<JsonObject> resultJsonObject = getSearchListingResultsByTechnicalAndSdsDocuments(result);

        SearchHelper searchHelper = new SearchHelper();
        long totalMatches = 0;
        if (null != result) {
           totalMatches = result.getTotalMatches();
        }
        int numberOfPages = (int) Math.ceil((double) totalMatches / (double) documentSearchBuilder.getPageSize());
        String count = searchHelper.GetCount(documentSearchBuilder.getPageSize(), documentSearchBuilder.getPageNumber(), numberOfPages, totalMatches);

        searchListingJsonObject.addProperty("activePage", documentSearchBuilder.getPageNumber());
        searchListingJsonObject.addProperty("count", count);
        searchListingJsonObject.addProperty("perPage", documentSearchBuilder.getPageSize());
        searchListingJsonObject.addProperty("sortBy", documentSearchBuilder.getSearchSortBy());
        searchListingJsonObject.addProperty("totalItemsCount", totalMatches);
        searchListingJsonObject.addProperty("paginationCount", numberOfPages);
        searchListingJsonObject.add("facets", gson.toJsonTree(facetsJsonObject));
        searchListingJsonObject.add("appliedFacets", gson.toJsonTree(documentSearchBuilder.getAppliedFacetsJsonList()));
        searchListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));

        return searchListingJsonObject;
    }

    private DocumentSearchBuilder createDocumentSearchBuilder(final SlingHttpServletRequest req, Region region) {
        String documentType = req.getParameter("documentType");
        String documentCategory = req.getParameter("documentCategory");
        List<AppliedFacets> appliedFacetsJsonList = new ArrayList<>();
        List<String> documentTypeList = new ArrayList<String>();
        if (!StringUtils.isEmpty(documentType) && documentType != null) {
            String[] documentTypeArray = documentType.split(",");
            for (String doc : documentTypeArray) {
                String decodedDocString = getDecodedString(doc);
                AppliedFacets appliedFacets = new AppliedFacets(decodedDocString, doc, 0, "documentType");
                appliedFacetsJsonList.add(appliedFacets);
                documentTypeList.add(decodedDocString);
            }
        }
        if (!StringUtils.isEmpty(documentCategory) && documentCategory != null) {
            String[] documentCategoryArray = documentCategory.split(",");
            for (String doc : documentCategoryArray) {
                String docLabel = doc;
                if (doc.equals("sds")) {
                    docLabel = "sdsDocFilter";
                } else if (doc.equals("technical")) {
                    docLabel = "techDocFilter";
                }
                AppliedFacets appliedFacets = new AppliedFacets(docLabel, doc, 0, "documentCategory");
                appliedFacetsJsonList.add(appliedFacets);
            }
        }
        String searchText = getEncodedQueryParam(req);
        String searchSortBy = req.getParameter("sortBy");
        int pageNumber = 1;
        if (req.getParameter("activePage") != null) {
            pageNumber = Integer.parseInt(req.getParameter("activePage"));
        }
        int pageSize = 6;
        if (req.getParameter("perPage") != null) {
            pageSize = Integer.parseInt(req.getParameter("perPage"));
        }

        String resourceSearchPath1 = IngredionConstants.TECHNICAL_DOCUMENT_SEARCH_PATH + IngredionConstants.SLASH + region.getName();
        String resourceSearchPath2 = IngredionConstants.SDS_DOCUMENT_SEARCH_PATH;

        return new DocumentSearchBuilder(documentCategory, searchText, searchSortBy, pageNumber, pageSize, resourceSearchPath1, resourceSearchPath2, appliedFacetsJsonList, documentTypeList);
    }

    private SearchResult executeDocumentSearch(QueryBuilder queryBuilder, final SlingHttpServletRequest req, DocumentSearchBuilder documentSearchBuilder, boolean countOnly, boolean allowEmptySearch) {
        Map<String, String> predicate = new HashMap<String, String>();
        if (!allowEmptySearch && StringUtils.isEmpty(documentSearchBuilder.getSearchText())) {
            // No longer allow for empty query searches.
            return null;
        }
        predicate.put("fulltext", documentSearchBuilder.getSearchText());
        predicate.put("group.p.or", "true");
        predicate.put("group.1_path", documentSearchBuilder.getResourceSearchPath1());
        predicate.put("group.2_path", documentSearchBuilder.getResourceSearchPath2());
        predicate.put("type", "dam:Asset");
        if (!countOnly) {
            predicate.put("p.facets", "true");
        } else {
            predicate.put("p.limit", "1");
        }

        if (documentSearchBuilder.getDocumentTypeList() != null && documentSearchBuilder.getDocumentTypeList().size() > 0) {
            int i = 1;
            for (String doc : documentSearchBuilder.getDocumentTypeList()) {
                if (documentSearchBuilder.getDocumentTypeList().size() == 1) {
                    predicate.put("1_property", "jcr:content/metadata/ingredion:documentTypeId");
                    predicate.put("1_property.value", doc);
                } else {
                    predicate.put("1_group." + i + "_property", "jcr:content/metadata/ingredion:documentTypeId");
                    predicate.put("1_group." + i + "_property.value", doc);
                    predicate.put("1_group.p.or", "true");
                }
                i = i + 1;
            }
        } else {
            predicate.put("1_property", "jcr:content/metadata/ingredion:documentTypeId");
        }

        if (documentSearchBuilder.getDocumentCategory() != null && !documentSearchBuilder.getDocumentCategory().isEmpty()) {
            predicate.put("2_property", "jcr:content/metadata/documentCategory");
            predicate.put("2_property.value", documentSearchBuilder.getDocumentCategory());
        } else {
            predicate.put("2_property", "jcr:content/metadata/ingredion:documentCategory");
        }

        if (!StringUtils.isEmpty(documentSearchBuilder.getSearchSortBy()) && documentSearchBuilder.getSearchSortBy().equalsIgnoreCase("atoZ")) {
            predicate.put("orderby", "@jcr:content/cq:name");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (!StringUtils.isEmpty(documentSearchBuilder.getSearchSortBy()) && documentSearchBuilder.getSearchSortBy().equalsIgnoreCase("ztoA")) {
            predicate.put("orderby", "@jcr:content/cq:name");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else {
            predicate.put("orderby", "@jcr:score");
            predicate.put("orderby.sort", SORT_ASCENDING);
        }
        log.info(" Query generated for executeDocumentSearch --- {} -- ", Collections.singletonList(predicate));

        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
        if (documentSearchBuilder.getPageNumber() > 0 && documentSearchBuilder.getPageSize() > 0) {
            query.setStart((documentSearchBuilder.getPageNumber() - 1) * documentSearchBuilder.getPageSize());
            query.setHitsPerPage(documentSearchBuilder.getPageSize());
        }

        return query.getResult();
    }

    private JsonObject getSearchListingFacetsByTechnicalandSdsDocuments(SearchResult result) {
        JsonObject facetsJsonObject = new JsonObject();
        if (null == result) {
            return facetsJsonObject;
        }
        try {
            Map<String, Facet> facets = result.getFacets();
            Map<String, List<SearchFacet>> facetsListMap = new HashMap<String, List<SearchFacet>>();
            for (String key : facets.keySet()) {
                Facet facet = facets.get(key);
                if (facet.getContainsHit()) {
                    List<SearchFacet> facetList = new ArrayList<SearchFacet>();
                    for (Bucket bucket : facet.getBuckets()) {
                        Map<String, String> params = bucket.getPredicate().getParameters();
                        if (params != null && params.containsKey(IngredionImporterConstants.PROPERTY)) {
                            if (params.get(IngredionImporterConstants.PROPERTY).contains("documentTypeId")) {
                                SearchFacet searchFacet = new SearchFacet(bucket.getValue(), getEncodedString(bucket.getValue()), bucket.getCount());
                                facetList.add(searchFacet);
                            } else if (params.get(IngredionImporterConstants.PROPERTY).contains("documentCategory")) {
                                SearchFacet searchFacet = null;
                                if (bucket.getValue().equals("sds")) {
                                    searchFacet = new SearchFacet("sdsDocFilter", bucket.getValue(), bucket.getCount());
                                } else if (bucket.getValue().equals("technical")) {
                                    searchFacet = new SearchFacet("techDocFilter", bucket.getValue(), bucket.getCount());
                                }
                                if (searchFacet != null) {
                                    facetList.add(searchFacet);
                                }
                            }
                        }
                    }
                    facetsListMap.put(key, facetList);
                }
            }

            Iterator<Map.Entry<String, List<SearchFacet>>> facetIterator = facetsListMap.entrySet().iterator();
            while (facetIterator.hasNext()) {
                Map.Entry<String, List<SearchFacet>> entry = facetIterator.next();
                if (entry.getKey().contains("1_property") || entry.getKey().contains("1_group")) {
                    JsonObject applicationFacetsJsonObject = new JsonObject();
                    applicationFacetsJsonObject.addProperty("label", "Document Type");
                    applicationFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("documentType", gson.toJsonTree(applicationFacetsJsonObject));
                }
                if (entry.getKey().contains("2_property")) {
                    JsonObject applicationFacetsJsonObject = new JsonObject();
                    applicationFacetsJsonObject.addProperty("label", "docCategoryFilterGroup");
                    applicationFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("documentCategory", gson.toJsonTree(applicationFacetsJsonObject));
                }
            }
        } catch (RepositoryException e) {
            log.error("RepositoryException" + e.getMessage());
        }
        return facetsJsonObject;
    }

    private List<JsonObject> getSearchListingResultsByTechnicalAndSdsDocuments(SearchResult result) throws RepositoryException {
        List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null == result) {
            return resultJsonObject;
        }
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
            Asset asset= resource.adaptTo(Asset.class);
            JsonObject resultObject = new JsonObject();
            if (asset != null) {
                resultObject.addProperty("assetName", asset.getName());
                resultObject.addProperty("assetUrl", asset.getPath());
                // resultObject.addProperty("assetUrl",asset.getPath());
                if (asset.getMetadata("ingredion:documentTypeId") != null) {
                    resultObject.addProperty("assetType", asset.getMetadata("ingredion:documentTypeId").toString());
                }
                String assetFormat = !StringUtils.isEmpty(asset.getMimeType()) ? MediaType.parse(asset.getMimeType()).subtype().toUpperCase() : "";
                resultObject.addProperty("assetFormat", assetFormat);
                resultObject.addProperty("assetSize", FileUtils.byteCountToDisplaySize(asset.getOriginal().getSize()));
                resultObject.addProperty("assetLabel", "Download");
            }
            resultJsonObject.add(resultObject);
            if (!resources.hasNext()) {
                resource.getResourceResolver().close();
                log.debug(" -- resource resolve is closed in getSearchListingResultsByTechnicalAndSdsDocuments method-{}", resource);
            }
        }

        return resultJsonObject;
    }

    private String getEncodedQueryParam(final SlingHttpServletRequest req) {
        String searchText = req.getParameter("q");
        searchText = StringUtils.trimToEmpty(searchText);
        if (StringUtils.equals(searchText, "*")) {
            return StringUtils.EMPTY;
        }
        return StringUtils.replaceAll(searchText, " ", "+");
    }

    private String getEncodedString(String string) {
        String encodedString = string;
        try {
            encodedString = URLEncoder.encode(string, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            // Do nothing; not required.
        }
        return encodedString;
    }

    private String getDecodedString(String string) {
        String decodedString = string;
        try {
            decodedString = URLDecoder.decode(string, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            // Do nothing; not required.
        }
        return decodedString;
    }

    public JsonObject GetTabCounts(QueryBuilder queryBuilder, final SlingHttpServletRequest req,Region region) {
        return GetTabCounts(queryBuilder, req, region, false);
    }

    public JsonObject GetTabCounts(QueryBuilder queryBuilder, final SlingHttpServletRequest req, Region region, boolean allowEmptySearch) {
        JsonObject tabCounts = new JsonObject();

        SearchResult ingredientResult;
        if (null != req.getAttribute("ingredientSearchResults")) {
            ingredientResult = (SearchResult) req.getAttribute("ingredientSearchResults");
        } else {
            IngredientSearchBuilder ingredientSearchBuilder = createIngredientSearchBuilder(req, region);
            ingredientResult = executeIngredientSearch(queryBuilder, req, ingredientSearchBuilder, true, allowEmptySearch);
        }
        long ingredientCount = 0;
        if (null != ingredientResult) {
            ingredientCount = ingredientResult.getTotalMatches();
        }
        tabCounts.addProperty("product-listing", ingredientCount);


        SearchResult documentResult;
        if (null != req.getAttribute("documentSearchResults")) {
            documentResult = (SearchResult) req.getAttribute("documentSearchResults");
        } else {
            DocumentSearchBuilder documentSearchBuilder = createDocumentSearchBuilder(req, region);
            documentResult = executeDocumentSearch(queryBuilder, req, documentSearchBuilder, true, allowEmptySearch);
        }
        long documentCount = 0;
        if (null != documentResult) {
        	documentCount = documentResult.getTotalMatches();
        }
        tabCounts.addProperty("technical-documents", documentCount);


        tabCounts.addProperty("totalCount", ingredientCount
                + documentCount);

        return tabCounts;
    }
}
