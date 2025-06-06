package com.ingredion.core.services.sds.models;
import javax.jcr.Node;
import javax.jcr.RepositoryException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SdsLocale {
    private static final Logger LOG = LoggerFactory.getLogger(SdsLocale.class);

    private final String region;
    private final String language;
    private final String languageCode;

    public SdsLocale(String region, String language, String languageCode) {
        this.region = region;
        this.language = language;
        this.languageCode = languageCode;
    }

    public static SdsLocale fromNode(Node node) {
        try {
            String region = node.getProperty("region").getString();
            String language = node.getProperty("language").getString();
            String languageCode = node.hasProperty("languageCode") ? node.getProperty("languageCode").getString() : "";
            return new SdsLocale(region, language, languageCode);
        } catch (RepositoryException e) {
            LOG.error("Error reading SdsLocale from node: {}", e.getMessage(), e);
        }
        return null;
    }

    public String getRegion() {
        return region;
    }

    public String getLanguage() {
        return language;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    @Override
    public String toString() {
        return "SdsLocale(region=" + region + ", language=" + language + ", languageCode=" + languageCode + ")";
    }
}