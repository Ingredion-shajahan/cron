package com.ingredion.core.services.taxonomy.services.interceptors;

import com.ingredion.core.services.sharepoint.SPOnline;
import org.apache.commons.lang3.tuple.Pair;

import java.io.IOException;
import java.net.http.HttpRequest;

public class SharepointHeaderInterceptor {
    private static final String DEFAULT_SHAREPOINT_USERNAME = "Sa_o365_mig_03@ingredion.onmicrosoft.com";

    private static final String DEFAULT_SHAREPOINT_PASSWORD = "Ingredion2018";

    private static final String SP_DOMAIN = "ingredion";

    public static HttpRequest.Builder addSharepointHeaders(HttpRequest.Builder builder) throws IOException {
        Pair<String, String> token = SPOnline.login(
                DEFAULT_SHAREPOINT_USERNAME, DEFAULT_SHAREPOINT_PASSWORD, SP_DOMAIN
        );

        // Add the SharePoint auth cookies to the request
        builder.header("Cookie", token.getLeft() + ";" + token.getRight());

        // builder.header("Accept", "application/json;odata=verbose");

        return builder;
    }
}
