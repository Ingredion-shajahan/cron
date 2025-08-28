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
    private static final Logger LOG = LoggerFactory.getLogger(SharepointHeaderInterceptor.class);
    private final String username;
    private final String password;
    private final String domain;

public SharepointHeaderInterceptor(String username, String password, String domain) {
    this.username = username;
    this.password = password;
    this.domain = domain;
}

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        Pair<String, String> token = SPOnline.login(
                username, password, domain
        );
        request.addHeader("Cookie", token.getLeft() + ";" + token.getRight());
        LOG.info("************ TOKEN left {} RIGHT {} **************",token.getLeft(),token.getRight());
    }
}
