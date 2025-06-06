package com.ingredion.core.services.asset;

/**
 * Exception thrown when there is an error uploading an asset to AEM as a Cloud Service.
 */
public class AssetUploadException extends Exception {
    
    /**
     * Constructs a new AssetUploadException with the specified detail message.
     *
     * @param message the detail message
     */
    public AssetUploadException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new AssetUploadException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public AssetUploadException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new AssetUploadException with the specified cause.
     *
     * @param cause the cause
     */
    public AssetUploadException(Throwable cause) {
        super(cause);
    }
}
