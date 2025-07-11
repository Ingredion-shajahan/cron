package com.ingredion.core.servlets;

import com.day.cq.search.QueryBuilder;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.services.taxonomy.models.ProductSummary;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component(service = {Servlet.class},
        property = {
                Constants.SERVICE_DESCRIPTION + "=Ingredion Search Typeahead",
                ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + IngredientSearchTypeaheadServlet.PATH,
                ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL + IngredionConstants.INGREDIENT_SEARCH_TYPEAHEAD_SELECTOR,
                ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION,
                ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET
        }
)
public class IngredientSearchTypeaheadServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(IngredientSearchTypeaheadServlet.class);
    public static final String PATH = "/bin/ingredion-com/typeaheadingredient";
    @Reference
    ProductManager productPageManager;

    @Reference
    QueryBuilder queryBuilder;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {

        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && IngredionConstants.INGREDIENT_SEARCH_TYPEAHEAD_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            List<ProductSummary> results = productPageManager.getProducts(region.getName(), "", queryBuilder, req );

            results.sort(Comparator.comparing(p -> p.getName()));
            JSONArray productDetailsJsonArray = new JSONArray();
            for (ProductSummary  productPage : results) {
                JSONObject productDetailsJson = new JSONObject();
                productDetailsJson.put("path", productPage.getCfPath());
                productDetailsJson.put("name", productPage.getName());
                productDetailsJson.put("id", productPage.getId());
                productDetailsJson.put("href", "");
                productDetailsJsonArray.put(productDetailsJson);
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(productDetailsJsonArray.toString());
        } catch (IOException | JSONException e) {
            log.error(e.getMessage(), e);
        }
    }
}