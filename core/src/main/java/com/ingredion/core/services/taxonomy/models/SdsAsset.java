package com.ingredion.core.services.taxonomy.models;

import com.day.cq.dam.api.Asset;
import com.ingredion.core.services.sds.models.Sds;

/**
 * A wrapper class for SDS (Safety Data Sheet) assets that provides additional functionality
 * beyond what is available in the standard Asset interface.
 * This class implements DocumentAsset but does not implement Asset directly
 * to avoid issues with @ProviderType annotation.
 */
public class SdsAsset implements DocumentAsset {
    private Asset asset;
    private Sds sds;

    /**
     * Constructor with all required fields
     * @param asset The underlying Asset object
     * @param sds The SDS metadata
     */
    public SdsAsset(Asset asset, Sds sds) {
        this.asset = asset;
        this.sds = sds;
    }

    /**
     * Default constructor for frameworks and serialization
     */
    public SdsAsset() {}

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
     * Get the SDS metadata
     * @return The SDS metadata
     */
    public Sds getSds() {
        return sds;
    }
    
    /**
     * Set the SDS metadata
     * @param sds The SDS metadata
     */
    public void setSds(Sds sds) {
        this.sds = sds;
    }

    /**
     * Get the ID of the document asset
     * @return The document ID
     */
    @Override
    public Integer getId() {
        return sds != null ? sds.getId() : null;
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
        return "SdsAsset{" +
                "asset=" + asset +
                ", sds=" + sds +
                '}';
    }
}
