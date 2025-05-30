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
        Object startObj = context.getAttribute("requestStart");
        long elapsed = 0;
        if (startObj != null) {
            long start = (long) startObj;
            elapsed = System.currentTimeMillis() - start;
        }
        LOG.debug("Response status: {}, elapsed ms: {}", response.getStatusLine(), elapsed);
    }
}
