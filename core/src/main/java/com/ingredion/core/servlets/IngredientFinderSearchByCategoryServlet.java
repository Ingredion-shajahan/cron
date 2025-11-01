package com.ingredion.core.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchHelper;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@Component(
        service = Servlet.class,
        property = {
            Constants.SERVICE_DESCRIPTION + "=Ingredion Search By Category",
            ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
            ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + IngredientFinderSearchByCategoryServlet.PATH,
            ServletResolverConstants.SLING_SERVLET_SELECTORS + IngredionConstants.EQUAL + IngredionConstants.SEARCH_CAT_SELECTOR,
            ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION
        }
)
public class IngredientFinderSearchByCategoryServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger log = LoggerFactory.getLogger(IngredientFinderSearchByCategoryServlet.class);
    public static final String PATH = "/bin/ingredion-com/ingredient-finder/ingredientfinder";
    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    @Reference
    private transient ProductManager productPageManager;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && IngredionConstants.SEARCH_CAT_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }            Gson gson = new Gson();
            JsonObject jsonObject = new JsonObject();

            for (IngredionSharePointService sharePointService : sharePointServices) {
                if (sharePointService.getRegion().getName().equalsIgnoreCase(Objects.requireNonNull(region).getName())) {
                    SearchHelper searchHelper = new SearchHelper();
                    jsonObject.add("applications", gson.toJsonTree(searchHelper.getApplications(region, productPageManager)));
                    break;
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(jsonObject.toString());
        } catch (IOException e) {
            log.error("exception {}", e.getMessage());
        }

    }
 
}
