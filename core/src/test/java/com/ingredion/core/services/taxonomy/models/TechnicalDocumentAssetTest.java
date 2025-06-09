package com.ingredion.core.services.taxonomy.models;

import com.day.cq.dam.api.Asset;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class TechnicalDocumentAssetTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Verify
        assertNull(asset.getAsset());
        assertNull(asset.getTechnicalDocument());
        assertNull(asset.getId());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        TechnicalDocument technicalDocument = new TechnicalDocument();
        technicalDocument.setId(123);
        technicalDocument.setTitle("Test Document");
        technicalDocument.setModified(modified);
        
        // Execute
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, technicalDocument);
        
        // Verify
        assertEquals(mockAsset, asset.getAsset());
        assertEquals(technicalDocument, asset.getTechnicalDocument());
        assertEquals(123, asset.getId());
    }
    
    @Test
    void testSetters() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        Asset mockAsset = Mockito.mock(Asset.class);
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        TechnicalDocument technicalDocument = new TechnicalDocument();
        technicalDocument.setId(123);
        technicalDocument.setTitle("Test Document");
        technicalDocument.setModified(modified);
        
        // Execute
        asset.setAsset(mockAsset);
        asset.setTechnicalDocument(technicalDocument);
        
        // Verify
        assertEquals(mockAsset, asset.getAsset());
        assertEquals(technicalDocument, asset.getTechnicalDocument());
        assertEquals(123, asset.getId());
    }
    
    @Test
    void testGetId() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        TechnicalDocument technicalDocument = new TechnicalDocument();
        technicalDocument.setId(123);
        asset.setTechnicalDocument(technicalDocument);
        
        // Execute
        Integer id = asset.getId();
        
        // Verify
        assertEquals(123, id);
    }
    
    @Test
    void testGetIdWithNullTechnicalDocument() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        Integer id = asset.getId();
        
        // Verify
        assertNull(id);
    }
    
    @Test
    void testGetName() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getName()).thenReturn("test.pdf");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        String name = asset.getName();
        
        // Verify
        assertEquals("test.pdf", name);
    }
    
    @Test
    void testGetNameWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        String name = asset.getName();
        
        // Verify
        assertNull(name);
    }
    
    @Test
    void testGetPath() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getPath()).thenReturn("/content/dam/test/test.pdf");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        String path = asset.getPath();
        
        // Verify
        assertEquals("/content/dam/test/test.pdf", path);
    }
    
    @Test
    void testGetPathWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        String path = asset.getPath();
        
        // Verify
        assertNull(path);
    }
    
    @Test
    void testGetMimeType() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getMimeType()).thenReturn("application/pdf");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        String mimeType = asset.getMimeType();
        
        // Verify
        assertEquals("application/pdf", mimeType);
    }
    
    @Test
    void testGetMimeTypeWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        String mimeType = asset.getMimeType();
        
        // Verify
        assertNull(mimeType);
    }
    
    @Test
    void testGetMetadata() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getMetadata("dc:title")).thenReturn("Test Document");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        Object metadata = asset.getMetadata("dc:title");
        
        // Verify
        assertEquals("Test Document", metadata);
    }
    
    @Test
    void testGetMetadataWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        Object metadata = asset.getMetadata("dc:title");
        
        // Verify
        assertNull(metadata);
    }
    
    @Test
    void testGetMetadataValue() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getMetadataValue("dc:title")).thenReturn("Test Document");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        String metadataValue = asset.getMetadataValue("dc:title");
        
        // Verify
        assertEquals("Test Document", metadataValue);
    }
    
    @Test
    void testGetMetadataValueWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        String metadataValue = asset.getMetadataValue("dc:title");
        
        // Verify
        assertNull(metadataValue);
    }
    
    @Test
    void testGetLastModified() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getLastModified()).thenReturn(1000L);
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        long lastModified = asset.getLastModified();
        
        // Verify
        assertEquals(1000L, lastModified);
    }
    
    @Test
    void testGetLastModifiedWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        long lastModified = asset.getLastModified();
        
        // Verify
        assertEquals(0L, lastModified);
    }
    
    @Test
    void testAdaptTo() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        String adaptedValue = "Adapted Value";
        when(mockAsset.adaptTo(String.class)).thenReturn(adaptedValue);
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, null);
        
        // Execute
        String adapted = asset.adaptTo(String.class);
        
        // Verify
        assertEquals(adaptedValue, adapted);
    }
    
    @Test
    void testAdaptToWithNullAsset() {
        // Setup
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Execute
        String adapted = asset.adaptTo(String.class);
        
        // Verify
        assertNull(adapted);
    }
    
    @Test
    void testToString() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        TechnicalDocument technicalDocument = new TechnicalDocument();
        technicalDocument.setId(123);
        technicalDocument.setTitle("Test Document");
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset(mockAsset, technicalDocument);
        
        // Execute
        String result = asset.toString();
        
        // Verify
        assertTrue(result.contains("asset="));
        assertTrue(result.contains("technicalDocument="));
    }
}
