package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpResponse;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;

public class LoggingResponseInterceptor implements HttpResponseInterceptor {
    @Override
    public void process(HttpResponse response, HttpContext context) throws HttpException, IOException {
        long start = (long) context.getAttribute("requestStart");
        long elapsed = System.currentTimeMillis() - start;
        //System.out.println("Response status: " + response.getStatusLine() + ", elapsed ms: " + elapsed);
    }
}