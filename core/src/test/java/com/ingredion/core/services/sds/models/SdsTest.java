package com.ingredion.core.services.sds.models;

import org.junit.jupiter.api.Test;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.*;

class SdsTest {

    @Test
    void testConstructorAndGetters() {
        // Given
        Integer id = 123;
        String productNumber = "ABC123";
        String productName = "Test Product";
        String languageCode = "en";
        Calendar lastModified = Calendar.getInstance();

        // When
        Sds sds = new Sds(id, productNumber, productName, languageCode, lastModified);

        // Then
        assertEquals(id, sds.getId());
        assertEquals(productNumber, sds.getProductNumber());
        assertEquals(productName, sds.getProductName());
        assertEquals(languageCode, sds.getLanguageCode());
        assertEquals(lastModified, sds.getLastModified());
    }

    @Test
    void testSetters() {
        // Given
        Sds sds = new Sds(null, null, null, null, null);
        Integer id = 123;
        String productNumber = "ABC123";
        String productName = "Test Product";
        String languageCode = "en";
        Calendar lastModified = Calendar.getInstance();

        // When
        sds.setId(id);
        sds.setProductNumber(productNumber);
        sds.setProductName(productName);
        sds.setLanguageCode(languageCode);
        sds.setLastModified(lastModified);

        // Then
        assertEquals(id, sds.getId());
        assertEquals(productNumber, sds.getProductNumber());
        assertEquals(productName, sds.getProductName());
        assertEquals(languageCode, sds.getLanguageCode());
        assertEquals(lastModified, sds.getLastModified());
    }

    @Test
    void testEquals() {
        // Given
        Sds sds1 = new Sds(123, "ABC123", "Test Product 1", "en", Calendar.getInstance());
        Sds sds2 = new Sds(456, "XYZ789", "Test Product 2", "fr", Calendar.getInstance());
        Sds sds3 = new Sds(123, "ABC123", "Test Product 1", "en", Calendar.getInstance());

        // Then
        assertEquals(sds1, sds3); // Same ID, different other fields
        assertNotEquals(sds1, sds2); // Different ID
        assertNotEquals(sds1, null); // Null comparison
        assertNotEquals(sds1, "Not an Sds object"); // Different type
        assertEquals(sds1, sds1); // Same instance
    }

    @Test
    void testHashCode() {
        // Given
        Sds sds1 = new Sds(123, "ABC123", "Test Product 1", "en", Calendar.getInstance());
        Sds sds2 = new Sds(456, "XYZ789", "Test Product 2", "fr", Calendar.getInstance());
        Sds sds3 = new Sds(123, "ABC123", "Test Product 1", "en", Calendar.getInstance());

        // Then
        assertEquals(sds1.hashCode(), sds3.hashCode()); // Same ID, different other fields
        assertNotEquals(sds1.hashCode(), sds2.hashCode()); // Different ID
    }

    @Test
    void testGetFileNameWithAllFields() {
        // Given
        Sds sds = new Sds(123, "ABC123", "Test Product", "en", Calendar.getInstance());

        // When
        String fileName = sds.getFileName();

        // Then
        assertEquals("Test Product - ABC123 (123).pdf", fileName);
    }

    @Test
    void testGetFileNameWithNullFields() {
        // Given
        Sds sds1 = new Sds(null, "ABC123", "Test Product", "en", Calendar.getInstance());
        Sds sds2 = new Sds(123, null, "Test Product", "en", Calendar.getInstance());
        Sds sds3 = new Sds(123, "ABC123", null, "en", Calendar.getInstance());

        // When
        String fileName1 = sds1.getFileName();
        String fileName2 = sds2.getFileName();
        String fileName3 = sds3.getFileName();

        // Then
        assertEquals("Test Product - ABC123 ().pdf", fileName1);
        assertEquals("Test Product -  (123).pdf", fileName2);
        assertEquals(" - ABC123 (123).pdf", fileName3);
    }

    @Test
    void testGetFileNameWithSpecialCharacters() {
        // Given
        Sds sds = new Sds(123, "ABC123", "Test/Product*With:Special[Characters]|#%{}?&", "en", Calendar.getInstance());

        // When
        String fileName = sds.getFileName();

        // Then
        // Special characters should be replaced with spaces
        assertEquals("Test Product With Special Characters         - ABC123 (123).pdf", fileName);
    }

    @Test
    void testToString() {
        // Given
        Sds sds = new Sds(123, "ABC123", "Test Product", "en", Calendar.getInstance());

        // When
        String result = sds.toString();

        // Then
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("productNumber='ABC123'"));
        assertTrue(result.contains("productName='Test Product'"));
        assertTrue(result.contains("languageCode='en'"));
    }
}
