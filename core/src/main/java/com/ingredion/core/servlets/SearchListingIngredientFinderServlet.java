package com.ingredion.core.servlets;

import com.day.cq.search.QueryBuilder;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchRepository;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class,
        property = {Constants.SERVICE_DESCRIPTION + "=Ingredient Search Listing",
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
            ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL + IngredionConstants.INGREDIENT_SEARCH_SELECTOR,
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + SearchListingIngredientFinderServlet.PATH,
            ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION
        }

)
public class SearchListingIngredientFinderServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(SearchListingIngredientFinderServlet.class);
    public static final String PATH = "/bin/ingredion-com/searchResults";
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
            if (selectors.length == 2 && IngredionConstants.INGREDIENT_SEARCH_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            SearchRepository searchRepository = new SearchRepository();
            JsonObject ingredientListingJsonObject = searchRepository.GetIngredientListingItems(queryBuilder, productPageManager, assetManager, sdsLocaleService, req, region);
            if (null != req.getParameter("returnTabCounts")) {
                String returnTabCountsParam = req.getParameter("returnTabCounts");
                Boolean returnTabCounts = BooleanUtils.toBoolean(returnTabCountsParam);
                if (returnTabCounts) {
                    JsonObject tabCountsJson = searchRepository.GetTabCounts(queryBuilder, req, region);
                    ingredientListingJsonObject.add("tabCount", tabCountsJson);
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(ingredientListingJsonObject.toString());
        } catch (IOException | RepositoryException e) {
            log.error("Exception {}", e.getMessage());
        }
    }
}
