package com.ingredion.core.services.taxonomy.services.interceptors;

import com.ingredion.core.services.sharepoint.SPOnline;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;

import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class SharepointHeaderInterceptor implements HttpRequestInterceptor {
    private static final Logger LOG = LoggerFactory.getLogger(SharepointHeaderInterceptor.class);

    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private final String resource;

    public SharepointHeaderInterceptor(String tokenUrl, String clientId, String clientSecret, String resource) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.resource = resource;
    }

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
    	LOG.info("Inside SharePoint Header Interceptor");
    	String token = SPOnline.modernTokenGeneration(tokenUrl, clientId, clientSecret, resource);
        LOG.info("-- access token returned is: {}", token);

        if (token != null && !token.isEmpty()) {
            request.addHeader("Authorization", "Bearer " + token);
        } else {
            LOG.error("Failed to retrieve access token from SPOnline.modernTokenGeneration");
            throw new HttpException("Access token is null or empty");
        }
    }
}