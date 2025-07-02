package com.ingredion.core.bean;

import com.ingredion.core.services.sds.models.SdsLocale;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class SdsDocumentViewTest {

    @Test
    void testGettersAndSetters() {
        // Arrange
        SdsDocumentView documentView = new SdsDocumentView();
        
        // Create a mock SdsLocale
        SdsLocale mockLocale = Mockito.mock(SdsLocale.class);
        Mockito.when(mockLocale.getRegion()).thenReturn("US");
        Mockito.when(mockLocale.getLanguage()).thenReturn("English");
        Mockito.when(mockLocale.getLanguageCode()).thenReturn("en");
        
        String expectedSize = "1.2 MB";
        String expectedPath = "/content/documents/sds/sample.pdf";
        String expectedId = "doc123";

        // Act
        documentView.setLocale(mockLocale);
        documentView.setSize(expectedSize);
        documentView.setPath(expectedPath);
        documentView.setId(expectedId);

        // Assert
        assertEquals(mockLocale, documentView.getLocale(), "Locale should match the set value");
        assertEquals(expectedSize, documentView.getSize(), "Size should match the set value");
        assertEquals(expectedPath, documentView.getPath(), "Path should match the set value");
        assertEquals(expectedId, documentView.getId(), "ID should match the set value");
    }

    @Test
    void testInitialState() {
        // Arrange & Act
        SdsDocumentView documentView = new SdsDocumentView();

        // Assert
        assertNull(documentView.getLocale(), "Initial locale should be null");
        assertNull(documentView.getSize(), "Initial size should be null");
        assertNull(documentView.getPath(), "Initial path should be null");
        assertNull(documentView.getId(), "Initial ID should be null");
    }

    @Test
    void testWithRealSdsLocale() {
        // Arrange
        SdsDocumentView documentView = new SdsDocumentView();
        SdsLocale locale = new SdsLocale("US", "English", "en");

        // Act
        documentView.setLocale(locale);

        // Assert
        assertEquals(locale, documentView.getLocale(), "Locale should match the set value");
        assertEquals("US", documentView.getLocale().getRegion(), "Region should match");
        assertEquals("English", documentView.getLocale().getLanguage(), "Language should match");
        assertEquals("en", documentView.getLocale().getLanguageCode(), "Language code should match");
    }
}
