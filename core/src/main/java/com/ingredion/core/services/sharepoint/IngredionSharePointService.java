package com.ingredion.core.services.sharepoint;

import com.ingredion.core.services.taxonomy.models.*;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

/**
 * Service interface for consuming taxonomy and technical documents from Ingredion SharePoint.
 */
public interface IngredionSharePointService  {
    /**
     * Get the region for this service instance.
     *
     * @return region
     */
    public abstract Region getRegion();

    public abstract List<Application> getApplications();

    public abstract List<SubApplication> getSubApplications();

    public abstract List<Attribute> getAttributes();

    public abstract List<Product> getProducts();

    public abstract List<DocumentType> getDocumentTypes();

    public abstract List<TechnicalDocument> getTechnicalDocuments();

    public abstract InputStream getTechnicalDocument(String url);

    public abstract void invalidateCache();
    public abstract void initializeCache();
    public abstract void refreshCache();
    public abstract void refreshCache(String title);
    public Set<String> sharepointTitle();
}
