package com.ingredion.core.services.taxonomy.services.interceptors;

import com.ingredion.core.services.sharepoint.SPOnline;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;

import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;
import java.io.IOException;

public class SharepointHeaderInterceptor implements HttpRequestInterceptor {
    private static final String DEFAULT_SHAREPOINT_USERNAME = "Sa_o365_mig_03@ingredion.onmicrosoft.com";

    private static final String DEFAULT_SHAREPOINT_PASSWORD = "Ingredion2018";

    private static final String SP_DOMAIN = "ingredion";
    private final String username;
    private final String password;
    private final String domain;

/*public static HttpRequest.Builder addSharepointHeaders(HttpRequest.Builder builder) throws IOException {
        Pair<String, String> token = SPOnline.login(
                DEFAULT_SHAREPOINT_USERNAME, DEFAULT_SHAREPOINT_PASSWORD, SP_DOMAIN
        );

        // Add the SharePoint auth cookies to the request
        builder.header("Cookie", token.getLeft() + ";" + token.getRight());

        // builder.header("Accept", "application/json;odata=verbose");

        return builder;
    }*/
public SharepointHeaderInterceptor(String username, String password, String domain) {
    this.username = username;
    this.password = password;
    this.domain = domain;
}

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        Pair<String, String> token = SPOnline.login(username, password, domain);
        request.addHeader("Cookie", token.getLeft() + ";" + token.getRight());
    }
}
