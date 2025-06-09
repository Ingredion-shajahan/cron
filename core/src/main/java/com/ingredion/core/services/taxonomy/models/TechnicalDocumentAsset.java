package com.ingredion.core.services.taxonomy.models;
import com.day.cq.dam.api.Asset;

/**
 * A wrapper class for technical document assets that provides additional functionality
 * beyond what is available in the standard Asset interface.
 * This class implements DocumentAsset but does not implement Asset directly
 * to avoid issues with @ProviderType annotation.
 */
public class TechnicalDocumentAsset implements DocumentAsset {
    private Asset asset;
    private TechnicalDocument technicalDocument;

    /**
     * Constructor with all required fields
     * @param asset The underlying Asset object
     * @param technicalDocument The technical document metadata
     */
    public TechnicalDocumentAsset(Asset asset, TechnicalDocument technicalDocument) {
        this.asset = asset;
        this.technicalDocument = technicalDocument;
    }

    /**
     * Default constructor for frameworks and serialization
     */
    public TechnicalDocumentAsset() {}

    /**
     * Get the underlying Asset object
     * @return The Asset object
     */
    @Override
    public Asset getAsset() {
        return asset;
    }

    /**
     * Set the underlying Asset object
     * @param asset The Asset object
     */
    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    /**
     * Get the technical document metadata
     * @return The technical document metadata
     */
    public TechnicalDocument getTechnicalDocument() {
        return technicalDocument;
    }

    /**
     * Set the technical document metadata
     * @param technicalDocument The technical document metadata
     */
    public void setTechnicalDocument(TechnicalDocument technicalDocument) {
        this.technicalDocument = technicalDocument;
    }

    /**
     * Get the ID of the document asset
     * @return The document ID
     */
    @Override
    public Integer getId() {
        return technicalDocument != null ? technicalDocument.getId() : null;
    }

    /**
     * Get the name of the asset
     * @return The asset name
     */
    public String getName() {
        return asset != null ? asset.getName() : null;
    }

    /**
     * Get the path of the asset
     * @return The asset path
     */
    public String getPath() {
        return asset != null ? asset.getPath() : null;
    }

    /**
     * Get the MIME type of the asset
     * @return The asset MIME type
     */
    public String getMimeType() {
        return asset != null ? asset.getMimeType() : null;
    }

    /**
     * Get metadata for the specified name
     * @param name The metadata name
     * @return The metadata value
     */
    public Object getMetadata(String name) {
        return asset != null ? asset.getMetadata(name) : null;
    }

    /**
     * Get metadata value as a string for the specified name
     * @param name The metadata name
     * @return The metadata value as a string
     */
    public String getMetadataValue(String name) {
        return asset != null ? asset.getMetadataValue(name) : null;
    }

    /**
     * Get the last modified timestamp of the asset
     * @return The last modified timestamp
     */
    public long getLastModified() {
        return asset != null ? asset.getLastModified() : 0;
    }

    /**
     * Adapt this object to the specified type
     * @param type The type to adapt to
     * @return The adapted object
     */
    public <AdapterType> AdapterType adaptTo(Class<AdapterType> type) {
        return asset != null ? asset.adaptTo(type) : null;
    }

    @Override
    public String toString() {
        return "TechnicalDocumentAsset{" +
                "asset=" + asset +
                ", technicalDocument=" + technicalDocument +
                '}';
    }
}
