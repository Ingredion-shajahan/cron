package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchHelper;
import com.ingredion.core.models.basePageProperties.impl.Locale;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.services.TaxonomyManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CopyOnWriteArrayList;

@Component(
        service = Servlet.class,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Ingredion Search By Category",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.paths=/bin/ingredion-com/headeringredient/header",
                "sling.servlet.selectors=" + IngredionConstants.SEARCH_SELECTOR,
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION
        }
)
public class HeaderIngredientSearchByCategoryServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            String requestPath = req.getPathInfo();
            requestPath = requestPath.substring(0, requestPath.indexOf("."));
            if (null == req.getAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME)) {
                ResourceResolver resourceResolver = req.getResourceResolver();
                Locale locale = new Locale(requestPath, resourceResolver);
                req.setAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME, locale);
            }
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && "search".equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }            Gson gson = new Gson();
            JsonObject jsonObject = new JsonObject();

            for (IngredionSharePointService sharePointService : sharePointServices) {
                if (sharePointService.getRegion().getName().equalsIgnoreCase(region.getName())) {
                    SearchHelper searchHelper = new SearchHelper();
                    jsonObject.add("applications", gson.toJsonTree(searchHelper.getApplications(region, sharePointService)));
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(jsonObject.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
