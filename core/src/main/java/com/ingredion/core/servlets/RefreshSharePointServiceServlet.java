package com.ingredion.core.servlets;

import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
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
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

@Component(
        service = Servlet.class,
        property = {
                ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + RefreshSharePointServiceServlet.PATH,
                ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
                ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION
        }
)
public class RefreshSharePointServiceServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(RefreshSharePointServiceServlet.class);
    public static final String PATH ="/bin/refresh/sharepoint";

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        try {

            String region = Objects.requireNonNull(request.getParameter("region"));
            String title = Objects.requireNonNull(request.getParameter("title"));

            for (IngredionSharePointService sharePointService : sharePointServices) {
                Set<String> titlelist = sharePointService.sharepointTitle();
                if (sharePointService.getRegion().getName().equalsIgnoreCase(Objects.requireNonNull(region))) {
                    if(title != null && titlelist.contains(title)) {
                        sharePointService.refreshCache(title);
                        break;
                    }else {
                        sharePointService.refreshCache();
                    }
                }
            }
            response.setStatus(SlingHttpServletResponse.SC_OK);
            response.getWriter().write("{\"status\":\"success\"}");
        } catch (Exception e) {
            log.error("Failed to execute import", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
