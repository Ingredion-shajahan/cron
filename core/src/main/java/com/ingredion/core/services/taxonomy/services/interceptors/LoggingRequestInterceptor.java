package com.ingredion.core.services.taxonomy.services.interceptors;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;


public class LoggingRequestInterceptor implements HttpRequestInterceptor {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger("LOG");

    // A utility method for logging request/response time
   /* public static <T> HttpResponse<T> sendWithLogging(
            HttpClient client, HttpRequest request, HttpResponse.BodyHandler<T> bodyHandler) throws Exception {
        long start = System.nanoTime();

        HttpResponse<T> response = client.send(request, bodyHandler);

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        LOG.info(String.format(
                "request URI = %s, method = %s, response time = %dms",
                request.uri(),
                request.method(),
                elapsedMs
        ));

        return response;
    }*/
    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        long start = System.currentTimeMillis();
        // Call the rest of the request in your own code (logging middleware)
        context.setAttribute("requestStart", start);
    }
}
