package com.ingredion.core.models.hrefLang;


import java.util.Locale;
import java.util.Map;

public interface AlternateLanguageLinkModel {


    String getPath();

    String getURL();

    String getTitle();

    Map<String, String> getAttributes();

    Map<Locale, String> getAlternateLanguageLinks();

}
