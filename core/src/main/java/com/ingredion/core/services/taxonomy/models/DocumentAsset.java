package com.ingredion.core.services.taxonomy.models;

import com.day.cq.dam.api.Asset;

/**
 * Interface for document assets that provides additional functionality
 * beyond what is available in the standard Asset interface.
 * This interface does not extend Asset to avoid issues with @ProviderType annotation.
 */
public interface DocumentAsset {
    /**
     * Get the ID of the document asset
     * @return The document ID
     */
    Integer getId();
    
    /**
     * Get the underlying Asset object
     * @return The Asset object
     */
    Asset getAsset();
}
