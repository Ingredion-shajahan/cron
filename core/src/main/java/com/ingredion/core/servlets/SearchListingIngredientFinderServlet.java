package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchRepository;
import com.ingredion.core.models.basePageProperties.impl.Locale;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.servlet.Servlet;
import java.io.IOException;
import java.util.ResourceBundle;

@Component(service = Servlet.class,
        property = {Constants.SERVICE_DESCRIPTION + "=Ingredient Search Listing",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.selectors=" + IngredionConstants.INGREDIENT_SEARCH_SELECTOR,
                "sling.servlet.paths=/bin/searchListing",
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION}

)
public class SearchListingIngredientFinderServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(SearchListingIngredientFinderServlet.class);

    @Reference
    RegionPageService regionPageService;

    @Reference
    ProductManager productPageManager;

    @Reference
    IngredionAssetManager assetManager;

    @Reference
    SdsLocaleService sdsLocaleService;

    @Reference
    QueryBuilder queryBuilder;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && "ingredients".equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            String requestPath = req.getPathInfo();
            requestPath = requestPath.substring(0, requestPath.indexOf("."));
            if (null == req.getAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME)) {
                ResourceResolver resourceResolver = req.getResourceResolver();
                Locale locale = new Locale(requestPath, resourceResolver);
                req.setAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME, locale);
            }

            final Resource resource = req.getResource();
            PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
            Page currentPage = pageManager.getContainingPage(resource);
            java.util.Locale pageLang = new java.util.Locale("en-US");
            ResourceBundle resourceBundle = req.getResourceBundle(pageLang);
            I18n i18n = new I18n(resourceBundle);

            SearchRepository searchRepository = new SearchRepository();
            JsonObject ingredientListingJsonObject = searchRepository.GetIngredientListingItems(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, req, region);
            if (null != req.getParameter("returnTabCounts")) {
                String returnTabCountsParam = req.getParameter("returnTabCounts");
                Boolean returnTabCounts = BooleanUtils.toBoolean(returnTabCountsParam);
                if (returnTabCounts) {
                    JsonObject tabCountsJson = searchRepository.GetTabCounts(queryBuilder, regionPageService, req, region, currentPage);
                    ingredientListingJsonObject.add("tabCount", tabCountsJson);
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(ingredientListingJsonObject.toString());
        } catch (IOException e) {
            log.info("IOException" + e.getMessage());
        } catch (RepositoryException e) {
            log.info("RepositoryException" + e.getMessage());
        }
    }
}
