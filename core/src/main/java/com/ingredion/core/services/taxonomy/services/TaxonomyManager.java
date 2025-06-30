package com.ingredion.core.services.taxonomy.services;


import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.ingredion.core.services.enums.TaxonomyItemType;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.resource.PersistenceException;

import java.util.List;

public interface TaxonomyManager {

    List<Region> getRegions();

    List<Application> getApplications(Region region);

    List<SubApplication> getSubApplications(Region region);

    List<Attribute> getAttributes(Region region);

    List<DocumentType> getDocumentTypes(Region region);

    DocumentType getDocumentType(Region region, String docType);
    TaxonomyItem getTaxonomyItem(Region region, TaxonomyItemType type, Integer id);
    List<TaxonomyItem> getTaxonomyItems(Region region, TaxonomyItemType type);


    /**
     * Persist all changes.
     */
    void commit();

    /**
     * Revert all pending changes.
     */
    void revert();

    void doCreateContentFragment() throws ContentFragmentException, PersistenceException;
}