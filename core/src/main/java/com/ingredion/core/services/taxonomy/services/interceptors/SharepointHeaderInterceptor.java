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

    private final String tokenUrl = "https://accounts.accesscontrol.windows.net/8d88c9c2-2058-486d-9cd4-2fc9010326bc/tokens/OAuth/2";
    private final String clientId = "6d77bf06-a0a7-4a0c-883f-84b7e4281fc2@8d88c9c2-2058-486d-9cd4-2fc9010326bc";
    private final String clientSecret = "5OE8Q~uLOOsjgXFv.XoecsB-ngLdgIwts9OflcLw";
    private final String resource = "00000003-0000-0ff1-ce00-000000000000/ingredion.sharepoint.com@8d88c9c2-2058-486d-9cd4-2fc9010326bc";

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
        String bearerToken = SPOnline.oauthLogin(
                tokenUrl, clientId, clientSecret, resource
        );
        LOG.info("-- access token returned is is: {}", bearerToken);
        //request.addHeader("Cookie", token.getLeft() + ";" + token.getRight());
        request.addHeader("Authorization", "Bearer " + bearerToken);
        // LOG.info("TOKEN left {} RIGHT {} ",token.getLeft(),token.getRight());
    }
}
