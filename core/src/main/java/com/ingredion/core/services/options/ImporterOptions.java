package com.ingredion.core.services.options;

import org.apache.sling.api.SlingHttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Options for configuring which items will be imported.
 */
public class ImporterOptions {

    private static final Logger LOG = LoggerFactory.getLogger(ImporterOptions.class);

    private boolean products;
    private boolean technicalDocuments;
    private boolean sds;

    public boolean isReplicate() {
        return replicate;
    }

    public void setReplicate(boolean replicate) {
        this.replicate = replicate;
    }

    private boolean replicate;
    private boolean force;
    private int assetLimit = -1;
    private String scheduler_expression;


    public static ImporterOptions fromRequest(final SlingHttpServletRequest request) {
        ImporterOptions importerOptions = new ImporterOptions();
        try {
            String[] paramValues = request.getParameterValues("options");
            LOG.info("paramValues: {}", Arrays.toString(paramValues));

            List<String> options = (paramValues != null)
                    ? Arrays.stream(paramValues).filter(Objects::nonNull).collect(Collectors.toList())
                    : new ArrayList<>();

            importerOptions.setTechnicalDocuments(options.contains("technicalDocuments"));
            importerOptions.setSds(options.contains("sds"));
            importerOptions.setForce(options.contains("force"));
            importerOptions.setReplicate(options.contains("replicate"));
            importerOptions.setProducts(options.contains("products"));


            int assetLimit = -1;
            String assetLimitParam = request.getParameter("assetLimit");
            if (assetLimitParam != null && !assetLimitParam.isEmpty()) {
                try {
                    assetLimit = Integer.parseInt(assetLimitParam);
                } catch (NumberFormatException e) {
                    LOG.warn("Could not parse assetLimit param '{}': {}", assetLimitParam, e.getMessage());
                }
            }
            importerOptions.setAssetLimit(assetLimit);

        } catch (Exception e) {
            LOG.error("Failed to parse ImporterOptions from request", e);
        }
        return importerOptions;
    }

    public boolean getTechnicalDocuments() {
        return technicalDocuments;
    }

    public boolean isTechnicalDocuments() {
        return technicalDocuments;
    }

    public void setTechnicalDocuments(boolean technicalDocuments) {
        this.technicalDocuments = technicalDocuments;
    }

    public boolean getSds() {
        return sds;
    }

    public boolean isSds() {
        return sds;
    }

    public void setSds(boolean sds) {
        this.sds = sds;
    }

    public boolean getForce() {
        return force;
    }

    public boolean isForce() {
        return force;
    }

    public void setForce(boolean force) {
        this.force = force;
    }

    public int getAssetLimit() {
        return assetLimit;
    }

    public void setAssetLimit(int assetLimit) {
        this.assetLimit = assetLimit;
    }

    private static int setAssetLimit0(ImporterOptions propOwner, int assetLimit) {
        propOwner.setAssetLimit(assetLimit);
        return assetLimit;
    }

    public boolean isProducts() {
        return products;
    }

    public void setProducts(boolean products) {
        this.products = products;
    }

}