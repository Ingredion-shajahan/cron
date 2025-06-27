package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchRepository;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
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
import java.util.Locale;
import java.util.ResourceBundle;

@Component(service = Servlet.class,
        property = {Constants.SERVICE_DESCRIPTION + "=Resource Listing",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.selectors=" + IngredionConstants.CONTENT_SEARCH_SELECTOR,
                "sling.servlet.resourceTypes=" + IngredionConstants.RESOURCE_TYPE_SEARCH_RESULTS,
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION}

)
public class SearchListingContentServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(SearchListingContentServlet.class);

    @Reference
    QueryBuilder queryBuilder;

    @Reference
    RegionPageService regionPageService;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            final Resource resource = req.getResource();
            PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
            Page currentPage = pageManager.getContainingPage(resource);
            Locale pageLang = currentPage.getLanguage(false);
            ResourceBundle resourceBundle = req.getResourceBundle(pageLang);
            I18n i18n = new I18n(resourceBundle);
Region region = null;
            SearchRepository searchRepository = new SearchRepository();
            JsonObject resourceListingJsonObject = searchRepository.GetSearchListingByContentAndResource(queryBuilder, req, i18n, currentPage);
            if (null != req.getParameter("returnTabCounts")) {
                String returnTabCountsParam = req.getParameter("returnTabCounts");
                Boolean returnTabCounts = BooleanUtils.toBoolean(returnTabCountsParam);
                if (returnTabCounts) {
                    JsonObject tabCountsJson = searchRepository.GetTabCounts(queryBuilder, regionPageService, req, region, currentPage);
                    resourceListingJsonObject.add("tabCount", tabCountsJson);
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(resourceListingJsonObject.toString());
        } catch (IOException e) {
            log.info("IOException" + e.getMessage());
        } catch (RepositoryException e) {
            log.info("RepositoryException" + e.getMessage());
        }
    }
}
