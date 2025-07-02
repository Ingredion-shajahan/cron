package com.ingredion.core.servlets;

import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.executor.ImporterExecutorService;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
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
                ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + ImporterExecutorServlet.PATH,
                ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
                ServletResolverConstants.SLING_SERVLET_EXTENSIONS + IngredionConstants.EQUAL + IngredionConstants.JSON_EXTENSION
        }
)
public class ImporterExecutorServlet extends SlingAllMethodsServlet {

    private static final Logger log = LoggerFactory.getLogger(ImporterExecutorServlet.class);
    public static final String PATH ="/bin/importer/executor";
    @Reference
    private transient ImporterExecutorService executorService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        log.info("Started import execution via ingredion/components/importer/executor");
        try {
            ImporterOptions options = ImporterOptions.fromRequest(request);
            log.debug("ImporterOptions: {}", options);
            executorService.runImport(options);
            response.setStatus(SlingHttpServletResponse.SC_OK);
            response.getWriter().write("{\"status\":\"success\"}");
            log.info("Import executed successfully for options: {}", options);
        } catch (IOException e) {
            log.error("I/O error executing import", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"I/O error: " + e.getMessage() + "\"}");
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument error executing import", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"Invalid argument: " + e.getMessage() + "\"}");
        } catch (RuntimeException e) {
            log.error("Runtime error executing import", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"Runtime error: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            log.error("Failed to execute import", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
