package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpResponse;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class LoggingResponseInterceptor implements HttpResponseInterceptor {
    private static final Logger LOG = LoggerFactory.getLogger(LoggingResponseInterceptor.class);
    
    @Override
    public void process(HttpResponse response, HttpContext context) throws HttpException, IOException {
        long start = (long) context.getAttribute("requestStart");
        long elapsed = System.currentTimeMillis() - start;
        LOG.debug("Response status: {}, elapsed ms: {}", response.getStatusLine(), elapsed);
    }
}
