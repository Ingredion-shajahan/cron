package com.ingredion.core.models.basePageProperties.impl;

import com.drew.lang.annotations.NotNull;
import com.ingredion.core.models.hrefLang.AlternateLanguageLinkModel;
import com.day.cq.commons.Externalizer;
import com.day.cq.wcm.api.Page;
import com.ingredion.core.models.basePageProperties.BasePageProperties;
import com.ingredion.core.services.config.AdobeLaunchCodeServiceConfig;
import com.ingredion.core.services.config.AdobeLaunchCodeServiceKerrConfig;
import com.ingredion.core.util.IngredionConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ScriptVariable;
import org.apache.sling.models.annotations.injectorspecific.Self;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Model class for Base Page Properties.
 */
@Model(
        adaptables = { Resource.class, SlingHttpServletRequest.class},
        adapters = {BasePageProperties.class},
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class BasePagePropertiesImpl implements BasePageProperties {
    private static final Logger log = LoggerFactory.getLogger(BasePageProperties.class);

    @ScriptVariable
    private Page currentPage;
    @Inject
    private SlingHttpServletRequest request;
    @SlingObject
    private ResourceResolver resourceResolver;

    @Inject
    @Self
    private AlternateLanguageLinkModel alternateLanguageLink;

    Externalizer externalizer;

    private String adobeLaunchCodeUrl;
    private String adobeLaunchCodeKerrUrl;
    private PageProps pageProps;
    private ProductProps productProps;
    private String canonicalURL;
    private String canonicalHrefLang;
    private Map<Locale,String> alternateLanguageLinks;

    @OSGiService
    private AdobeLaunchCodeServiceConfig adobeLaunchCodeServiceConfig;

    @OSGiService
    private AdobeLaunchCodeServiceKerrConfig adobeLaunchCodeServiceKerrConfig;

    /**
     * Init method where the Adobe Launch Code Url is grabbed from the Launch Code Service Configuration.
     *
     */
    @PostConstruct
    protected void init() {
        if(adobeLaunchCodeServiceConfig!=null) {
            this.adobeLaunchCodeUrl = adobeLaunchCodeServiceConfig.getAdobeLaunchCodeUrl();
        }
        if(adobeLaunchCodeServiceKerrConfig!=null) {
            this.adobeLaunchCodeKerrUrl = adobeLaunchCodeServiceKerrConfig.getAdobeLaunchCodeUrl();
        }
        if(currentPage.getPath().contains("content")) {
            pageProps = new PageProps(currentPage, request, resourceResolver);
        }
        if (currentPage.getProperties().get("cq:template").toString().equalsIgnoreCase(IngredionConstants.TEMPLATE_INGREDIENT_DETAIL)) {
            productProps = new ProductProps(currentPage);
        }
        externalizer = resourceResolver.adaptTo(Externalizer.class);
    }

    /**
     * Getter method for the Adobe Launch Code Url.
     * @return the Adobe Launch Code Url
     */

    @Override
    public @NotNull Map<String, String> getAlternateLanguageLinks() {
        Map<Locale, String> initialHref = alternateLanguageLink.getAlternateLanguageLinks();
        Map<String, String> alternateLinks = new LinkedHashMap<>();

        for (Map.Entry<Locale, String> entry : initialHref.entrySet()) {
            String link = entry.getValue();
            String pattern = "/[a-z]{2}-[a-z]{2}";
            Pattern regex = Pattern.compile(pattern);
            Matcher matcher = regex.matcher(link);
            String href = externalizer.externalLink(resourceResolver, Externalizer.LOCAL, link);

            if(matcher.find()) {
                String region = matcher.group();
                switch (region) {
                    case "/en-us":
                        alternateLinks.put("x-default", href);
                        alternateLinks.put("en-us", href);
                        break;
                    case "/es-mx":
                        alternateLinks.put("es-mx", href);
                        break;
                    case "/pt-br":
                        alternateLinks.put("pt-br", href);
                        break;
                    case "/es-co":
                        alternateLinks.put("es-co", href);
                        alternateLinks.put("es-pe", href);
                        break;
                    case "/es-ar":
                        alternateLinks.put("es-ar", href);
                        break;
                    case "/en-uk":
                        alternateLinks.put("en-gb", href);
                        break;
                    case "/en-sg":
                        alternateLinks.put("en-sg", href);
                        break;
                    case "/ko-kr":
                        alternateLinks.put("ko-kr", href);
                        break;
                    case "/ja-jp":
                        alternateLinks.put("ja-jp", href);
                        break;
                    case "/sc-cn":
                        alternateLinks.put("zh-cn", href);
                        break;
                    case "/en-au":
                        alternateLinks.put("en-au", href);
                        alternateLinks.put("en-nz", href);
                        break;
                    default:  //do nothing;
                        break;
                }
            }
        }
        return alternateLinks;
    }

    @Override
    public String getAdobeLaunchCodeUrl() {
       return this.adobeLaunchCodeUrl;
    }
    @Override
    public String getAdobeLaunchCodeKerrUrl() {
        return this.adobeLaunchCodeKerrUrl;
    }

    /**
     * Getter method for the PageProps
     * @return the properties for this page to be used in analytics
     */
    @Override
    public PageProps getPageProps() {
        return pageProps;
    }

    /**
     * Getter method for the ProductProps
     * @return the properties for the product on the page to be used in analytics
     */
    @Override
    public ProductProps getProductProps() {
        return productProps;
    }

    @Override
    public String getCanonicalURL() {
        return externalizer.externalLink(resourceResolver, Externalizer.LOCAL, currentPage.getPath()) + ".html";
    }

    @Override
    public String getCanonicalHrefLang() {
        return pageProps.getPageLanguage().concat("-").concat(pageProps.getLocale().getCountry());
    }
    @Override
    public String getPageLanguage() {
        return pageProps.getPageLanguage();
    }
    @Override
    public String getPageLevel2() {
        return pageProps.getPageLevel2();
    }
}

