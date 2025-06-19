package com.ingredion.core.models.hrefLang.impl;


import com.adobe.aem.wcm.seo.sitemap.PageTreeSitemapGenerator;
import com.day.cq.wcm.api.Page;
import com.drew.lang.annotations.NotNull;
import com.ingredion.core.models.hrefLang.AlternateLanguageLinkModel;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.Self;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Model(
        adaptables = SlingHttpServletRequest.class,
        adapters = AlternateLanguageLinkModel.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)

public class AlternateLanguageLinkModelImpl implements AlternateLanguageLinkModel {

    private final Logger log = LoggerFactory.getLogger(AlternateLanguageLinkModelImpl.class);

    @OSGiService
    private PageTreeSitemapGenerator pageTreeSitemapGenerator;

    @ScriptVariable

    private Page currentPage;

    @Self
    private SlingHttpServletRequest request;

    /**
     * Gets the map of languages and externalized urls using SEO Tags services
     *
     * @return map or empty map
     */

    @Override
    public @NotNull Map<Locale, String> getAlternateLanguageLinks() {

        Map<Locale, String> map = Collections.emptyMap();
            if (Objects.nonNull(this.currentPage) && Objects.nonNull(this.pageTreeSitemapGenerator)) {
                // Get the alternate language links using the pageTreeSitemapGenerator
                map = this.pageTreeSitemapGenerator.getAlternateLanguageLinks(this.currentPage);
        }
        return map;
    }

    @Override
    public String getPath() {
        return null;
    }

    @Override
    public String getURL() {
        return null;
    }

    @Override
    public String getTitle() {
        return null;
    }

    @Override
    public Map<String, String> getAttributes() {
        return null;
    }

}

