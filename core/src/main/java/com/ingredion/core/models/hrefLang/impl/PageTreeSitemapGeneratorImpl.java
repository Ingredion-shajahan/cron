package com.ingredion.aem.r2.core.models.hrefLang.impl;
import com.adobe.aem.wcm.seo.sitemap.PageTreeSitemapGenerator;
import com.day.cq.wcm.api.Page;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.sitemap.SitemapException;
import org.apache.sling.sitemap.builder.Sitemap;

import java.util.Locale;
import java.util.Map;


public class PageTreeSitemapGeneratorImpl implements PageTreeSitemapGenerator {
    public static final String ALTERNATE_LANGUAGE_LINKS_KEY = "alternativeLanguagePages";

    @Override
    public boolean shouldInclude(Resource resource) {
        return false;
    }

    @Override
    public boolean shouldFollow(Resource resource) {
        return false;
    }

    @Override
    public String getCanonicalUrl(Page page) {
        return null;
    }

    @Override
    public Map<Locale, String> getAlternateLanguageLinks(Page page) {
        return null;
    }

    @Override
    public boolean isPublished(Page page) {
        return false;
    }

    @Override
    public boolean isNoIndex(Page page) {
        return false;
    }

    @Override
    public boolean isRedirect(Page page) {
        return false;
    }

    @Override
    public boolean isProtected(Page page) {
        return false;
    }

    @Override
    public void generate(Resource resource, String s,Sitemap sitemap, Context context) throws SitemapException {

    }
}
