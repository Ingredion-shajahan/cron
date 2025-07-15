package com.ingredion.core.servlets;

import com.ingredion.core.util.IngredionConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.message.BasicHttpRequest;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.distribution.*;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.io.PrintWriter;

@Component(
        name = "Experience AEM Invalidate Cache Servlet",
        immediate = true,
        service = Servlet.class,
        property = {
                ServletResolverConstants.SLING_SERVLET_METHODS + IngredionConstants.EQUAL + HttpConstants.METHOD_GET,
                ServletResolverConstants.SLING_SERVLET_PATHS + IngredionConstants.EQUAL + InvalidateCacheServlet.PATH,

        }
)
public class InvalidateCacheServlet extends SlingSafeMethodsServlet {
    private static final Logger LOGGER = LoggerFactory.getLogger(InvalidateCacheServlet.class);

    public static final String PATH = "/bin/ingredion-com/cache/invalidate";
    private static final String PUBLISH_AGENT = "publish";
    @Reference
    private transient Distributor distributor;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        try{
            String path = request.getParameter("path");
            String type = request.getParameter("type");

            if(StringUtils.isEmpty(type)){
                type = "BOTH";
            }

            PrintWriter writer = response.getWriter();

            if(StringUtils.isEmpty(path)){
                writer.println("---->Empty Path, nothing to invalidate");
                return;
            }

            ResourceResolver resolver = request.getResourceResolver();

            if("DISPATCHER".equals(type)){
                writer.println("---->DISPATCHER CLEAR CACHE VIA SERVLET : " + path + "\n");
                clearDispatcherCache(resolver, path, writer);
            }else if("CDN".equals(type)){
                writer.println("---->CDN CLEAR CACHE VIA SERVLET : " + path + "\n");
                clearCDNCache(path, writer, request);
            }else{
                LOGGER.debug("---->DISPATCHER AND CDN CLEAR CACHE VIA SERVLET : {}", path);
                clearDispatcherCache(resolver, path, writer);
                clearCDNCache(path, writer, request) ;
            }
        }catch(IOException e){
            throw new ServletException("Error", e);
        }
    }

    private void clearDispatcherCache(ResourceResolver resolver, String path, PrintWriter writer ){
        DistributionRequest distributionRequest = new SimpleDistributionRequest(DistributionRequestType.INVALIDATE, false, path);

        DistributionResponse dResponse = distributor.distribute(PUBLISH_AGENT, resolver, distributionRequest);

        if(!dResponse.isSuccessful()){
            writer.println("Error Dispatcher Clear : " + dResponse.getDistributionInfo().getId() + " - " + dResponse.getMessage());
        }else{
            writer.println("Success Dispatcher Cache cleared successfully for - " + path + ", " + dResponse.getMessage());
        }
    }

    private void clearCDNCache(String path, PrintWriter writer, SlingHttpServletRequest request ) throws IOException {
        String CDN_PUBLISH_HOST = request.getParameter("publishHost");
        String PURGE_KEY = request.getParameter("purgeKey");
        String METHOD_PURGE = "PURGE";

        int timeout = 120;
        RequestConfig config = RequestConfig.custom()
                .setConnectTimeout(timeout * 1000)
                .setConnectionRequestTimeout(timeout * 1000)
                .setSocketTimeout(timeout * 1000).build();
        CloseableHttpClient httpclient =
                HttpClientBuilder.create().setDefaultRequestConfig(config).build();

        HttpHost host = new HttpHost(CDN_PUBLISH_HOST,443,"https");

        BasicHttpRequest purgeRequest = new BasicHttpRequest(METHOD_PURGE, path);
        purgeRequest.addHeader("x-aem-purge-key", PURGE_KEY);

        HttpResponse cdnResponse = httpclient.execute(host, purgeRequest);
        writer.println("Success : " + cdnResponse.getStatusLine());
    }
}