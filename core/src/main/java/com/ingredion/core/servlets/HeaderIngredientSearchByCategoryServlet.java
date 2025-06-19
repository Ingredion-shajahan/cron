package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchHelper;
import com.ingredion.core.models.basePageProperties.impl.Locale;
import com.ingredion.core.services.region.RegionPageService;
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

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.ResourceBundle;

@Component(service = Servlet.class,
        property = {Constants.SERVICE_DESCRIPTION + "=Ingredion Search By Category",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.selectors=" + IngredionConstants.SEARCH_SELECTOR,
                "sling.servlet.resourceTypes=" + "ingredion-com/components/content/headerReference",
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION}

)
public class HeaderIngredientSearchByCategoryServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;

    @Reference
    RegionPageService regionPageService;

    @Reference
    TaxonomyManager taxonomyManager;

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

            Region region = regionPageService.getRegion(req);
            Gson gson = new Gson();
            JsonObject jsonObject = new JsonObject();
            PageManager pageManager = req.getResource().getResourceResolver().adaptTo(PageManager.class);
            Page currentPage = pageManager.getContainingPage(req.getResource());
            java.util.Locale pageLang = currentPage.getLanguage(false);
            ResourceBundle resourceBundle = req.getResourceBundle(pageLang);
            I18n i18n = new I18n(resourceBundle);

            SearchHelper searchHelper = new SearchHelper();
            jsonObject.add("textDictionary", gson.toJsonTree(searchHelper.ingredientCategoryDictionary(i18n)));
            jsonObject.add("applications", gson.toJsonTree(searchHelper.getApplications(region, taxonomyManager)));
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(jsonObject.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
