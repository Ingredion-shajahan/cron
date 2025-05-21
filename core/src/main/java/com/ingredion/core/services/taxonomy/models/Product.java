package com.ingredion.core.services.taxonomy.models;

import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Product extends AbstractTaxonomyListItem {
    private boolean publick;
    private boolean extranet;
    private List<Application> applications;
    private List<SubApplication> subApplications;
    private List<Attribute> attributes;
    private String brand;
    private String externalUrl;
    private String description;
    private String[] productFamily;
    private String[] productType;
    private String[] country;
    private String[] growthPlatform;

    public Product() {
        super();
    }

    // Full constructor for all fields (mimics @TupleConstructor)
    public Product(Integer id, String title, java.util.Calendar modified, Integer taxonomyId,
                   boolean publick, boolean extranet,
                   List<Application> applications, List<SubApplication> subApplications, List<Attribute> attributes,
                   String brand, String externalUrl, String description,
                   String[] productFamily, String[] productType, String[] country, String[] growthPlatform) {
        super();
        setId(id);
        setTitle(title);
        setModified(modified);
        setTaxonomyId(taxonomyId);
        this.publick = publick;
        this.extranet = extranet;
        this.applications = applications;
        this.subApplications = subApplications;
        this.attributes = attributes;
        this.brand = brand;
        this.externalUrl = externalUrl;
        this.description = description;
        this.productFamily = productFamily;
        this.productType = productType;
        this.country = country;
        this.growthPlatform = growthPlatform;
    }

    public String getProductNumber() {
        return StringUtils.substringAfter(getTitle(), " - ");
    }

    @Override
    public String toString() {
        // Replicate Groovy's dynamic builder as a manual Java toString
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName()).append("{");

        sb.append("title=").append(getTitle());
        sb.append(", id=").append(getId());
        sb.append(", taxonomyId=").append(getTaxonomyId());
        sb.append(", public=").append(publick);
        sb.append(", extranet=").append(extranet);

        sb.append(", applications=");
        if (applications != null) {
            sb.append("[");
            for (int i = 0; i < applications.size(); i++) {
                Application app = applications.get(i);
                sb.append(app != null ? app.getTitle() : "null");
                if (i != applications.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else {
            sb.append("null");
        }

        sb.append(", subApplications=");
        if (subApplications != null) {
            sb.append("[");
            for (int i = 0; i < subApplications.size(); i++) {
                SubApplication sub = subApplications.get(i);
                sb.append(sub != null ? sub.getTitle() : "null");
                if (i != subApplications.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else {
            sb.append("null");
        }

        sb.append(", attributes=");
        if (attributes != null) {
            sb.append("[");
            for (int i = 0; i < attributes.size(); i++) {
                Attribute attr = attributes.get(i);
                sb.append(attr != null ? attr.getTitle() : "null");
                if (i != attributes.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else {
            sb.append("null");
        }

        sb.append(", brand=").append(brand);
        sb.append(", externalUrl=").append(externalUrl);
        sb.append(", description=").append(description);

        sb.append(", productFamily=").append(arrayToString(productFamily));
        sb.append(", productType=").append(arrayToString(productType));
        sb.append(", country=").append(arrayToString(country));
        sb.append(", growthPlatform=").append(arrayToString(growthPlatform));
        sb.append("}");

        return sb.toString();
    }

    private String arrayToString(String[] arr) {
        if (arr == null) return "null";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i != arr.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    // --- Getters/Setters for all properties ---
    public boolean getPublick() { return publick; }
    public boolean isPublick() { return publick; }
    public void setPublick(boolean publick) { this.publick = publick; }
    public boolean getExtranet() { return extranet; }
    public boolean isExtranet() { return extranet; }
    public void setExtranet(boolean extranet) { this.extranet = extranet; }

    public List<Application> getApplications() { return applications; }
    public void setApplications(List<Application> applications) { this.applications = applications; }
    public List<SubApplication> getSubApplications() { return subApplications; }
    public void setSubApplications(List<SubApplication> subApplications) { this.subApplications = subApplications; }
    public List<Attribute> getAttributes() { return attributes; }
    public void setAttributes(List<Attribute> attributes) { this.attributes = attributes; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getExternalUrl() { return externalUrl; }
    public void setExternalUrl(String externalUrl) { this.externalUrl = externalUrl; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String[] getProductFamily() { return productFamily; }
    public void setProductFamily(String[] productFamily) { this.productFamily = productFamily; }
    public String[] getProductType() { return productType; }
    public void setProductType(String[] productType) { this.productType = productType; }
    public String[] getCountry() { return country; }
    public void setCountry(String[] country) { this.country = country; }
    public String[] getGrowthPlatform() { return growthPlatform; }
    public void setGrowthPlatform(String[] growthPlatform) { this.growthPlatform = growthPlatform; }

    public List<String> getApplicationTitles() {
        return applications == null
                ? Collections.emptyList()
                : applications.stream()
                .filter(a -> a != null && a.getTitle() != null)
                .map(Application::getTitle)
                .collect(Collectors.toList());
    }

    public List<String> getSubApplicationTitles() {
        return subApplications == null
                ? Collections.emptyList()
                : subApplications.stream()
                .filter(sa -> sa != null && sa.getTitle() != null)
                .map(SubApplication::getTitle)
                .collect(Collectors.toList());
    }

    public List<String> getAttributeTitles() {
        return attributes == null
                ? Collections.emptyList()
                : attributes.stream()
                .filter(attr -> attr != null && attr.getTitle() != null)
                .map(Attribute::getTitle)
                .collect(Collectors.toList());
    }
}