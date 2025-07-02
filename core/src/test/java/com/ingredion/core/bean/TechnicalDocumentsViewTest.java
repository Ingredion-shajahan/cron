package com.ingredion.core.bean;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TechnicalDocumentsViewTest {

    @Test
    void testGettersAndSetters() {
        // Arrange
        TechnicalDocumentsView documentView = new TechnicalDocumentsView();
        
        String expectedDocumentType = "Technical Specification";
        String expectedFormat = "PDF";
        String expectedSize = "2.5 MB";
        String expectedPath = "/content/documents/technical/spec123.pdf";
        String expectedId = "tech123";

        // Act
        documentView.setDocumentType(expectedDocumentType);
        documentView.setFormat(expectedFormat);
        documentView.setSize(expectedSize);
        documentView.setPath(expectedPath);
        documentView.setId(expectedId);

        // Assert
        assertEquals(expectedDocumentType, documentView.getDocumentType(), "Document type should match the set value");
        assertEquals(expectedFormat, documentView.getFormat(), "Format should match the set value");
        assertEquals(expectedSize, documentView.getSize(), "Size should match the set value");
        assertEquals(expectedPath, documentView.getPath(), "Path should match the set value");
        assertEquals(expectedId, documentView.getId(), "ID should match the set value");
    }

    @Test
    void testInitialState() {
        // Arrange & Act
        TechnicalDocumentsView documentView = new TechnicalDocumentsView();

        // Assert
        assertNull(documentView.getDocumentType(), "Initial document type should be null");
        assertNull(documentView.getFormat(), "Initial format should be null");
        assertNull(documentView.getSize(), "Initial size should be null");
        assertNull(documentView.getPath(), "Initial path should be null");
        assertNull(documentView.getId(), "Initial ID should be null");
    }

    @Test
    void testWithDifferentDocumentTypes() {
        // Arrange
        TechnicalDocumentsView doc1 = new TechnicalDocumentsView();
        TechnicalDocumentsView doc2 = new TechnicalDocumentsView();
        TechnicalDocumentsView doc3 = new TechnicalDocumentsView();
        
        // Act
        doc1.setDocumentType("Data Sheet");
        doc2.setDocumentType("User Manual");
        doc3.setDocumentType("Safety Guidelines");
        
        // Assert
        assertEquals("Data Sheet", doc1.getDocumentType(), "Document type should be 'Data Sheet'");
        assertEquals("User Manual", doc2.getDocumentType(), "Document type should be 'User Manual'");
        assertEquals("Safety Guidelines", doc3.getDocumentType(), "Document type should be 'Safety Guidelines'");
    }

    @Test
    void testWithDifferentFormats() {
        // Arrange
        TechnicalDocumentsView doc1 = new TechnicalDocumentsView();
        TechnicalDocumentsView doc2 = new TechnicalDocumentsView();
        
        // Act
        doc1.setFormat("PDF");
        doc2.setFormat("DOCX");
        
        // Assert
        assertEquals("PDF", doc1.getFormat(), "Format should be 'PDF'");
        assertEquals("DOCX", doc2.getFormat(), "Format should be 'DOCX'");
    }
}
