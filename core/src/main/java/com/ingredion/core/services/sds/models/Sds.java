package com.ingredion.core.services.sds.models;

import com.ingredion.core.services.constants.IngredionImporterConstants;
import java.util.Calendar;
import java.util.Objects;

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

    public String getFileName() {
        String safeProductName = (productName == null) ? "" : productName.replaceAll(
                IngredionImporterConstants.NON_VALID_CHARS_BPA_REPORT, " ");
        String safeProductNumber = (productNumber == null) ? "" : productNumber;
        String safeId = (id == null) ? "" : String.valueOf(id);
        String sdsFileName=String.format("%s - %s (%s).pdf", safeProductName, safeProductNumber, safeId);
        sdsFileName = sdsFileName.replaceAll("[^A-Za-z0-9_\\-(). ]", "");
        return sdsFileName;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Sds sds = (Sds) o;
        return Objects.equals(id, sds.id) && Objects.equals(productNumber, sds.productNumber) && Objects.equals(productName, sds.productName) && Objects.equals(languageCode, sds.languageCode) && Objects.equals(lastModified, sds.lastModified);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productNumber, productName, languageCode, lastModified);
    }

    @Override
    public String toString() {
        return "Sds{" +
                "id=" + id +
                ", productNumber='" + productNumber + '\'' +
                ", productName='" + productName + '\'' +
                ", languageCode='" + languageCode + '\'' +
                ", lastModified=" + lastModified +
                '}';
    }
}