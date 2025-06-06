package com.ingredion.core.services.taxonomy.models;

/**
 * Base class for SharePoint taxonomy list items.
 */
public abstract class AbstractTaxonomyListItem extends AbstractListItem {
    public Integer getTaxonomyId() {
        return taxonomyId;
    }

    public void setTaxonomyId(Integer taxonomyId) {
        this.taxonomyId = taxonomyId;
    }

    private Integer taxonomyId;
}
