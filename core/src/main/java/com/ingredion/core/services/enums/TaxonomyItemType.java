package com.ingredion.core.services.enums;
public enum TaxonomyItemType {
    APPLICATIONS("applications"),
    SUBAPPLICATIONS("subapplications"),
    ATTRIBUTES("attributes"),
    DOCUMENT_TYPES("document_types");

    private final String name;

    TaxonomyItemType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}