package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchRepository;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.ProductPage;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

@Component(service = Servlet.class,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Ingredient Search Listing",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.paths=" + "/bin/ingredion-com/ingredient-finder",
                "sling.servlet.selectors=" + IngredionConstants.SEARCH_SELECTOR,
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION
        }
)
public class IngredientListingServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(IngredientListingServlet.class);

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
            if (selectors.length == 2 && IngredionConstants.SEARCH_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            List<ProductPage> results = new ArrayList<>();
            JsonObject ingredientListingJsonObject = new JsonObject();
            SearchRepository searchRepository = new SearchRepository();
            ingredientListingJsonObject = searchRepository.GetIngredientListingItems(queryBuilder, regionPageService, productPageManager, assetManager, sdsLocaleService, req,  true,region);
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(ingredientListingJsonObject.toString());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (RepositoryException e) {
            e.printStackTrace();
        }

    }


}
