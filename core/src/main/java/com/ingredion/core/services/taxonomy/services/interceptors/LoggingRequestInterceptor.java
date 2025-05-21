package com.ingredion.core.services.taxonomy.services.interceptors;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.TimeUnit;

public class LoggingRequestInterceptor {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger("LOG");

    // A utility method for logging request/response time
    public static <T> HttpResponse<T> sendWithLogging(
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
    }
}
