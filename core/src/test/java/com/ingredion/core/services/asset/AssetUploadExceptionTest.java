package com.ingredion.core.services.asset;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AssetUploadExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String errorMessage = "Upload error";
        AssetUploadException exception = new AssetUploadException(errorMessage);
        assertEquals(errorMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithMessageAndCause() {
        String errorMessage = "Upload error";
        Throwable cause = new RuntimeException("Underlying cause");
        AssetUploadException exception = new AssetUploadException(errorMessage, cause);
        assertEquals(errorMessage, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Underlying cause");
        AssetUploadException exception = new AssetUploadException(cause);
        assertEquals(cause, exception.getCause());
        // getMessage() returns cause.toString() if message is not set
        assertEquals(cause.toString(), exception.getMessage());
    }
}