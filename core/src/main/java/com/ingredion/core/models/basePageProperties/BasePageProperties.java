package com.ingredion.core.models.basePageProperties;

import com.ingredion.core.models.basePageProperties.impl.PageProps;
import com.ingredion.core.models.basePageProperties.impl.ProductProps;

import java.util.Map;

/**
 * Model interface for Base Page Properties.
 */
public interface BasePageProperties {
    String getAdobeLaunchCodeUrl();
    String getAdobeLaunchCodeKerrUrl();
    PageProps getPageProps();
    ProductProps getProductProps();
    String getCanonicalURL();
    String getCanonicalHrefLang();
    String getPageLanguage();
    Map<String, String> getAlternateLanguageLinks();
    String getPageLevel2();
}
