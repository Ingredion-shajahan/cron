package com.ingredion.core.servlets;

import com.day.cq.i18n.I18n;
import com.day.cq.search.QueryBuilder;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.google.gson.JsonObject;
import com.ingredion.core.helpers.SearchRepository;
import com.ingredion.core.models.basePageProperties.impl.Locale;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.util.IngredionConstants;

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
        property = {Constants.SERVICE_DESCRIPTION + "= Search Listing",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.selectors=" + IngredionConstants.TECH_AND_SDS_DOC_SEARCH_SELECTOR,
                "sling.servlet.paths=" + "/bin/ingredion-com/tech-documents",
                "sling.servlet.extensions=" + IngredionConstants.JSON_EXTENSION}

)
public class SearchListingTechnicalAndSdsDocumentsServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;
    private final Logger log = LoggerFactory.getLogger(SearchListingTechnicalAndSdsDocumentsServlet.class);

    @Reference
    QueryBuilder queryBuilder;

    @Reference
    RegionPageService regionPageService;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) {
        try {
            String[] selectors = req.getRequestPathInfo().getSelectors();
            Region region = null;
            if (selectors.length == 2 && IngredionConstants.TECH_AND_SDS_DOC_SEARCH_SELECTOR.equals(selectors[1])) {
                String regionName = selectors[0];
                region = new Region(regionName,regionName,regionName);
            }

            SearchRepository searchRepository = new SearchRepository();

            JsonObject searchListingJsonObject = searchRepository.GetSearchListingItemsByTechAndSdsDocuments(queryBuilder, regionPageService, req, region);
            if (null != req.getParameter("returnTabCounts")) {
                String returnTabCountsParam = req.getParameter("returnTabCounts");
                Boolean returnTabCounts = BooleanUtils.toBoolean(returnTabCountsParam);
                if (returnTabCounts) {
                    JsonObject tabCountsJson = searchRepository.GetTabCounts(queryBuilder, regionPageService, req, region);
                    searchListingJsonObject.add("tabCount", tabCountsJson);
                }
            }
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.getWriter().write(searchListingJsonObject.toString());
        } catch (IOException e) {
            log.info("IOException" + e.getMessage());
        } catch (RepositoryException e) {
            log.info("RepositoryException" + e.getMessage());
        }
    }

}
