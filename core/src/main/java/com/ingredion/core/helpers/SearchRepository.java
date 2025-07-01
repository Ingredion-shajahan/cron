package com.ingredion.core.helpers;

import com.day.cq.dam.api.Asset;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.facets.Bucket;
import com.day.cq.search.facets.Facet;
import com.day.cq.search.result.SearchResult;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.common.net.MediaType;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ingredion.core.bean.*;
import com.ingredion.core.helpers.builders.ContentSearchBuilder;
import com.ingredion.core.helpers.builders.DocumentSearchBuilder;
import com.ingredion.core.helpers.builders.EventSearchBuilder;
import com.ingredion.core.helpers.builders.IngredientSearchBuilder;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.region.RegionPageService;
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
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.day.cq.search.Predicate.SORT_ASCENDING;
import static com.day.cq.search.Predicate.SORT_DESCENDING;

public class SearchRepository {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    Gson gson = new Gson();

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, RegionPageService regionPageService, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req, Region region) throws RepositoryException {
        return GetIngredientListingItems(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, req,  false,region);
    }

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, RegionPageService regionPageService, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req,  boolean allowEmptySearch,Region region) throws RepositoryException {
        JsonObject ingredientListingJsonObject = new JsonObject();

        IngredientSearchBuilder ingredientSearchBuilder = createIngredientSearchBuilder(req, region);
        SearchResult result = executeIngredientSearch(queryBuilder, req, ingredientSearchBuilder, false, allowEmptySearch);
        req.setAttribute("ingredientSearchResults", result);
        List<JsonObject> resultJsonObject = getIngredientResults(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, result, req, region);
        JsonObject facetsJsonObject = getIngredientFacets(result, req);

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
        String productType = req.getParameter("productType");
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
                AppliedFacets appliedFacets = new AppliedFacets(decodedFacet, prodType, 0, "productType");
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
        predicate.put("property", "jcr:content/data/cq:model");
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

    private List<JsonObject> getIngredientResults(QueryBuilder queryBuilder, RegionPageService regionPageService1, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, SearchResult result, SlingHttpServletRequest req,  Region region) {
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
                if (valueMap.get("productName", String.class) != null) {
                    title = valueMap.get("productName", String.class);
                    resultObject.addProperty("heading", title);
                }
                if (valueMap.get("description", String.class) != null) {
                    String description = "<p>" + valueMap.get("description", String.class).replaceAll("\\<.*?\\>", "").replaceAll("&#160;", " ") + "</p>";
                    resultObject.addProperty("description", description);
                }
                if (valueMap.get("id", String.class) != null) {
                    resultObject.addProperty("productId", valueMap.get("id", String.class));
                }
                if (valueMap.get("productType", String.class) != null) {
                    resultObject.addProperty("productType", valueMap.get("productType", String.class));
                    resultObject.addProperty("productTypeLabel", "Product Type");
                }
                resultObject.addProperty("primaryCtaLabel", "Add Sample");
                resultObject.addProperty("secondaryCtaLabel", "Learn More");
                String productName = title.replace(" - ", " ").replaceAll("[^a-zA-Z0-9 ]+", "");
                resultObject.addProperty("secondaryCtaUrl", productName.replaceAll(" ", "-").toLowerCase());
                resultObject.addProperty("baseUrl", "/bin/ingredion-com/documents-download."+region.getName() + ".download.zip?documentType=all&productId="+valueMap.get("id", String.class));
                resultObject.addProperty("documentsUrl", "/bin/ingredion-com/documents."+region.getName() +  ".view.json?productId="+valueMap.get("id", String.class));
                resultObject.addProperty("productName",productName);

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

                if (StringUtils.isNotEmpty(valueMap.get("id", String.class))) {
                    String productId = valueMap.get("id", String.class);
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

    private JsonObject getIngredientFacets(SearchResult result, SlingHttpServletRequest req) {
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
                        if (params != null && params.containsKey("property")) {
                            if (params.get("property").contains("applicationIds")
                                    || params.get("property").contains("subApplicationIds")
                                    || params.get("property").contains("productType")
                                    || params.get("property").contains("productFamily")) {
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
                    facetsJsonObject.add("productType", gson.toJsonTree(prodTypeFacetsJsonObject));
                } else if (entry.getKey().contains("4_property")) {
                    JsonObject prodFamilyFacetsJsonObject = new JsonObject();
                    prodFamilyFacetsJsonObject.addProperty("label", "Product Family");
                    prodFamilyFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("productFamily", gson.toJsonTree(prodFamilyFacetsJsonObject));
                }
            }
        } catch (RepositoryException e) {
            log.error("RepositoryException" + e.getMessage());
        }
        return facetsJsonObject;
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, Region region) throws RepositoryException {
        return GetSearchListingItemsByTechAndSdsDocuments(queryBuilder, regionPageService, req, region, false);
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, Region region, boolean allowEmptySearch) throws RepositoryException {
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

        JsonObject facetsJsonObject = getSearchListingFacetsByTechnicalandSdsDocuments(result, req);
        List<JsonObject> resultJsonObject = getSearchListingResultsByTechnicalAndSdsDocuments(result, req);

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

    private JsonObject getSearchListingFacetsByTechnicalandSdsDocuments(SearchResult result, SlingHttpServletRequest req) {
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
                        if (params != null && params.containsKey("property")) {
                            if (params.get("property").contains("documentTypeId")) {
                                SearchFacet searchFacet = new SearchFacet(bucket.getValue(), getEncodedString(bucket.getValue()), bucket.getCount());
                                facetList.add(searchFacet);
                            } else if (params.get("property").contains("documentCategory")) {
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

    private List<JsonObject> getSearchListingResultsByTechnicalAndSdsDocuments(SearchResult result, SlingHttpServletRequest req) throws RepositoryException {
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

    private ContentSearchBuilder createContentSearchBuilder(final SlingHttpServletRequest req) {
        List<AppliedFacets> appliedFacetsJsonList = new ArrayList<>();
        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);

        String filter1 = req.getParameter("filter1");
        List<String> filterTags1List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter1) && filter1 != null) {
            String[] filterTags1 = filter1.split(",");
            for (String appliedTagsFilter1 : filterTags1) {
                String decodedAppliedTagsFilter1 = getDecodedString(appliedTagsFilter1);
                Tag tag = tagManager.resolve(decodedAppliedTagsFilter1);
                if (tag != null) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter1, 0, "filter1");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags1List.add(decodedAppliedTagsFilter1);
                }
            }
        }

        String filter2 = req.getParameter("filter2");
        List<String> filterTags2List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter2) && filter2 != null) {
            String[] filterTags2 = filter2.split(",");
            for (String appliedTagsFilter2 : filterTags2) {
                String decodedAppliedTagsFilter2 = getDecodedString(appliedTagsFilter2);
                Tag tag = tagManager.resolve(decodedAppliedTagsFilter2);
                if (tag != null) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter2, 0, "filter2");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags2List.add(decodedAppliedTagsFilter2);
                }
            }
        }

        String filter3 = req.getParameter("filter3");
        List<String> filterTags3List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter3) && filter3 != null) {
            String[] filterTags3 = filter3.split(",");
            for (String appliedTagsFilter3 : filterTags3) {
                String decodedAppliedTagsFilter3 = getDecodedString(appliedTagsFilter3);
                Tag tag = tagManager.resolve(decodedAppliedTagsFilter3);
                if (tag != null) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter3, 0, "filter3");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags3List.add(decodedAppliedTagsFilter3);
                }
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

        String searchPath = "/content/";

        return new ContentSearchBuilder(filterTags1List, filterTags2List, filterTags3List, searchText, searchSortBy, pageNumber, pageSize, searchPath, appliedFacetsJsonList);
    }

    private SearchResult executeContentSearch(QueryBuilder queryBuilder, final SlingHttpServletRequest req, ContentSearchBuilder contentSearchBuilder, boolean countOnly, boolean allowEmptySearch) {
        Map<String, String> predicate = new HashMap<String, String>();
        if (!allowEmptySearch && StringUtils.isEmpty(contentSearchBuilder.getSearchText())) {
            // No longer allow for empty query searches.
            return null;
        }
        predicate.put("path", contentSearchBuilder.getSearchPath());
        predicate.put("type", "cq:Page");
        predicate.put("property", "jcr:content/cq:tags");
        if (!countOnly) {
            predicate.put("p.facets", "true");
        } else {
            predicate.put("p.limit", "1");
        }

        predicate.put("fulltext", contentSearchBuilder.getSearchText());

        if (contentSearchBuilder.getFilterTags1List() != null && contentSearchBuilder.getFilterTags1List().size() > 0) {
            int i = 1;
            for (String filterTag1 : contentSearchBuilder.getFilterTags1List()) {
                if (contentSearchBuilder.getFilterTags1List().size() == 1) {
                    predicate.put("1_property", "jcr:content/@cq:tags");
                    predicate.put("1_property.value", filterTag1);
                    break;
                } else {
                    predicate.put("1_group." + i + "_property", "jcr:content/@cq:tags");
                    predicate.put("1_group." + i + "_property.value", filterTag1);
                    predicate.put("1_group.p.or", "true");
                }
                i = i + 1;
            }
        }

        if (contentSearchBuilder.getFilterTags2List() != null && contentSearchBuilder.getFilterTags2List().size() > 0) {
            int i = 1;
            for (String filterTag2 : contentSearchBuilder.getFilterTags2List()) {
                if (contentSearchBuilder.getFilterTags2List().size() == 1) {
                    predicate.put("2_property", "jcr:content/@cq:tags");
                    predicate.put("2_property.value", filterTag2);
                    break;
                } else {
                    predicate.put("2_group." + i + "_property", "jcr:content/@cq:tags");
                    predicate.put("2_group." + i + "_property.value", filterTag2);
                    predicate.put("2_group.p.or", "true");
                }
                i = i + 1;
            }
        }

        if (contentSearchBuilder.getFilterTags3List() != null && contentSearchBuilder.getFilterTags3List().size() > 0) {
            int i = 1;
            for (String filterTag3 : contentSearchBuilder.getFilterTags3List()) {
                if (contentSearchBuilder.getFilterTags3List().size() == 1) {
                    predicate.put("3_property", "jcr:content/@cq:tags");
                    predicate.put("3_property.value", filterTag3);
                    break;
                } else {
                    predicate.put("3_group." + i + "_property", "jcr:content/@cq:tags");
                    predicate.put("3_group." + i + "_property.value", filterTag3);
                    predicate.put("3_group.p.or", "true");
                }
                i = i + 1;
            }
        }

        // exclude non-content or resource pages
        predicate.put("4_group.1_property", "jcr:content/cq:template");
        predicate.put("4_group.1_property.value", IngredionConstants.TEMPLATE_ARTICLE_PAGE);
        predicate.put("4_group.1_property.operation", "unequals");
        predicate.put("4_group.2_property", "jcr:content/cq:template");
        predicate.put("4_group.2_property.value", IngredionConstants.TEMPLATE_ERROR_PAGE);
        predicate.put("4_group.2_property.operation", "unequals");
        predicate.put("4_group.3_property", "jcr:content/cq:template");
        predicate.put("4_group.3_property.value", IngredionConstants.TEMPLATE_EVENT_DETAIL);
        predicate.put("4_group.3_property.operation", "unequals");
        predicate.put("4_group.4_property", "jcr:content/cq:template");
        predicate.put("4_group.4_property.value", IngredionConstants.TEMPLATE_INGREDIENT_DETAIL);
        predicate.put("4_group.4_property.operation", "unequals");

        if (!StringUtils.isEmpty(contentSearchBuilder.getSearchSortBy()) && contentSearchBuilder.getSearchSortBy().equalsIgnoreCase("atoZ")) {
            predicate.put("orderby", "@jcr:content/teaserName");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (!StringUtils.isEmpty(contentSearchBuilder.getSearchSortBy()) && contentSearchBuilder.getSearchSortBy().equalsIgnoreCase("ztoA")) {
            predicate.put("orderby", "@jcr:content/teaserName");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else {
            predicate.put("orderby", "@jcr:score");
            predicate.put("orderby.sort", SORT_ASCENDING);
        }

        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
        if (contentSearchBuilder.getPageNumber() > 0 && contentSearchBuilder.getPageSize() > 0) {
            query.setStart((contentSearchBuilder.getPageNumber() - 1) * contentSearchBuilder.getPageSize());
            query.setHitsPerPage(contentSearchBuilder.getPageSize());
        }

        return query.getResult();
    }

    private EventSearchBuilder createEventSearchBuilder(final SlingHttpServletRequest req,  Resource resource, ValueMap componentValueMap) {
        String year = "";
        if (req.getParameter("years") != null) {
            year = req.getParameter("years");
        }
        String filter1 = req.getParameter("eventType");
        // TODO figure out what this parameter should be called
        String filter2 = req.getParameter("loremIpsum");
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

        String eventSearchPath = "";
        String tagsDropdown1 = "";
        String tagsDropdown2 = "";
        if (resource.getResourceType().equals(IngredionConstants.RESOURCE_TYPE_SEARCH_RESULTS)) {
            if (componentValueMap.get("eventParentPath", String.class) != null) {
                eventSearchPath = componentValueMap.get("eventParentPath", String.class);
            }
            if (componentValueMap.get("filterTags1Tab4", String.class) != null) {
                tagsDropdown1 = componentValueMap.get("filterTags1Tab4", String.class);
            }
            if (componentValueMap.get("filterTags2Tab4", String.class) != null) {
                tagsDropdown2 = componentValueMap.get("filterTags2Tab4", String.class);
            }
        } else {
            if (componentValueMap.get("eventListingSearchPath", String.class) != null) {
                eventSearchPath = componentValueMap.get("eventListingSearchPath", String.class);
            }
            if (componentValueMap.get("dropdownTags1", String.class) != null) {
                tagsDropdown1 = componentValueMap.get("dropdownTags1", String.class);
            }
            if (componentValueMap.get("dropdownTags2", String.class) != null) {
                tagsDropdown2 = componentValueMap.get("dropdownTags2", String.class);
            }
        }

        List<Page> allEventPages = getAllEventPages(eventSearchPath, req);
        List<EventFacet> eventYearList = buildEventYears(allEventPages, req);

        JsonObject facetsJsonObject = new JsonObject();
        JsonObject yearJsonObject = new JsonObject();
        yearJsonObject.addProperty("label", "Year");
        yearJsonObject.add("options", gson.toJsonTree(eventYearList));
        facetsJsonObject.add("years", gson.toJsonTree(yearJsonObject));
        facetsJsonObject = dropdownEventTagsList(allEventPages, req, tagsDropdown1, tagsDropdown2, facetsJsonObject);

        return new EventSearchBuilder(year, filter1, filter2, searchText, searchSortBy, pageNumber, pageSize, eventSearchPath, facetsJsonObject);
    }

    private SearchResult executeEventListingSearch(QueryBuilder queryBuilder, final SlingHttpServletRequest req, SearchHelper searchHelper, EventSearchBuilder eventSearchBuilder, boolean countOnly, boolean allowEmptySearch) {
        Map<String, String> predicate = new HashMap<>();
        if (!allowEmptySearch && StringUtils.isEmpty(eventSearchBuilder.getSearchText())) {
            // No longer allow for empty query searches.
            return null;
        }
        predicate.put("path", eventSearchBuilder.getEventSearchPath());
        predicate.put("type", "cq:Page");
        predicate.put("property", "jcr:content/cq:template");
        predicate.put("property.value", "/conf/ingredion-com/settings/wcm/templates/event-detail-page-template");
        predicate.put("fulltext", eventSearchBuilder.getSearchText());
        if (countOnly) {
            predicate.put("p.limit", "1");
        }

        if (!eventSearchBuilder.getYear().isEmpty()) {
            if (!eventSearchBuilder.getYear().contains("upcoming") && !eventSearchBuilder.getYear().contains("past")) {
                predicate.put("daterange.property", "@jcr:content/eventStartDate");
                predicate.put("daterange.lowerBound", searchHelper.getFrom(Integer.parseInt(eventSearchBuilder.getYear())).toString());
                predicate.put("daterange.upperBound", searchHelper.getTo(Integer.parseInt(eventSearchBuilder.getYear())).toString());
            } else if (eventSearchBuilder.getYear().contains("upcoming")) {
                predicate.put("daterange.property", "@jcr:content/eventStartDate");
                predicate.put("daterange.lowerBound", searchHelper.getCurrent().toString());
                predicate.put("daterange.upperBound", searchHelper
                        .getTo(Integer.parseInt(eventSearchBuilder.getYear().replace("upcoming", ""))).toString());
            } else if (eventSearchBuilder.getYear().contains("past")) {
                predicate.put("daterange.property", "@jcr:content/eventStartDate");
                predicate.put("daterange.lowerBound", searchHelper
                        .getFrom(Integer.parseInt(eventSearchBuilder.getYear().replace("past", ""))).toString());
                predicate.put("daterange.upperBound", searchHelper.getCurrent().toString());
            }
        }

        if (!StringUtils.isEmpty(eventSearchBuilder.getFilter1())) {
            predicate.put("1_property", "jcr:content/@eventType");
            predicate.put("1_property.value", eventSearchBuilder.getFilter1());
        }

        if (!StringUtils.isEmpty(eventSearchBuilder.getFilter2())) {
            predicate.put("2_property", "jcr:content/@cq:tags");
            predicate.put("2_property.value", eventSearchBuilder.getFilter2());
        }

        if(eventSearchBuilder.getSearchSortBy() == null){
            predicate.put("orderby", "@jcr:content/eventStartDate");
            predicate.put("orderby.sort", SORT_DESCENDING);
        }
        else if (eventSearchBuilder.getSearchSortBy() != null && eventSearchBuilder.getSearchSortBy().equalsIgnoreCase("oldToNew")) {
            predicate.put("orderby", "@jcr:content/eventStartDate");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (eventSearchBuilder.getSearchSortBy() != null && eventSearchBuilder.getSearchSortBy().equalsIgnoreCase("newToOld")) {
            predicate.put("orderby", "@jcr:content/eventStartDate");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else if (eventSearchBuilder.getSearchSortBy() != null && eventSearchBuilder.getSearchSortBy().equalsIgnoreCase("aToZ")) {
            predicate.put("orderby", "@jcr:content/jcr:title");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (eventSearchBuilder.getSearchSortBy() != null && eventSearchBuilder.getSearchSortBy().equalsIgnoreCase("zToA")) {
            predicate.put("orderby", "@jcr:content/jcr:title");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else {
            predicate.put("orderby", "@jcr:score");
            predicate.put("orderby.sort", SORT_ASCENDING);
        }

        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
        if (eventSearchBuilder.getPageNumber() > 0 && eventSearchBuilder.getPageSize() > 0) {
            query.setStart((eventSearchBuilder.getPageNumber() - 1) * eventSearchBuilder.getPageSize());
            query.setHitsPerPage(eventSearchBuilder.getPageSize());
        }
        return query.getResult();
    }

    private List<Page> getAllEventPages(String path, SlingHttpServletRequest req) {
        List<Page> allEventPagesList = new ArrayList<>();
        PageManager pageManager = req.getResourceResolver().adaptTo(PageManager.class);
        Page eventContainerRootPage = pageManager.getPage(path);
        Iterator<Page> eventContainerRootPageIterator = eventContainerRootPage.listChildren();
        while (eventContainerRootPageIterator.hasNext()) {
            Page childPage = eventContainerRootPageIterator.next();
            if (childPage.getTemplate().getPath().equals("/conf/ingredion-com/settings/wcm/templates/event-detail-page-template")) {
                allEventPagesList.add(childPage);
            }
        }
        return allEventPagesList;
    }

    private List<EventFacet> buildEventYears(List<Page> allEventPageList, SlingHttpServletRequest req) {
        List<EventFacet> facetYearList;
        List<String> yearList = new ArrayList<>();
        Boolean isUpcoming = false;
        Boolean isPast = false;
        ZoneId zoneId = ZoneId.of(req.getCookie("userTimeZone").getValue());
        ZonedDateTime currentDate = ZonedDateTime.now(zoneId);
        String currentYear = String.valueOf(currentDate.getYear());


        for (Page eventPage : allEventPageList) {
            ValueMap valueMap = eventPage.getProperties();
            if (valueMap.get("eventStartDate", Date.class) != null
                    && valueMap.get("eventEndDate", Date.class) != null) {

                ZonedDateTime startDate = valueMap.get("eventStartDate", Calendar.class).toInstant().atZone(zoneId);
                ZonedDateTime endDate = valueMap.get("eventEndDate", Calendar.class).toInstant().atZone(zoneId);

                if (startDate.compareTo(currentDate) > 0 && currentYear.equals(String.valueOf(startDate.getYear()))) {
                    isUpcoming = true;
                } else if (currentYear.equals(String.valueOf(startDate.getYear()))) {
                    isPast = true;
                }

                yearList.add(String.valueOf(startDate.getYear()));
                yearList.add(String.valueOf(endDate.getYear()));
            }
        }
        java.util.function.Predicate<String> empty = String::isEmpty;
        java.util.function.Predicate<String> emptyNeg = empty.negate();
        yearList = yearList.stream().filter(emptyNeg).distinct().collect(Collectors.toList());
        yearList.sort(Collections.reverseOrder());

        if (yearList.contains(currentYear)) {
            int currentYearIndex = yearList.indexOf(currentYear);
            yearList.add(currentYearIndex, currentYear + " - Upcoming");
            yearList.add(currentYearIndex + 1, currentYear + " - Past");
            yearList.remove(currentYear);

            if (!isUpcoming) {
                yearList.remove(currentYear + " - Upcoming");
            }

            if (!isPast) {
                yearList.remove(currentYear + " - Past");
            }
        }

        facetYearList = yearList.stream().map(year -> {
            if (year.contains("Upcoming")) {
                return new EventFacet(year, currentYear + "upcoming");
            } else if (year.contains("Past")) {
                return new EventFacet(year, currentYear + "past");
            } else {
                return new EventFacet(year, year);
            }
        }).collect(Collectors.toList());


        return facetYearList;
    }

    private JsonObject dropdownEventTagsList(List<Page> allEventPagesList, SlingHttpServletRequest req, String dropdownPath1, String dropdownPath2, JsonObject facetsJsonObject) {

        List<Tag> tagsList1 = new ArrayList<>();
        List<Tag> tagsList2 = new ArrayList<>();
        Tag dropdownPathTag1 = null;
        Tag dropdownPathTag2 = null;
        for (Page eventPage : allEventPagesList) {
            ValueMap properties = eventPage.getProperties();
            TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
            if (properties.get("cq:tags") != null) {
                String[] tagsNameSpace = properties.get("cq:tags", new String[0]);
                for (String tagValue : tagsNameSpace) {
                    Tag tag = tagManager.resolve(tagValue);
                    dropdownPathTag1 = tagManager.resolve(dropdownPath1);
                    dropdownPathTag2 = tagManager.resolve(dropdownPath2);
                    if (tag != null && dropdownPathTag1 != null
                            && tag.getPath().contains(dropdownPathTag1.getPath())) {
                        tagsList1.add(tag);
                    }
                    if (tag != null && dropdownPathTag2 != null
                            && tag.getPath().contains(dropdownPathTag2.getPath())) {
                        tagsList2.add(tag);
                    }
                }
            }
            if (properties.get("eventType") != null) {
                String eventType = properties.get("eventType", String.class);
                Tag tag = tagManager.resolve(eventType);
                dropdownPathTag1 = tagManager.resolve(dropdownPath1);
                if (tag != null && dropdownPathTag1 != null
                        && tag.getPath().contains(dropdownPathTag1.getPath())) {
                    tagsList1.add(tag);
                }
            }
        }
        tagsList1 = tagsList1.stream().distinct().collect(Collectors.toList());
        tagsList2 = tagsList2.stream().distinct().collect(Collectors.toList());
        List<EventFacet> facetTagsList1 = tagsList1.stream().map(tag -> {
            EventFacet eventFacet = new EventFacet(tag.getTitle(), tag.getTagID());
            return eventFacet;
        }).collect(Collectors.toList());
        List<EventFacet> facetTagsList2 = tagsList2.stream().map(tag -> {
            EventFacet eventFacet = new EventFacet(tag.getTitle(), tag.getTagID());
            return eventFacet;
        }).collect(Collectors.toList());

        if (dropdownPathTag1 != null) {
            JsonObject categoriesJsonObject = new JsonObject();
            categoriesJsonObject.addProperty("label", dropdownPathTag1.getTitle());
            categoriesJsonObject.add("options", gson.toJsonTree(facetTagsList1));
            facetsJsonObject.add("eventType", gson.toJsonTree(categoriesJsonObject));
        }

        if (dropdownPathTag2 != null) {
            JsonObject tagsJsonObject = new JsonObject();
            tagsJsonObject.addProperty("label", dropdownPathTag2.getTitle());
            tagsJsonObject.add("options", gson.toJsonTree(facetTagsList2));
            facetsJsonObject.add("loremIpsum", gson.toJsonTree(tagsJsonObject));
        }

        return facetsJsonObject;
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

    public JsonObject GetTabCounts(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req,Region region) {
        return GetTabCounts(queryBuilder, regionPageService, req, region, false);
    }

    public JsonObject GetTabCounts(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, Region region, boolean allowEmptySearch) {
        JsonObject tabCounts = new JsonObject();

        SearchHelper searchHelper = new SearchHelper();
        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();


        SearchResult contentResult;
        if (null != req.getAttribute("contentSearchResults")) {
            contentResult = (SearchResult) req.getAttribute("contentSearchResults");
        } else {
            ContentSearchBuilder contentSearchBuilder = createContentSearchBuilder(req);
            contentResult = executeContentSearch(queryBuilder, req, contentSearchBuilder, true, allowEmptySearch);
        }
        long contentCount = 0;
        if (null != contentResult) {
            contentCount = contentResult.getTotalMatches();
        }
        tabCounts.addProperty("content-listing", contentCount);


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


        SearchResult eventsResult;
        if (null != req.getAttribute("eventSearchResults")) {
            eventsResult = (SearchResult) req.getAttribute("eventSearchResults");
        } else {
            EventSearchBuilder eventSearchBuilder = createEventSearchBuilder(req,  resource, componentValueMap);
            eventsResult = executeEventListingSearch(queryBuilder, req, searchHelper, eventSearchBuilder, true, allowEmptySearch);
        }
        long eventsCount = 0;
        if (null != eventsResult) {
            eventsCount = eventsResult.getTotalMatches();
        }
        tabCounts.addProperty("events-listing", eventsCount);


        tabCounts.addProperty("totalCount", contentCount
                + ingredientCount
                + documentCount
                + eventsCount);

        return tabCounts;
    }
}
