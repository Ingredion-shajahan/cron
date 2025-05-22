package com.ingredion.core.services.taxonomy.services.interceptors;

import com.ingredion.core.services.sharepoint.SPOnline;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;

import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class SharepointHeaderInterceptor implements HttpRequestInterceptor {
    private static final String DEFAULT_SHAREPOINT_USERNAME = "Sa_o365_mig_03@ingredion.onmicrosoft.com";
    private static final Logger LOG = LoggerFactory.getLogger(SharepointHeaderInterceptor.class);

    private static final String DEFAULT_SHAREPOINT_PASSWORD = "Ingredion2018";

    private static final String SP_DOMAIN = "ingredion";
    private final String username;
    private final String password;
    private final String domain;

public SharepointHeaderInterceptor(String username, String password, String domain) {
    this.username = DEFAULT_SHAREPOINT_USERNAME;
    this.password = DEFAULT_SHAREPOINT_PASSWORD;
    this.domain = domain;
}

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        Pair<String, String> token = SPOnline.login(
                DEFAULT_SHAREPOINT_USERNAME, DEFAULT_SHAREPOINT_PASSWORD, SP_DOMAIN
        );
        request.addHeader("Cookie", token.getLeft() + ";" + token.getRight());
        LOG.info("TOKEN left {} RIGHT {} ",token.getLeft(),token.getRight());
    }
}
