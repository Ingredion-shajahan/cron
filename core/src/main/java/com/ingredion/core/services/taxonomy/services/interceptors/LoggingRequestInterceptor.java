package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;


public class LoggingRequestInterceptor implements HttpRequestInterceptor {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger("LOG");

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        long start = System.currentTimeMillis();
        context.setAttribute("requestStart", start);
    }
}
