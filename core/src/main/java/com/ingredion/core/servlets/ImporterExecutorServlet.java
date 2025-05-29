package com.ingredion.core.servlets;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.executor.ImporterExecutorService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(
        service = Servlet.class,
        property = {
                "sling.servlet.resourceTypes=ingredion/components/importer/executor",
                "sling.servlet.methods=POST",
                "sling.servlet.extensions=json"
        }
)
public class ImporterExecutorServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(ImporterExecutorServlet.class);

    @Reference
    private transient ImporterExecutorService executorService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        log.info("Started import execution via ingredion/components/importer/executor");
        try {
            ImporterOptions options = ImporterOptions.fromRequest(request);
            log.debug("ImporterOptions: {}", options);
            executorService.runImport(options);
            response.setStatus(SlingHttpServletResponse.SC_OK);
            response.getWriter().write("{\"status\":\"success\"}");
            log.info("Import executed successfully for options: {}", options);
        } catch (Exception ex) {
            log.error("Failed to execute import", ex);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"" + ex.getMessage() + "\"}");
        }
    }
}
