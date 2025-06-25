package com.ingredion.core.helpers;

import com.adobe.cq.wcm.core.components.models.contentfragment.ContentFragment;
import com.day.cq.dam.api.Asset;
import com.day.cq.i18n.I18n;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.facets.Bucket;
import com.day.cq.search.facets.Facet;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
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
import com.ingredion.core.util.GlobalUtil;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.day.cq.search.Predicate.SORT_ASCENDING;
import static com.day.cq.search.Predicate.SORT_DESCENDING;

public class SearchRepository {

    private final Logger log = LoggerFactory.getLogger(this.getClass());
    Gson gson = new Gson();

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, RegionPageService regionPageService, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req, I18n i18n) throws RepositoryException {
        return GetIngredientListingItems(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, req, i18n, false);
    }

    public JsonObject GetIngredientListingItems(QueryBuilder queryBuilder, RegionPageService regionPageService, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, final SlingHttpServletRequest req, I18n i18n, boolean allowEmptySearch) throws RepositoryException {
        JsonObject ingredientListingJsonObject = new JsonObject();
        Region region = new Region("na","na","na");

        IngredientSearchBuilder ingredientSearchBuilder = createIngredientSearchBuilder(req, region);
        SearchResult result = executeIngredientSearch(queryBuilder, req, ingredientSearchBuilder, false, allowEmptySearch);
        req.setAttribute("ingredientSearchResults", result);

        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();
        String noResultMessage = "";
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }

        List<JsonObject> resultJsonObject = getIngredientResults(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, result, req, i18n, region);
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
       // ingredientListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.listingPageDictionary(i18n, noResultMessage)));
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
       // String ingredientSearchPath = IngredionConstants.INGREDIENT_PATH + IngredionConstants.SLASH + region.getName();
        String ingredientSearchPath = "/content/dam/content-fragments/products/na";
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
        //predicate.put("path", ingredientSearchBuilder.getIngredientSearchPath());
        predicate.put("path", "/content/dam/content-fragments/products/na");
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

    private List<JsonObject> getIngredientResults(QueryBuilder queryBuilder, RegionPageService regionPageService, ProductManager productPageManager, IngredionAssetManager assetManager, SdsLocaleService sdsLocaleService, SearchResult result, SlingHttpServletRequest req, I18n i18n, Region region) {
            List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null == result) {
            return resultJsonObject;
        }
        List<ProductContentFragment> productPageList = productPageManager.getProductPages(region);
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
           // ContentFragment cf = resource.adaptTo(ContentFragment.class);
        /*for (Hit hit : result.getHits()) {
            Page page = hit.getResource().adaptTo(Page.class);*/
            if (resource != null) {
                Resource masterDataResource = resource.getChild("jcr:content/data/master");
                if (masterDataResource == null) {
                    return resultJsonObject;
                }
                    ValueMap valueMap = masterDataResource.getValueMap();
                    JsonObject resultObject = new JsonObject();
                String title = "";
                if (valueMap.get("id", String.class) != null) {
                    resultObject.addProperty("heading", valueMap.get("id", String.class));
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
                resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), resource.getPath()));
                resultObject.addProperty("baseUrl", resource.getPath() + ".download.zip");
                resultObject.addProperty("documentsUrl", masterDataResource.getPath() + ".json");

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

    public JsonObject GetArticleListingItems(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage) {
        JsonObject articleListingJsonObject = new JsonObject();
        try {
            SearchHelper searchHelper = new SearchHelper();
            int year = 0;
            if (req.getParameter("years") != null) {
                year = Integer.parseInt(req.getParameter("years"));
            }
            String filter1 = req.getParameter("tags");
            String filter2 = req.getParameter("categories");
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
            final Resource resource = req.getResource();
            ValueMap componentValueMap = resource.getValueMap();
            String articleSearchPath = "";
            String tagsDropdown1 = "";
            String tagsDropdown2 = "";
            String noResultMessage = "";
            String defaultImage = "";
            if (componentValueMap.get("articleListingSearchPath", String.class) != null) {
                articleSearchPath = componentValueMap.get("articleListingSearchPath", String.class);
            }
            if (componentValueMap.get("dropdownTags1", String.class) != null) {
                tagsDropdown1 = componentValueMap.get("dropdownTags1", String.class);
            }
            if (componentValueMap.get("dropdownTags2", String.class) != null) {
                tagsDropdown2 = componentValueMap.get("dropdownTags2", String.class);
            }
            if (componentValueMap.get("noResultSuggestion", String.class) != null) {
                noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
            }
            if (componentValueMap.get("defaultImage", String.class) != null) {
                defaultImage = componentValueMap.get("defaultImage", String.class);
            }

            Session session = req.getResourceResolver().adaptTo(Session.class);
            Map<String, String> predicate = new HashMap<String, String>();
            predicate.put("path", articleSearchPath);
            predicate.put("type", "cq:Page");
            predicate.put("property", "jcr:content/cq:template");
            predicate.put("property.1_value", IngredionConstants.TEMPLATE_ARTICLE_PAGE);
            predicate.put("property.2_value", IngredionConstants.TEMPLATE_RESOURCE_PAGE);
            predicate.put("property.3_value", IngredionConstants.TEMPLATE_CATEGORY_DETAIL);

            if (!StringUtils.isEmpty(searchText)) {
                predicate.put("fulltext", searchText);
            }

            if (year != 0) {
                //predicate.put("daterange.property", "jcr:content/blogheader/publicationDate");
                predicate.put("daterange.property", "jcr:content/publicationDate");
                predicate.put("daterange.lowerBound", searchHelper.getFrom(year).toString());
                predicate.put("daterange.upperBound", searchHelper.getTo(year).toString());

            }




            if (!StringUtils.isEmpty(filter1)) {
                predicate.put("1_property", "jcr:content/@cq:tags");
                predicate.put("1_property.value", filter1);
            }

            if (!StringUtils.isEmpty(filter2)) {
                predicate.put("2_property", "jcr:content/@cq:tags");
                predicate.put("2_property.value", filter2);
            }

            // added below code to sort the news pages in article listing component -CHG0066690

            if(searchSortBy == null){
                predicate.put("orderby", "@jcr:content/blogheader/publicationDate");
                predicate.put("orderby.sort", SORT_DESCENDING);
            } else if (searchSortBy != null && searchSortBy.equalsIgnoreCase("oldToNew")) {
                predicate.put("orderby", "@jcr:content/blogheader/publicationDate");
                predicate.put("orderby.sort", SORT_ASCENDING);
            } else if (searchSortBy != null && searchSortBy.equalsIgnoreCase("newToOld")) {
                predicate.put("orderby", "@jcr:content/blogheader/publicationDate");
                predicate.put("orderby.sort", SORT_DESCENDING);
            } else {
                predicate.put("orderby", "@jcr:score");
                predicate.put("orderby.sort", SORT_ASCENDING);
            }

            if(searchSortBy == null){
                predicate.put("orderby", "@jcr:content/publicationDate");
                predicate.put("orderby.sort", SORT_DESCENDING);
            }
             else if (searchSortBy != null && searchSortBy.equalsIgnoreCase("oldToNew")) {
             predicate.put("orderby", "@jcr:content/publicationDate");
             predicate.put("orderby.sort", SORT_ASCENDING);
             }
            else if (searchSortBy != null && searchSortBy.equalsIgnoreCase("newToOld")) {
                predicate.put("orderby", "@jcr:content/publicationDate");
                predicate.put("orderby.sort", SORT_DESCENDING);
            } else {
                predicate.put("orderby", "@jcr:score");
                predicate.put("orderby.sort", SORT_ASCENDING);
            }

            List<Page> allArticlePages = getAllArticlePages(articleSearchPath, req);
            List<ArticleFacets> buildYearList = buildYears(allArticlePages, req);

            JsonObject facetsJsonObject = new JsonObject();
            //All facet list
            JsonObject yearJsonObject = new JsonObject();
            yearJsonObject.addProperty("label", i18n.get("Year"));
            yearJsonObject.add("options", gson.toJsonTree(buildYearList));
            facetsJsonObject.add("years", gson.toJsonTree(yearJsonObject));

            facetsJsonObject = dropdownTagsList(allArticlePages, req, tagsDropdown1, tagsDropdown2, facetsJsonObject);
            Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
            if (pageNumber > 0 && pageSize > 0) {
                query.setStart((pageNumber - 1) * pageSize);
                query.setHitsPerPage(pageSize);
            }
            SearchResult result = query.getResult();
            List<JsonObject> resultJsonObject = getArticleResults(result, req, defaultImage);

            // paging data
            long totalMatches = result.getTotalMatches();
            int numberOfPages = (int) Math.ceil((double) totalMatches / (double) pageSize);
            String count = searchHelper.GetCount(pageSize, pageNumber, numberOfPages, totalMatches);

            articleListingJsonObject.addProperty("activePage", pageNumber);
            articleListingJsonObject.addProperty("count", count);
            articleListingJsonObject.addProperty("perPage", pageSize);
            articleListingJsonObject.addProperty("sortBy", searchSortBy);
            articleListingJsonObject.addProperty("totalItemsCount", totalMatches);
            articleListingJsonObject.addProperty("paginationCount", numberOfPages);
            articleListingJsonObject.add("facets", gson.toJsonTree(facetsJsonObject));
            articleListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));
            articleListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.listingPageDictionary(i18n, noResultMessage)));
        } catch (RepositoryException e) {
            log.info("RepositoryException" + e.getMessage());
        }
        return articleListingJsonObject;
    }

    private List<Page> getAllArticlePages(String path, SlingHttpServletRequest req) {
        List<Page> allArticlePagesList = new ArrayList<>();
        PageManager pageManager = req.getResourceResolver().adaptTo(PageManager.class);
        Page articleContainerRootPage = pageManager.getPage(path);
        Iterator<Page> articleContainerRootPageIterator = articleContainerRootPage.listChildren();
        while (articleContainerRootPageIterator.hasNext()) {
            Page childPage = articleContainerRootPageIterator.next();
            if (childPage.getTemplate().getPath().equals(IngredionConstants.TEMPLATE_ARTICLE_PAGE) || childPage.getTemplate().getPath().equals(IngredionConstants.TEMPLATE_RESOURCE_PAGE ) || childPage.getTemplate().getPath().equals(IngredionConstants.TEMPLATE_CATEGORY_DETAIL ) ) {
                allArticlePagesList.add(childPage);

            }
        }
        return allArticlePagesList;
    }

    private List<ArticleFacets> buildYears(List<Page> allArticlePagesList, SlingHttpServletRequest req) {
        List<ArticleFacets> facetYearList = new ArrayList<>();
        List<String> yearList = new ArrayList<>();
        try {
            for (Page articlePage : allArticlePagesList) {
                String year = "";
                if (req.getResourceResolver() != null && !StringUtils.isEmpty(articlePage.getPath())) {
                    Resource childResource = req.getResourceResolver().getResource(articlePage.getPath());
                    Node childNode = null;
                    if (childResource != null) {
                        childNode = childResource.adaptTo(Node.class);
                    }
                    Node jcrContent = null;
                    if (childNode != null) {
                        jcrContent = childNode.getNode("jcr:content");
                        NodeIterator childrenNodes = jcrContent.getNodes();

                        if(jcrContent.hasProperty("publicationDate")) {
                            year = String.valueOf(jcrContent.getProperty("publicationDate").getDate().get(Calendar.YEAR));

                        }
                        while (childrenNodes.hasNext()) {
                            Node next = childrenNodes.nextNode();
                            if (!next.hasProperty("sling:resourceType")) {
                                continue;
                            }
                            String resourceType = next.getProperty("sling:resourceType").getString();
                            if (resourceType.equals("ingredion-com/components/content/blogHeader")) {
                                if (next.hasProperty("publicationDate")) {
                                    year = String.valueOf(next.getProperty("publicationDate").getDate().get(Calendar.YEAR));

                                }
                            }
                        }
                    }
                    yearList.add(year);
                }

            }
            java.util.function.Predicate<String> empty = String::isEmpty;
            java.util.function.Predicate<String> emptyRev = empty.negate();
            yearList = yearList.stream().filter(emptyRev).distinct().collect(Collectors.toList());
            Collections.sort(yearList, Collections.reverseOrder());

            facetYearList = yearList.stream().map(year -> {
                ArticleFacets articleFacets = new ArticleFacets(year, year);
                return articleFacets;
            }).collect(Collectors.toList());

        } catch (PathNotFoundException e) {
            log.info("PathNotFoundException" + e.getMessage());
        } catch (RepositoryException e) {
            log.info("RepositoryException" + e.getMessage());
        }
        return facetYearList;
    }

    private JsonObject dropdownTagsList(List<Page> allArticlePagesList, SlingHttpServletRequest req, String dropdownPath1, String dropdownPath2, JsonObject facetsJsonObject) {

        List<Tag> tagsList1 = new ArrayList<>();
        List<Tag> tagsList2 = new ArrayList<>();
        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
        Tag dropdownPathTag1 = tagManager.resolve(dropdownPath1);
        Tag dropdownPathTag2 = tagManager.resolve(dropdownPath2);
        for (Page articlePage : allArticlePagesList) {
            ValueMap properties = articlePage.getProperties();
            if (properties.get("cq:tags") != null) {
                String[] tagsNameSpace = properties.get("cq:tags", new String[0]);
                for (String tagValue : tagsNameSpace) {
                    Tag tag = tagManager.resolve(tagValue);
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
        }
        tagsList1 = tagsList1.stream().distinct().collect(Collectors.toList());
        tagsList2 = tagsList2.stream().distinct().collect(Collectors.toList());
        List<ArticleFacets> facetTagsList1 = tagsList1.stream().map(tag -> {
            ArticleFacets articleFacets = new ArticleFacets(tag.getTitle(), tag.getTagID());
            return articleFacets;
        }).collect(Collectors.toList());
        List<ArticleFacets> facetTagsList2 = tagsList2.stream().map(tag -> {
            ArticleFacets articleFacets = new ArticleFacets(tag.getTitle(), tag.getTagID());
            return articleFacets;
        }).collect(Collectors.toList());

        JsonObject categoriesJsonObject = new JsonObject();
        categoriesJsonObject.addProperty("label", dropdownPathTag1.getTitle());
        categoriesJsonObject.add("options", gson.toJsonTree(facetTagsList1));
        facetsJsonObject.add("categories", gson.toJsonTree(categoriesJsonObject));

        JsonObject tagsJsonObject = new JsonObject();
        tagsJsonObject.addProperty("label", dropdownPathTag2.getTitle());
        tagsJsonObject.add("options", gson.toJsonTree(facetTagsList2));
        facetsJsonObject.add("tags", gson.toJsonTree(tagsJsonObject));

        return facetsJsonObject;
    }

    private List<JsonObject> getArticleResults(SearchResult result, SlingHttpServletRequest req, String defaultImage) throws RepositoryException {
        List<JsonObject> resultJsonObject = new ArrayList<>();
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
            Page page = resource.adaptTo(Page.class);
        /*for (Hit hit : result.getHits()) {
            Page page = hit.getResource().adaptTo(Page.class);*/
            ValueMap valueMap = page.getProperties();
            JsonObject resultObject = new JsonObject();
            String title = "";
            if (valueMap.get("teaserVideo", String.class) != null) {
                resultObject.addProperty("videoUrl", valueMap.get("teaserVideo", String.class));
            }
            if (valueMap.get("teaserVideoThumbnail", String.class) != null) {
                resultObject.addProperty("videoThumbnail", valueMap.get("teaserVideoThumbnail", String.class));
            }
            if (valueMap.get("teaserType", String.class) != null) {
                if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video")) {
                    resultObject.addProperty("isVideo", "true");
                    resultObject.addProperty("ctaLabelVideo", "watch video");
                } else {
                    resultObject.addProperty("isVideo", "false");
                }

                resultObject.addProperty("ctaLabel", "learn more");
                resultObject.addProperty("ctalink", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
            }
            if (valueMap.get("teaserName", String.class) != null) {
                title = valueMap.get("teaserName", String.class);
                if (title.length() > 100) {
                    title = title.substring(0, 100) + "...";
                }
                resultObject.addProperty("heading", title);
            }
            if (valueMap.get("teaserDescription", String.class) != null && title.length() <= 100) {
                resultObject.addProperty("description", valueMap.get("teaserDescription", String.class));
            }
            if (valueMap.get("publicationDate", Date.class) != null){
                String formattedDate = "";
                SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy");
                Date publicationDate = valueMap.get("publicationDate", Date.class);
                formattedDate = sdf.format(publicationDate);
                resultObject.addProperty("date", formattedDate);

            }
            if (valueMap.get("teaserImage", String.class) != null) {
                String teaserImage = valueMap.get("teaserImage", String.class);
                resultObject.addProperty("image", teaserImage);
                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), teaserImage));
            }

            if (page != null) {
                if (req.getResourceResolver() != null && !StringUtils.isEmpty(page.getPath())) {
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
                            if (!next.hasProperty("sling:resourceType")) {
                                continue;
                            }
                            String resourceType = next.getProperty("sling:resourceType").getString();
                            if (resourceType.equalsIgnoreCase("ingredion-com/components/content/blogHeader")) {
                                if (next.hasProperty("categoryLabel")) {
                                    resultObject.addProperty("label", next.getProperty("categoryLabel").getString());
                                }
                                if (valueMap.get("teaserName", String.class) == null && next.hasProperty("title")) {
                                    title = next.getProperty("title").getString();
                                    if (title.length() > 100) {
                                        title = title.substring(0, 100) + "...";
                                    }
                                    resultObject.addProperty("heading", title);
                                }
                                if (valueMap.get("teaserDescription", String.class) == null && next.hasProperty("teaserText") && title.length() <= 100)
                                    resultObject.addProperty("description", next.getProperty("teaserText").getString());
                            }
                            if (valueMap.get("teaserImage", String.class) == null && next.hasProperty("desktopImage")) {
                                String teaserImage = next.getProperty("desktopImage").getString();
                                resultObject.addProperty("image", teaserImage);
                                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), teaserImage));
                            } else if (valueMap.get("teaserImage", String.class) == null && !next.hasProperty("desktopImage")) {
                                if (!StringUtils.isEmpty(defaultImage)) {
                                    resultObject.addProperty("image", defaultImage);
                                    resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), defaultImage));
                                }
                            }
                            if (next.hasProperty("publicationDate")) {
                                String formattedDate = "";
                                SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy");
                                Date publicationDate = next.getProperty("publicationDate").getDate().getTime();
                                formattedDate = sdf.format(publicationDate);
                                resultObject.addProperty("date", formattedDate);
                            }

                        }
                    }
                }
            }
            resultJsonObject.add(resultObject);
            if (!resources.hasNext()) {
                resource.getResourceResolver().close();
                log.debug(" -- resource resolve is closed in getArticleResults method - {}", resource);;
            }
        }
        return resultJsonObject;
    }

    public JsonObject GetResourceListingItems(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage) throws RepositoryException {
        JsonObject resourceListingJsonObject = new JsonObject();
        List<AppliedFacets> appliedFacetsJsonList = new ArrayList<>();
        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);

        String filter1 = req.getParameter("filter1");
        List<String> filterTags1List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter1) && filter1 != null) {
            String[] filterTags1 = filter1.split(",");
            for (String appliedTagsFilter1 : filterTags1) {
                String decodedAppliedTagFilter1 = getDecodedString(appliedTagsFilter1);
                Tag tag = tagManager.resolve(decodedAppliedTagFilter1);
                if (null != tag) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter1, 0, "filter1");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags1List.add(decodedAppliedTagFilter1);
                }
            }
        }

        String filter2 = req.getParameter("filter2");
        List<String> filterTags2List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter2) && filter2 != null) {
            String[] filterTags2 = filter2.split(",");
            for (String appliedTagsFilter2 : filterTags2) {
                String decodedAppliedTagFilter2 = getDecodedString(appliedTagsFilter2);
                Tag tag = tagManager.resolve(decodedAppliedTagFilter2);
                if (null != tag) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter2, 0, "filter2");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags2List.add(decodedAppliedTagFilter2);
                }
            }
        }

        String filter3 = req.getParameter("filter3");
        List<String> filterTags3List = new ArrayList<String>();
        if (!StringUtils.isEmpty(filter3) && filter3 != null) {
            String[] filterTags3 = filter3.split(",");
            for (String appliedTagsFilter3 : filterTags3) {
                String decodedAppliedTagFilter3 = getDecodedString(appliedTagsFilter3);
                Tag tag = tagManager.resolve(decodedAppliedTagFilter3);
                if (null != tag) {
                    AppliedFacets appliedFacets = new AppliedFacets(tag.getTitle(), appliedTagsFilter3, 0, "filter3");
                    appliedFacetsJsonList.add(appliedFacets);
                    filterTags3List.add(decodedAppliedTagFilter3);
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
        Session session = req.getResourceResolver().adaptTo(Session.class);
        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();
        String resourceSearchPath = "";
        String noResultMessage = "";
        String filter4 = "";

        if (componentValueMap.get("resourceListingSearchPath", String.class) != null) {
            resourceSearchPath = componentValueMap.get("resourceListingSearchPath", String.class);
        }
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }

        List<String> filterTags4List = new ArrayList<String>();

        if (componentValueMap.get("preFilterTag", String.class) != null) {
            filter4 = componentValueMap.get("preFilterTag", String.class);
            String decodedAppliedTagFilter4 = getDecodedString(filter4);
            Tag tag = tagManager.resolve(decodedAppliedTagFilter4);
            if (null != tag) {
                AppliedFacets appliedFacets4 = new AppliedFacets(tag.getTitle(), filter4, 0, "filter4");
                appliedFacetsJsonList.add(appliedFacets4);
                filterTags4List.add(decodedAppliedTagFilter4);
            }
        }

        Map<String, String> predicate = new HashMap<String, String>();
        resourceSearchPath = !StringUtils.isEmpty(resourceSearchPath) ? resourceSearchPath : currentPage.getPath();
        predicate.put("path", resourceSearchPath);
        predicate.put("type", "cq:Page");
        predicate.put("property", "jcr:content/cq:tags");
      /*  predicate.put("2_property","jcr:content/teaserName");
        predicate.put("2_property.operation","exists");*/
        predicate.put("p.facets", "true");

        if (!StringUtils.isEmpty(searchText)) {
            predicate.put("fulltext", searchText);
        }

        if (filterTags1List != null && filterTags1List.size() > 0) {
            int i = 1;
            for (String filterTag1 : filterTags1List) {
                if (filterTags1List.size() == 1) {
                    predicate.put("1_property", "jcr:content/@cq:tags");
                    predicate.put("1_property.value", filterTag1);
                    break;
                } else {
                    predicate.put("1_group." + i + "_property.", "jcr:content/@cq:tags");
                    predicate.put("1_group." + i + "_property.value", filterTag1);
                    predicate.put("1_group.p.or", "true");
                }
                i = i + 1;
            }
        }

        if (filterTags2List != null && filterTags2List.size() > 0) {
            int i = 1;
            for (String filterTag2 : filterTags2List) {
                if (filterTags2List.size() == 1) {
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

        if (filterTags3List != null && filterTags3List.size() > 0) {
            int i = 1;
            for (String filterTag3 : filterTags3List) {
                if (filterTags3List.size() == 1) {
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

        if (filterTags4List != null && filterTags4List.size() > 0) {
            int i = 1;
            for (String filterTag4 : filterTags4List) {
                if (filterTags4List.size() == 1) {
                    predicate.put("4_property", "jcr:content/@cq:tags");
                    predicate.put("4_property.value", filterTag4);
                    break;
                } else {
                    predicate.put("4_group." + i + "_property", "jcr:content/@cq:tags");
                    predicate.put("4_group." + i + "_property.value", filterTag4);
                    predicate.put("4_group.p.or", "true");
                }
                i = i + 1;
            }
        }
        if(StringUtils.isEmpty(searchSortBy)){
            predicate.put("orderby", "@jcr:content/blogheader/publicationDate");
            predicate.put("orderby.sort", SORT_DESCENDING);
        }
        else if (!StringUtils.isEmpty(searchSortBy) && searchSortBy.equalsIgnoreCase("atoZ")) {
            predicate.put("orderby", "@jcr:content/teaserName");
            predicate.put("orderby.sort", SORT_ASCENDING);
        } else if (!StringUtils.isEmpty(searchSortBy) && searchSortBy.equalsIgnoreCase("ztoA")) {
            predicate.put("orderby", "@jcr:content/teaserName");
            predicate.put("orderby.sort", SORT_DESCENDING);
        } else {
            predicate.put("orderby", "@jcr:score");
            predicate.put("orderby.sort", SORT_ASCENDING);
        }

        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
        if (pageNumber > 0 && pageSize > 0) {
            query.setStart((pageNumber - 1) * pageSize);
            query.setHitsPerPage(pageSize);
        }

        SearchResult result = query.getResult();
        SearchHelper searchHelper = new SearchHelper();

        String defaultImage = StringUtils.EMPTY;
        if (componentValueMap.get("defaultImage") != null) {
            defaultImage = componentValueMap.get("defaultImage", StringUtils.EMPTY);
        }

        JsonObject facetsJsonObject = getResourceListingFacets(result, componentValueMap, req);
        List<JsonObject> resultJsonObject = getResourceResults(result, req, defaultImage);

        long totalMatches = result.getTotalMatches();
        int numberOfPages = (int) Math.ceil((double) totalMatches / (double) pageSize);
        String count = searchHelper.GetCount(pageSize, pageNumber, numberOfPages, totalMatches);

        resourceListingJsonObject.addProperty("activePage", pageNumber);
        resourceListingJsonObject.addProperty("count", count);
        resourceListingJsonObject.addProperty("perPage", pageSize);
        resourceListingJsonObject.addProperty("sortBy", searchSortBy);
        resourceListingJsonObject.addProperty("totalItemsCount", totalMatches);
        resourceListingJsonObject.addProperty("paginationCount", numberOfPages);
        resourceListingJsonObject.add("facets", gson.toJsonTree(facetsJsonObject));
        resourceListingJsonObject.add("appliedFacets", gson.toJsonTree(appliedFacetsJsonList));
        resourceListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));
        resourceListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.listingPageDictionary(i18n, noResultMessage)));

        return resourceListingJsonObject;
    }

    private JsonObject getResourceListingFacets(SearchResult result, ValueMap componentValueMap, final SlingHttpServletRequest req) throws RepositoryException {
        JsonObject facetsJsonObject = new JsonObject();
        String tagsFacet1 = "";
        String tagsFacet2 = "";
        String tagsFacet3 = "";
        if (componentValueMap.get("filterTags1", String.class) != null) {
            tagsFacet1 = componentValueMap.get("filterTags1", String.class);
        }
        if (componentValueMap.get("filterTags2", String.class) != null) {
            tagsFacet2 = componentValueMap.get("filterTags2", String.class);
        }
        if (componentValueMap.get("filterTags3", String.class) != null) {
            tagsFacet3 = componentValueMap.get("filterTags3", String.class);
        }
        Map<String, Facet> facets = result.getFacets();
        List<SearchFacet> facetTagsList1 = new ArrayList<>();
        List<SearchFacet> facetTagsList2 = new ArrayList<>();
        List<SearchFacet> facetTagsList3 = new ArrayList<>();
        Tag dropdownPathTag1 = null;
        Tag dropdownPathTag2 = null;
        Tag dropdownPathTag3 = null;
        for (String key : facets.keySet()) {
            Facet facet = facets.get(key);
            if (facet.getContainsHit()) {
                for (Bucket bucket : facet.getBuckets()) {
                    Map<String, String> params = bucket.getPredicate().getParameters();
                    if (params != null && params.containsKey("property")) {
                        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
                        Tag tag = tagManager.resolve(bucket.getValue());
                        if (tag != null && tag.getPath() != null) {
                            if (!StringUtils.isEmpty(tagsFacet1)) {
                                dropdownPathTag1 = tagManager.resolve(tagsFacet1);
                            }
                            if (!StringUtils.isEmpty(tagsFacet2)) {
                                dropdownPathTag2 = tagManager.resolve(tagsFacet2);
                            }
                            if (!StringUtils.isEmpty(tagsFacet3)) {
                                dropdownPathTag3 = tagManager.resolve(tagsFacet3);
                            }

                            String encodedTagId = getEncodedString(tag.getTagID());
                            SearchFacet searchFacet = new SearchFacet(tag.getTitle(), encodedTagId, bucket.getCount());
                            if (dropdownPathTag1 != null && tag.getPath().contains(dropdownPathTag1.getPath())) {
                                facetTagsList1.add(searchFacet);
                            }
                            if (dropdownPathTag2 != null && tag.getPath().contains(dropdownPathTag2.getPath())) {
                                facetTagsList2.add(searchFacet);
                            }
                            if (dropdownPathTag3 != null && tag.getPath().contains(dropdownPathTag3.getPath())) {
                                facetTagsList3.add(searchFacet);
                            }
                        }
                    }
                }
            }
        }

        if (dropdownPathTag1 != null) {
            JsonObject filter1JsonObject = new JsonObject();
            filter1JsonObject.addProperty("label", dropdownPathTag1.getTitle());
            filter1JsonObject.add("options", gson.toJsonTree(facetTagsList1));
            facetsJsonObject.add("filter1", gson.toJsonTree(filter1JsonObject));
        }

        if (dropdownPathTag2 != null) {
            JsonObject filter2JsonObject = new JsonObject();
            filter2JsonObject.addProperty("label", dropdownPathTag2.getTitle());
            filter2JsonObject.add("options", gson.toJsonTree(facetTagsList2));
            facetsJsonObject.add("filter2", gson.toJsonTree(filter2JsonObject));
        }

        if (dropdownPathTag3 != null) {
            JsonObject filter3JsonObject = new JsonObject();
            filter3JsonObject.addProperty("label", dropdownPathTag3.getTitle());
            filter3JsonObject.add("options", gson.toJsonTree(facetTagsList3));
            facetsJsonObject.add("filter3", gson.toJsonTree(filter3JsonObject));
        }

        return facetsJsonObject;
    }

    private List<JsonObject> getResourceResults(SearchResult result, SlingHttpServletRequest req, String defaultImage) throws RepositoryException {
        List<JsonObject> resultJsonObject = new ArrayList<>();
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
            Page page = resource.adaptTo(Page.class);
        /*for (Hit hit : result.getHits()) {
            Page page = hit.getResource().adaptTo(Page.class);*/
            ValueMap valueMap = page.getProperties();
            JsonObject resultObject = new JsonObject();
            String digitalAssetResource = StringUtils.EMPTY;
            String teaserVideo = StringUtils.EMPTY;
            if (page != null) {
                if (valueMap.get("teaserVideo", String.class) != null) {
                    teaserVideo = valueMap.get("teaserVideo", String.class);
                    resultObject.addProperty("videoUrl", teaserVideo);
                }
                if (valueMap.get("teaserVideoThumbnail", String.class) != null) {
                    resultObject.addProperty("videoThumbnail", valueMap.get("teaserVideoThumbnail", String.class));
                }

                if (valueMap.get("resourcePath", String.class) != null) {
                    digitalAssetResource = valueMap.get("resourcePath", String.class);
                }

                if (valueMap.get("teaserType", String.class) != null) {
                    if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video") && !digitalAssetResource.isEmpty()) {
                        if (resourcePathIsVideo(digitalAssetResource, req) && teaserVideo.equalsIgnoreCase(digitalAssetResource)) {
                            resultObject.addProperty("isVideo", "true");
                            resultObject.addProperty("primaryCtaLabel", "watch video");
                            resultObject.addProperty("primaryCtaUrl", teaserVideo);
                            resultObject.addProperty("secondaryCtaLabel", "learn more");
                            resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                        } else if (resourcePathIsVideo(digitalAssetResource, req) && !teaserVideo.equalsIgnoreCase(digitalAssetResource)) {
                            resultObject.addProperty("isVideo", "true");
                            resultObject.addProperty("primaryCtaLabel", "watch video");
                            resultObject.addProperty("primaryCtaUrl", teaserVideo);
                            resultObject.addProperty("secondaryCtaLabel", "learn more");
                            resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                        } else {
                            resultObject.addProperty("isVideo", "true");
                            resultObject.addProperty("primaryCtaLabel", "download");
                            resultObject.addProperty("primaryCtaUrl", digitalAssetResource);
                            resultObject.addProperty("secondaryCtaLabel", "learn more");
                            resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                        }
                    } else if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video") && digitalAssetResource.isEmpty()) {
                        resultObject.addProperty("isVideo", "true");
                        resultObject.addProperty("primaryCtaLabel", "watch video");
                        resultObject.addProperty("secondaryCtaLabel", "learn more");
                        resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    } else if (valueMap.get("teaserType", String.class).equalsIgnoreCase("image") && !digitalAssetResource.isEmpty()) {
                        if (resourcePathIsVideo(digitalAssetResource, req) || valueMap.get("teaserImage", String.class).equalsIgnoreCase(digitalAssetResource)) {
                            resultObject.addProperty("isVideo", "false");
                            resultObject.addProperty("primaryCtaLabel", "learn more");
                            resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                        } else {
                            resultObject.addProperty("isVideo", "false");
                            resultObject.addProperty("primaryCtaLabel", "download");
                            resultObject.addProperty("primaryCtaUrl", digitalAssetResource);
                            resultObject.addProperty("secondaryCtaLabel", "learn more");
                            resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                        }
                    } else {
                        resultObject.addProperty("isVideo", "false");
                        resultObject.addProperty("primaryCtaLabel", "learn more");
                        resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    }
                }
                if (valueMap.get("teaserName", String.class) != null) {
                    resultObject.addProperty("heading", valueMap.get("teaserName", String.class));
                }
                if (valueMap.get("teaserDescription", String.class) != null) {
                    resultObject.addProperty("description", valueMap.get("teaserDescription", String.class));
                }
                if (valueMap.get("teaserImage", String.class) != null) {
                    String teaserImage = valueMap.get("teaserImage", String.class);
                    resultObject.addProperty("image", teaserImage);
                    resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), teaserImage));
                } else {
                    resultObject.addProperty("image", defaultImage);
                    resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), defaultImage));
                }

                if (valueMap.get("publicationDate") != null) {
                    String formattedDate = "";
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy");
                    if (valueMap.get("publicationDate") != null) {
                        formattedDate = sdf.format(valueMap.get("publicationDate", Date.class));
                    }
                    resultObject.addProperty("date", formattedDate);
                }

                if (valueMap.get("cq:tags") != null) {
                    String[] tags = (String[]) valueMap.get("cq:tags");
                    String resourceType = StringUtils.EMPTY;
                    for (String tag : tags) {
                        if (tag.contains("/resource-types")) {
                            TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
                            Tag resourceTypeTag = tagManager.resolve(tag);
                            if (resourceTypeTag != null) {
                                resourceType += resourceTypeTag.getTitle() + ", ";
                            }
                        }
                    }
                    if (!resourceType.isEmpty()) {
                        resourceType = resourceType.substring(0, resourceType.length() - 2);
                    }
                    resultObject.addProperty("categoryType", resourceType);
                }
            }
            resultJsonObject.add(resultObject);
            if (!resources.hasNext()) {
                resource.getResourceResolver().close();
                log.debug(" -- resource resolve is closed in getResourceResults method-{}", resource);
            }
        }

        return resultJsonObject;
    }

    private Boolean resourcePathIsVideo(final String resourcePath,  SlingHttpServletRequest request) {
        List<String> mediaList = Arrays.asList("youtube.com", "youku.com", "wistia.com", "vimeo.com");
        Boolean isDamVideo = false;

        ResourceResolver resourceResolver = request.getResourceResolver();

        if (resourceResolver.getResource(resourcePath + IngredionConstants.SLASH + IngredionConstants.JCR_CONTENT + IngredionConstants.SLASH + IngredionConstants.METADATA) != null) {
            Resource damVideoRes = resourceResolver.getResource(resourcePath + IngredionConstants.SLASH + IngredionConstants.JCR_CONTENT + IngredionConstants.SLASH + IngredionConstants.METADATA);
            if (damVideoRes.getValueMap().get("dc:format") != null && damVideoRes.getValueMap().get("dc:format", String.class).contains("video")) {
                isDamVideo = true;
            }
        }

        if (isDamVideo) {
            return true;
        } else {
            for (String media : mediaList) {
                if (resourcePath.contains(media)) {
                    return true;
                } else {
                    return false;
                }
            }
        }

        return false;
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, I18n i18n) throws RepositoryException {
        return GetSearchListingItemsByTechAndSdsDocuments(queryBuilder, regionPageService, req, i18n, false);
    }

    public JsonObject GetSearchListingItemsByTechAndSdsDocuments(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, I18n i18n, boolean allowEmptySearch) throws RepositoryException {
        JsonObject searchListingJsonObject = new JsonObject();
        Region region = regionPageService.getRegion(req);

        DocumentSearchBuilder documentSearchBuilder = createDocumentSearchBuilder(req, region, i18n);
        SearchResult result = executeDocumentSearch(queryBuilder, req, documentSearchBuilder, false, allowEmptySearch);
        req.setAttribute("documentSearchResults", result);

        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();
        String noResultMessage = "";
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }

        JsonObject facetsJsonObject = getSearchListingFacetsByTechnicalandSdsDocuments(result, req, i18n);
        List<JsonObject> resultJsonObject = getSearchListingResultsByTechnicalAndSdsDocuments(result, req, i18n);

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
        searchListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.listingPageDictionary(i18n, noResultMessage)));

        return searchListingJsonObject;
    }

    private DocumentSearchBuilder createDocumentSearchBuilder(final SlingHttpServletRequest req, Region region, I18n i18n) {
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
                    docLabel = i18n.get("sdsDocFilter");
                } else if (doc.equals("technical")) {
                    docLabel = i18n.get("techDocFilter");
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
            predicate.put("2_property", "jcr:content/metadata/ingredion:documentCategory");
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

        Session session = req.getResourceResolver().adaptTo(Session.class);
        Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), session);
        if (documentSearchBuilder.getPageNumber() > 0 && documentSearchBuilder.getPageSize() > 0) {
            query.setStart((documentSearchBuilder.getPageNumber() - 1) * documentSearchBuilder.getPageSize());
            query.setHitsPerPage(documentSearchBuilder.getPageSize());
        }

        return query.getResult();
    }

    private JsonObject getSearchListingFacetsByTechnicalandSdsDocuments(SearchResult result, SlingHttpServletRequest req, I18n i18n) {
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
                            if (params.get("property").contains("ingredion:documentTypeId")) {
                                SearchFacet searchFacet = new SearchFacet(bucket.getValue(), getEncodedString(bucket.getValue()), bucket.getCount());
                                facetList.add(searchFacet);
                            } else if (params.get("property").contains("ingredion:documentCategory")) {
                                SearchFacet searchFacet = null;
                                if (bucket.getValue().equals("sds")) {
                                    searchFacet = new SearchFacet(i18n.get("sdsDocFilter"), bucket.getValue(), bucket.getCount());
                                } else if (bucket.getValue().equals("technical")) {
                                    searchFacet = new SearchFacet(i18n.get("techDocFilter"), bucket.getValue(), bucket.getCount());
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
                    applicationFacetsJsonObject.addProperty("label", i18n.get("docCategoryFilterGroup"));
                    applicationFacetsJsonObject.add("options", gson.toJsonTree(entry.getValue()));
                    facetsJsonObject.add("documentCategory", gson.toJsonTree(applicationFacetsJsonObject));
                }
            }
        } catch (RepositoryException e) {
            log.error("RepositoryException" + e.getMessage());
        }
        return facetsJsonObject;
    }

    private List<JsonObject> getSearchListingResultsByTechnicalAndSdsDocuments(SearchResult result, SlingHttpServletRequest req, I18n i18n) throws RepositoryException {
        List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null == result) {
            return resultJsonObject;
        }
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resource = resources.next();
            Asset asset= resource.adaptTo(Asset.class);
        /*for (Hit hit : result.getHits()) {
            Asset asset = hit.getResource().adaptTo(Asset.class);*/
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
                resultObject.addProperty("assetLabel", i18n.get("Download"));
            }
            resultJsonObject.add(resultObject);
            if (!resources.hasNext()) {
                resource.getResourceResolver().close();
                log.debug(" -- resource resolve is closed in getSearchListingResultsByTechnicalAndSdsDocuments method-{}", resource);
            }
        }

        return resultJsonObject;
    }

    public JsonObject GetSearchListingByContentAndResource(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage) throws RepositoryException {
        return GetSearchListingByContentAndResource(queryBuilder, req, i18n, currentPage, false);
    }

    public JsonObject GetSearchListingByContentAndResource(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage, boolean allowEmptySearch) throws RepositoryException {
        JsonObject resourceListingJsonObject = new JsonObject();

        ContentSearchBuilder contentSearchBuilder = createContentSearchBuilder(req, currentPage);
        SearchResult result = executeContentSearch(queryBuilder, req, contentSearchBuilder, false, allowEmptySearch);
        req.setAttribute("contentSearchResults", result);

        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();
        String noResultMessage = StringUtils.EMPTY;
        String defaultImage = StringUtils.EMPTY;
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }
        if (componentValueMap.get("defaultImage", String.class) != null) {
            defaultImage = componentValueMap.get("defaultImage", String.class);
        }

        JsonObject facetsJsonObject = getSearchListingContentFacets(result, componentValueMap, req);
        List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null != result) {
            Iterator<Resource> resources = result.getResources();
            while (resources.hasNext()) {
                Resource resourceNew = resources.next();
                Page page = resourceNew.adaptTo(Page.class);
            /*for (Hit hit : result.getHits()) {
                Page page = hit.getResource().adaptTo(Page.class);*/
                if (page.getProperties().get("cq:template").toString().equalsIgnoreCase(IngredionConstants.TEMPLATE_RESOURCE_PAGE)) {
                    resultJsonObject.add(getResourceItem(page, req, defaultImage, i18n));
                } else {
                    resultJsonObject.add(getContentItem(page, req, defaultImage, i18n));
                }
                if (!resources.hasNext()) {
                    resourceNew.getResourceResolver().close();
                    log.debug(" -- resource resolve is closed in GetSearchListingByContentAndResource method-{}", resource);
                }
            }
        }

        SearchHelper searchHelper = new SearchHelper();
        long totalMatches = 0;
        if (null != result) {
            totalMatches = result.getTotalMatches();
        }
        int numberOfPages = (int) Math.ceil((double) totalMatches / (double) contentSearchBuilder.getPageSize());
        String count = searchHelper.GetCount(contentSearchBuilder.getPageSize(), contentSearchBuilder.getPageNumber(), numberOfPages, totalMatches);

        resourceListingJsonObject.addProperty("activePage", contentSearchBuilder.getPageNumber());
        resourceListingJsonObject.addProperty("count", count);
        resourceListingJsonObject.addProperty("perPage", contentSearchBuilder.getPageSize());
        resourceListingJsonObject.addProperty("sortBy", contentSearchBuilder.getSearchSortBy());
        resourceListingJsonObject.addProperty("totalItemsCount", totalMatches);
        resourceListingJsonObject.addProperty("paginationCount", numberOfPages);
        resourceListingJsonObject.add("facets", gson.toJsonTree(facetsJsonObject));
        resourceListingJsonObject.add("appliedFacets", gson.toJsonTree(contentSearchBuilder.getAppliedFacetsJsonList()));
        resourceListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));
        resourceListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.listingPageDictionary(i18n, noResultMessage)));

        return resourceListingJsonObject;
    }

    private ContentSearchBuilder createContentSearchBuilder(final SlingHttpServletRequest req, Page currentPage) {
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

        String searchPath = GlobalUtil.getHomepagePath(currentPage);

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

    private JsonObject getSearchListingContentFacets(SearchResult result, ValueMap componentValueMap, final SlingHttpServletRequest req) throws RepositoryException {
        JsonObject facetsJsonObject = new JsonObject();
        if (null == result) {
            return facetsJsonObject;
        }
        String tagsFacet1 = "";
        String tagsFacet2 = "";
        String tagsFacet3 = "";
        if (req.getResource().getResourceType().equals(IngredionConstants.RESOURCE_TYPE_SEARCH_RESULTS)) {
            if (componentValueMap.get("filterTags1Tab1", String.class) != null) {
                tagsFacet1 = componentValueMap.get("filterTags1Tab1", String.class);
            }
            if (componentValueMap.get("filterTags2Tab1", String.class) != null) {
                tagsFacet2 = componentValueMap.get("filterTags2Tab1", String.class);
            }
            if (componentValueMap.get("filterTags3Tab1", String.class) != null) {
                tagsFacet3 = componentValueMap.get("filterTags3Tab1", String.class);
            }
        } else {
            if (componentValueMap.get("filterTags1", String.class) != null) {
                tagsFacet1 = componentValueMap.get("filterTags1", String.class);
            }
            if (componentValueMap.get("filterTags2", String.class) != null) {
                tagsFacet2 = componentValueMap.get("filterTags2", String.class);
            }
            if (componentValueMap.get("filterTags3", String.class) != null) {
                tagsFacet3 = componentValueMap.get("filterTags3", String.class);
            }
        }
        Map<String, Facet> facets = result.getFacets();
        List<SearchFacet> facetTagsList1 = new ArrayList<>();
        List<SearchFacet> facetTagsList2 = new ArrayList<>();
        List<SearchFacet> facetTagsList3 = new ArrayList<>();

        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
        Tag dropdownPathTag1 = null;
        Tag dropdownPathTag2 = null;
        Tag dropdownPathTag3 = null;
        if (!StringUtils.isEmpty(tagsFacet1)) {
            dropdownPathTag1 = tagManager.resolve(tagsFacet1);
        }
        if (!StringUtils.isEmpty(tagsFacet2)) {
            dropdownPathTag2 = tagManager.resolve(tagsFacet2);
        }
        if (!StringUtils.isEmpty(tagsFacet3)) {
            dropdownPathTag3 = tagManager.resolve(tagsFacet3);
        }

        for (String key : facets.keySet()) {
            Facet facet = facets.get(key);
            if (facet.getContainsHit()) {
                for (Bucket bucket : facet.getBuckets()) {
                    Map<String, String> params = bucket.getPredicate().getParameters();
                    if (params != null && params.containsKey("property") && params.get("property").equals("jcr:content/cq:tags")) {
                        Tag tag = tagManager.resolve(bucket.getValue());
                        if (tag != null) {
                            SearchFacet searchFacet = new SearchFacet(tag.getTitle(), getEncodedString(tag.getTagID()), bucket.getCount());
                            if (dropdownPathTag1 != null && tag.getPath().contains(dropdownPathTag1.getPath())) {
                                facetTagsList1.add(searchFacet);
                            }
                            if (dropdownPathTag2 != null && tag.getPath().contains(dropdownPathTag2.getPath())) {
                                facetTagsList2.add(searchFacet);
                            }
                            if (dropdownPathTag3 != null && tag.getPath().contains(dropdownPathTag3.getPath())) {
                                facetTagsList3.add(searchFacet);
                            }
                        }
                    }
                }
            }
        }

        if (dropdownPathTag1 != null) {
            JsonObject filter1JsonObject = new JsonObject();
            filter1JsonObject.addProperty("label", dropdownPathTag1.getTitle());
            filter1JsonObject.add("options", gson.toJsonTree(facetTagsList1));
            facetsJsonObject.add("filter1", gson.toJsonTree(filter1JsonObject));
        }

        if (dropdownPathTag2 != null) {
            JsonObject filter2JsonObject = new JsonObject();
            filter2JsonObject.addProperty("label", dropdownPathTag2.getTitle());
            filter2JsonObject.add("options", gson.toJsonTree(facetTagsList2));
            facetsJsonObject.add("filter2", gson.toJsonTree(filter2JsonObject));
        }

        if (dropdownPathTag3 != null) {
            JsonObject filter3JsonObject = new JsonObject();
            filter3JsonObject.addProperty("label", dropdownPathTag3.getTitle());
            filter3JsonObject.add("options", gson.toJsonTree(facetTagsList3));
            facetsJsonObject.add("filter3", gson.toJsonTree(filter3JsonObject));
        }

        return facetsJsonObject;
    }

    private JsonObject getContentItem(Page page, SlingHttpServletRequest req, String defaultImage, I18n i18n) {
        JsonObject resultObject = new JsonObject();
        ValueMap valueMap = page.getProperties();
        String digitalAssetResource = StringUtils.EMPTY;
        String teaserVideo = StringUtils.EMPTY;
        if (page != null) {
            resultObject.addProperty("primaryCtaLabel", i18n.get("Learn More"));
            resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
            if (valueMap.get("teaserName") != null && !valueMap.get("teaserName").toString().isEmpty()) {
                resultObject.addProperty("heading", valueMap.get("teaserName", String.class));
            } else {
                resultObject.addProperty("heading", page.getTitle());
            }
            if (valueMap.get("teaserDescription") != null && !valueMap.get("teaserDescription").toString().isEmpty()) {
                resultObject.addProperty("description", valueMap.get("teaserDescription", String.class));
            } else if (page.getDescription() != null && !page.getDescription().isEmpty()) {
                resultObject.addProperty("description", page.getDescription());
            } else {
                resultObject.addProperty("description", "");
            }
            if (valueMap.get("teaserImage", String.class) != null) {
                String teaserImage = valueMap.get("teaserImage", String.class);
                resultObject.addProperty("image", teaserImage);
                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), teaserImage));
            } else {
                resultObject.addProperty("image", defaultImage);
                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), defaultImage));
            }
            resultObject.addProperty("isResourceCard", "false");
            if (valueMap.get("teaserVideo", String.class) != null) {
                teaserVideo = valueMap.get("teaserVideo", String.class);
                resultObject.addProperty("videoUrl", teaserVideo);
            }
            if (valueMap.get("teaserVideoThumbnail", String.class) != null) {
                resultObject.addProperty("videoThumbnail", valueMap.get("teaserVideoThumbnail", String.class));
            }
            if (valueMap.get("resourcePath", String.class) != null) {
                digitalAssetResource = valueMap.get("resourcePath", String.class);
            }
            if (valueMap.get("teaserType", String.class) != null) {
                if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video") && !digitalAssetResource.isEmpty()) {
                    if (resourcePathIsVideo(digitalAssetResource, req) && teaserVideo.equalsIgnoreCase(digitalAssetResource)) {
                        resultObject.addProperty("isVideo", "true");
                        resultObject.addProperty("primaryCtaLabel", "watch video");
                        resultObject.addProperty("primaryCtaUrl", teaserVideo);
                        resultObject.addProperty("secondaryCtaLabel", "learn more");
                        resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    } else if (resourcePathIsVideo(digitalAssetResource, req) && !teaserVideo.equalsIgnoreCase(digitalAssetResource)) {
                        resultObject.addProperty("isVideo", "true");
                        resultObject.addProperty("primaryCtaLabel", "watch video");
                        resultObject.addProperty("primaryCtaUrl", teaserVideo);
                        resultObject.addProperty("secondaryCtaLabel", "learn more");
                        resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    } else {
                        resultObject.addProperty("isVideo", "true");
                        resultObject.addProperty("primaryCtaLabel", "download");
                        resultObject.addProperty("primaryCtaUrl", digitalAssetResource);
                        resultObject.addProperty("secondaryCtaLabel", "learn more");
                        resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    }
                } else if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video") && digitalAssetResource.isEmpty()) {
                    resultObject.addProperty("isVideo", "true");
                    resultObject.addProperty("primaryCtaLabel", "watch video");
                    resultObject.addProperty("secondaryCtaLabel", "learn more");
                    resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                } else if (valueMap.get("teaserType", String.class).equalsIgnoreCase("image") && !digitalAssetResource.isEmpty()) {
                    if (resourcePathIsVideo(digitalAssetResource, req) || valueMap.get("teaserImage", String.class).equalsIgnoreCase(digitalAssetResource)) {
                        resultObject.addProperty("isVideo", "false");
                        resultObject.addProperty("primaryCtaLabel", "learn more");
                        resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    } else {
                        resultObject.addProperty("isVideo", "false");
                        resultObject.addProperty("primaryCtaLabel", "download");
                        resultObject.addProperty("primaryCtaUrl", digitalAssetResource);
                        resultObject.addProperty("secondaryCtaLabel", "learn more");
                        resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                    }
                }
            }
        }
        return resultObject;
    }

    private JsonObject getResourceItem(Page page, SlingHttpServletRequest req, String defaultImage, I18n i18n) {
        JsonObject resultObject = new JsonObject();
        ValueMap valueMap = page.getProperties();
        if (page != null) {
            if (valueMap.get("teaserVideo", String.class) != null) {
                resultObject.addProperty("videoUrl", valueMap.get("teaserVideo", String.class));
            } else {
                resultObject.addProperty("videoUrl", "");
            }
            if (valueMap.get("teaserVideoThumbnail", String.class) != null) {
                resultObject.addProperty("videoThumbnail", valueMap.get("teaserVideoThumbnail", String.class));
            } else {
                resultObject.addProperty("videoThumbnail", "");
            }
            if (valueMap.get("teaserType", String.class) != null) {
                if (valueMap.get("teaserType", String.class).equalsIgnoreCase("video")) {
                    resultObject.addProperty("isVideo", "true");
                    resultObject.addProperty("primaryCtaLabel", i18n.get("Watch Video"));
                    resultObject.addProperty("primaryCtaUrl", "");
                } else {
                    resultObject.addProperty("isVideo", "false");
                    resultObject.addProperty("primaryCtaLabel", i18n.get("Learn More"));
                    resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), req.getResourceResolver(), page.getPath()));
                }
            }
            if (valueMap.get("teaserName", String.class) != null) {
                resultObject.addProperty("heading", valueMap.get("teaserName", String.class));
            } else {
                resultObject.addProperty("heading", page.getTitle());
            }
            if (valueMap.get("teaserDescription", String.class) != null) {
                resultObject.addProperty("description", valueMap.get("teaserDescription", String.class));
            } else if (page.getDescription() != null && !page.getDescription().isEmpty()) {
                resultObject.addProperty("description", page.getDescription());
            } else {
                resultObject.addProperty("description", "");
            }
            if (valueMap.get("teaserImage", String.class) != null) {
                String teaserImage = valueMap.get("teaserImage", String.class);
                resultObject.addProperty("image", teaserImage);
                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), teaserImage));
            } else {
                resultObject.addProperty("image", defaultImage);
                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(req.getResourceResolver(), defaultImage));
            }

            if (valueMap.get("publicationDate") != null) {
                String formattedDate = "";
                SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy");
                if (valueMap.get("publicationDate") != null) {
                    formattedDate = sdf.format(valueMap.get("publicationDate", Date.class));
                }
                resultObject.addProperty("date", formattedDate);
            } else {
                resultObject.addProperty("date", "");
            }

            if (valueMap.get("cq:tags") != null) {
                String[] tags = (String[]) valueMap.get("cq:tags");
                String resourceType = StringUtils.EMPTY;
                for (String tag : tags) {
                    if (tag.contains("/resource-types")) {
                        TagManager tagManager = req.getResourceResolver().adaptTo(TagManager.class);
                        Tag resourceTypeTag = tagManager.resolve(tag);
                        if (resourceTypeTag != null) {
                            resourceType += resourceTypeTag.getTitle() + ", ";
                        }
                    }
                }
                if (!resourceType.isEmpty()) {
                    resourceType = resourceType.substring(0, resourceType.length() - 2);
                }
                resultObject.addProperty("categoryType", resourceType);
            }
            resultObject.addProperty("isResourceCard", "true");
        }
        return resultObject;
    }

    public JsonObject getEventListingItems(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage) {
        return getEventListingItems(queryBuilder, req, i18n, currentPage, true);
    }

    public JsonObject getEventListingItems(QueryBuilder queryBuilder, final SlingHttpServletRequest req, I18n i18n, Page currentPage, boolean allowEmptySearch) {
        JsonObject eventListingJsonObject = new JsonObject();
        SearchHelper searchHelper = new SearchHelper();
        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();

        EventSearchBuilder eventSearchBuilder = createEventSearchBuilder(req, i18n, resource, componentValueMap);
        SearchResult result = executeEventListingSearch(queryBuilder, req, searchHelper, eventSearchBuilder, false, allowEmptySearch);
        req.setAttribute("eventSearchResults", result);

        String noResultMessage = "";
        String defaultImage = "";
        if (componentValueMap.get("noResultSuggestion", String.class) != null) {
            noResultMessage = componentValueMap.get("noResultSuggestion", String.class);
        }
        if (componentValueMap.get("defaultImage", String.class) != null) {
            defaultImage = componentValueMap.get("defaultImage", String.class);
        }

        List<JsonObject> resultJsonObject = getEventResults(result, req, defaultImage);
        long totalMatches = 0;
        if (null != result) {
           totalMatches = result.getTotalMatches();
        }
        int numberOfPages = (int) Math.ceil((double) totalMatches / (double) eventSearchBuilder.getPageSize());
        String count = searchHelper.GetCount(eventSearchBuilder.getPageSize(), eventSearchBuilder.getPageNumber(), numberOfPages, totalMatches);

        eventListingJsonObject.addProperty("activePage", eventSearchBuilder.getPageNumber());
        eventListingJsonObject.addProperty("count", count);
        eventListingJsonObject.addProperty("perPage", eventSearchBuilder.getPageSize());
        eventListingJsonObject.addProperty("sortBy", eventSearchBuilder.getSearchSortBy());
        eventListingJsonObject.addProperty("totalItemsCount", totalMatches);
        eventListingJsonObject.addProperty("paginationCount", numberOfPages);
        eventListingJsonObject.add("facets", gson.toJsonTree(eventSearchBuilder.getFacetsJsonObject()));
        eventListingJsonObject.add("results", gson.toJsonTree(resultJsonObject));
        eventListingJsonObject.add("textDictionary", gson.toJsonTree(searchHelper.getEventListingDictionary(i18n, noResultMessage)));
        return eventListingJsonObject;
    }

    private EventSearchBuilder createEventSearchBuilder(final SlingHttpServletRequest req, I18n i18n, Resource resource, ValueMap componentValueMap) {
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
        yearJsonObject.addProperty("label", i18n.get("Year"));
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

    private List<JsonObject> getEventResults(SearchResult result, SlingHttpServletRequest req, String defaultImage) {
        List<JsonObject> resultJsonObject = new ArrayList<>();
        if (null == result) {
            return resultJsonObject;
        }
        ResourceResolver resolver = req.getResourceResolver();
        Iterator<Resource> resources = result.getResources();
        while(resources.hasNext()) {
            Resource resourceNew = resources.next();
            Page page = resourceNew.adaptTo(Page.class);
            try {
                ValueMap valueMap = page.getProperties();
                JsonObject resultObject = new JsonObject();
                List<EventDetail> eventDetails = new ArrayList<>();
                eventDetails.add(getEventType(page, resolver));

                if (valueMap.get("isBrightTalkEvent", String.class) != null && valueMap.get("isBrightTalkEvent", String.class).equals("yes")) {
                    resultObject.addProperty("isBrightTalkEvent", true);
                    if (valueMap.get("jcr:title", String.class) != null) {
                        resultObject.addProperty("eventName", valueMap.get("jcr:title", String.class));
                    }
                    resultObject.addProperty("primaryCtaLabel", "Learn More");
                    resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), resolver, page.getPath()));
                    resultObject.addProperty("eventDate", buildEventDate(valueMap, req));
                    if (page != null) {
                        if (req.getResourceResolver() != null && !StringUtils.isEmpty(page.getPath())) {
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
                                        if (resourceType.equalsIgnoreCase("ingredion-com/components/content/brighttalkEvent")) {
                                            if (next.hasProperty("eventThemeLabel")) {
                                                resultObject.addProperty("eventLabel", next.getProperty("eventThemeLabel").getString());
                                            }
                                            if (next.hasProperty("description")) {
                                                resultObject.addProperty("description", next.getProperty("description").getString());
                                            }
                                            if (next.hasProperty("location")) {
                                                EventDetail location = new EventDetail("Location", next.getProperty("location").getString());
                                                eventDetails.add(location);
                                            }
                                            if (next.hasProperty("eventImage")) {
                                                resultObject.addProperty("image", next.getProperty("eventImage").getString());
                                                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(resolver, next.getProperty("eventImage").getString()));
                                            }
                                            if (next.hasProperty("eventSite")) {
                                                resultObject.addProperty("secondaryCtaLabel", "Go to event site");
                                                resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), resolver, next.getProperty("eventSite").getString()));
                                            }
                                            resultObject.addProperty("eventDate", buildEventDate(valueMap, req));
                                        }
                                    }
                                }
                            }
                        }
                    }
                    resultObject.add("details", gson.toJsonTree(eventDetails));
                    resultJsonObject.add(resultObject);
                } else {
                    resultObject.addProperty("isBrightTalkEvent", false);
                    if (page != null) {
                        if (req.getResourceResolver() != null && !StringUtils.isEmpty(page.getPath())) {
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
                                        if (resourceType.equalsIgnoreCase("ingredion-com/components/content/customEventDetail")) {
                                            if (next.hasProperty("eventThemeLabel")) {
                                                resultObject.addProperty("eventLabel", next.getProperty("eventThemeLabel").getString());
                                            }
                                            if (next.hasProperty("imagePath")) {
                                                resultObject.addProperty("image", next.getProperty("imagePath").getString());
                                                resultObject.addProperty("imageAltText", GlobalUtil.getAltText(resolver, next.getProperty("imagePath").getString()));
                                            }
                                            if (next.hasProperty("eventHeading")) {
                                                resultObject.addProperty("eventName", next.getProperty("eventHeading").getString());
                                            }
                                            if (next.hasProperty("eventSummary")) {
                                                resultObject.addProperty("description", next.getProperty("eventSummary").getString());
                                            }
                                            if (next.hasProperty("bodyCTALabel")) {
                                                resultObject.addProperty("primaryCtaLabel", next.getProperty("bodyCTALabel").getString());
                                            }
                                            if (next.hasProperty("bodyCTALink")) {
                                                resultObject.addProperty("primaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), resolver, next.getProperty("bodyCTALink").getString()));
                                            }
                                            if (next.hasProperty("location")) {
                                                EventDetail location = new EventDetail("Location", next.getProperty("location").getString());
                                                eventDetails.add(location);
                                            }
                                            if (next.hasProperty("boothNumber")) {
                                                EventDetail boothNumber = new EventDetail("Booth Number", next.getProperty("boothNumber").getString());
                                                eventDetails.add(boothNumber);
                                            }
                                            if(next.hasProperty("videoPath")){
                                                Resource resource = req.getResource();
                                                PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
                                                Page videoPage = pageManager.getContainingPage(next.getProperty("videoPath").getString());
                                                ValueMap vm = videoPage.getProperties();
                                                ResourceResolver resourceResolver = resource.getResourceResolver();

                                                if (vm.get("teaserVideo", String.class) != null) {
                                                    resultObject.addProperty("videoUrl",GlobalUtil.linkify(resource.getPath(), resourceResolver, vm.get("teaserVideo", String.class)));
                                                }

                                                if (vm.get("teaserVideoThumbnail", String.class) != null) {
                                                    resultObject.addProperty("videoThumbnail",GlobalUtil.linkify(resource.getPath(), resourceResolver, vm.get("teaserVideoThumbnail", String.class)));
                                                    resultObject.addProperty("videoThumbnailAlt",GlobalUtil.getAltText(resourceResolver, vm.get("teaserVideoThumbnail", String.class)));
                                                }
                                            }
                                            resultObject.addProperty("secondaryCtaLabel", "Go to event site");
                                            resultObject.addProperty("secondaryCtaUrl", GlobalUtil.linkify(req.getPathInfo(), resolver, page.getPath()));
                                            resultObject.addProperty("eventDate", buildEventDate(valueMap, req));

                                        }
                                    }
                                }
                            }
                        }
                    }
                    resultObject.add("details", gson.toJsonTree(eventDetails));
                    resultJsonObject.add(resultObject);
                }
            } catch (RepositoryException e) {
                log.info("RepositoryException" + e.getMessage());
            }
            if (!resources.hasNext()) {
                resourceNew.getResourceResolver().close();
                log.debug(" -- resource resolve is closed in getEventResults method-{}", resourceNew);
            }
        }
        return resultJsonObject;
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

    private EventDetail getEventType(final Page page, ResourceResolver resourceResolver) {
        TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
        ValueMap valueMap = page.getProperties();
        if (valueMap.get("eventType", String.class) != null) {
            Tag tag = tagManager.resolve(valueMap.get("eventType", String.class));
            if (tag != null && tag.getTitle() != null) {
                return new EventDetail("Event Type", tag.getTitle());
            } else {
                return new EventDetail("Event Type", "No Type");
            }
        } else {
            return new EventDetail("Event Type", "No Type");
        }

    }

    private String buildEventDate(ValueMap valueMap, SlingHttpServletRequest req) {

        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        DateTimeFormatter sameMonthFormat = DateTimeFormatter.ofPattern("MMMM dd");
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MMMM");
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("dd");
        DateTimeFormatter yearFormat = DateTimeFormatter.ofPattern("yyyy");
        String eventDate = "";

        ZoneId zoneId = ZoneId.of(req.getCookie("userTimeZone").getValue());

        if (valueMap.get("eventStartDate", Date.class) != null
                && valueMap.get("eventEndDate", Date.class) != null) {

            ZonedDateTime eventStartDate = valueMap.get("eventStartDate", Date.class).toInstant().atZone(zoneId);
            ZonedDateTime eventEndDate = valueMap.get("eventEndDate", Date.class).toInstant().atZone(zoneId);

            String startDay = dayFormat.format(eventStartDate);
            String endDay = dayFormat.format(eventEndDate);

            String startMonth = monthFormat.format(eventStartDate);
            String endMonth = monthFormat.format(eventEndDate);

            String startYear = yearFormat.format(eventStartDate);
            String endYear = yearFormat.format(eventEndDate);

            if (startMonth.equalsIgnoreCase(endMonth) && startYear.equalsIgnoreCase(endYear)) {
                eventDate = monthFormat.format(eventStartDate);
                if (startDay.equalsIgnoreCase(endDay)) {
                    eventDate += " " + startDay;
                } else {
                    eventDate += " " + startDay + "-" + endDay;
                }
                eventDate += ", " + startYear;
            } else if (!startMonth.equalsIgnoreCase(endMonth) && startYear.equalsIgnoreCase(endYear)) {
                eventDate = sameMonthFormat.format(eventStartDate) + " - " + sameMonthFormat.format(eventEndDate) + ", " + startYear;
            } else if (!startMonth.equalsIgnoreCase(endMonth) && !startYear.equalsIgnoreCase(endYear)) {
                eventDate = dateFormat.format(eventStartDate) + " - " + dateFormat.format(eventEndDate);
            }
        }
        return eventDate;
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


    public JsonObject GetTabCounts(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, I18n i18n, Page currentPage) {
        return GetTabCounts(queryBuilder, regionPageService, req, i18n, currentPage, false);
    }

    public JsonObject GetTabCounts(QueryBuilder queryBuilder, RegionPageService regionPageService, final SlingHttpServletRequest req, I18n i18n, Page currentPage, boolean allowEmptySearch) {
        JsonObject tabCounts = new JsonObject();

        Region region = regionPageService.getRegion(req);
        SearchHelper searchHelper = new SearchHelper();
        final Resource resource = req.getResource();
        ValueMap componentValueMap = resource.getValueMap();


        SearchResult contentResult;
        if (null != req.getAttribute("contentSearchResults")) {
            contentResult = (SearchResult) req.getAttribute("contentSearchResults");
        } else {
            ContentSearchBuilder contentSearchBuilder = createContentSearchBuilder(req, currentPage);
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
            DocumentSearchBuilder documentSearchBuilder = createDocumentSearchBuilder(req, region, i18n);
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
            EventSearchBuilder eventSearchBuilder = createEventSearchBuilder(req, i18n, resource, componentValueMap);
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
