package com.ingredion.core.services.sds.models;

import com.google.common.base.Objects;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import java.util.Calendar;

public class Sds {
    private Integer id;
    private String productNumber;
    private String productName;
    private String languageCode;
    private Calendar lastModified;

    public Sds(Integer id, String productNumber, String productName, String languageCode, Calendar lastModified) {
        this.id = id;
        this.productNumber = productNumber;
        this.productName = productName;
        this.languageCode = languageCode;
        this.lastModified = lastModified;
    }

    // Equals and hashCode based on 'id'
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sds)) return false;
        Sds sds = (Sds) o;
        return Objects.equal(id, sds.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // Getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getProductNumber() { return productNumber; }
    public void setProductNumber(String productNumber) { this.productNumber = productNumber; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getLanguageCode() { return languageCode; }
    public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }
    public Calendar getLastModified() { return lastModified; }
    public void setLastModified(Calendar lastModified) { this.lastModified = lastModified; }

    // The Java version of getFileName()
    public String getFileName() {
        // Make sure productName is non-null to avoid NullPointerException
        String safeProductName = (productName == null) ? "" : productName.replaceAll(
                IngredionImporterConstants.NON_VALID_CHARS_BPA_REPORT, " ");
        String safeProductNumber = (productNumber == null) ? "" : productNumber;
        String safeId = (id == null) ? "" : String.valueOf(id);
        return String.format("%s - %s (%s).pdf", safeProductName, safeProductNumber, safeId);
    }

    // toString method as per Guava style from Groovy
    @Override
    public String toString() {
        return Objects.toStringHelper(this)
                .add("id", id)
                .add("productNumber", productNumber)
                .add("productName", productName)
                .add("languageCode", languageCode)
                .toString();
    }
}