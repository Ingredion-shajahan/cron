package com.ingredion.core.servlets;

import com.day.cq.wcm.api.NameConstants;
import com.ingredion.core.models.basePageProperties.impl.Locale;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.taxonomy.models.ProductContentFragment;
import com.ingredion.core.util.GlobalUtil;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.product.ProductPageManager;
import com.ingredion.core.services.taxonomy.models.ProductPage;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component(service = {Servlet.class},
        property = {
                "sling.servlet.paths=/bin/ingredion-com/typeaheadingredient",
                "sling.servlet.selectors=" +IngredionConstants.INGREDIENT_SEARCH_TYPEAHEAD_SELECTOR,
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION,
                "sling.servlet.methods=" + HttpConstants.METHOD_GET
        }
)
@ServiceDescription("Ingredion Search Typeahead")
public class IngredientSearchTypeaheadServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(IngredientSearchTypeaheadServlet.class);


    @Reference
    RegionPageService regionPageService;

    @Reference
    ProductManager productPageManager;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {

        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            List<ProductContentFragment> results = new ArrayList<>();
            final Resource resource = req.getResource();

            if (selectors.length == 2 && IngredionConstants.INGREDIENT_SEARCH_TYPEAHEAD_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }
            results = productPageManager.getProductPages(region);

            Collections.sort(results, (p1, p2) -> p1.getProduct().getTitle().compareTo(p2.getProduct().getTitle()));
            JSONArray productDetailsJsonArray = new JSONArray();
            for (ProductContentFragment  productPage : results) {
                JSONObject productDetailsJson = new JSONObject();
                productDetailsJson.put("path", productPage.getCfResource().getPath());
                productDetailsJson.put("name", productPage.getProduct().getTitle());
                productDetailsJson.put("id", productPage.getProduct().getId());
                productDetailsJson.put("href", "");
                productDetailsJsonArray.put(productDetailsJson);
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(productDetailsJsonArray.toString());
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        } catch (JSONException e) {
            log.error(e.getMessage(), e);
        }
    }
}