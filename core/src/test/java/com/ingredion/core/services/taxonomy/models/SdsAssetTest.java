package com.ingredion.core.services.taxonomy.models;

import com.day.cq.dam.api.Asset;
import com.ingredion.core.services.sds.models.Sds;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class SdsAssetTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        SdsAsset asset = new SdsAsset();
        
        // Verify
        assertNull(asset.getAsset());
        assertNull(asset.getSds());
        assertNull(asset.getId());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Sds sds = new Sds(123, "12345", "Test Product", "en", modified);
        
        // Execute
        SdsAsset asset = new SdsAsset(mockAsset, sds);
        
        // Verify
        assertEquals(mockAsset, asset.getAsset());
        assertEquals(sds, asset.getSds());
        assertEquals(123, asset.getId());
    }
    
    @Test
    void testSetters() {
        // Setup
        SdsAsset asset = new SdsAsset();
        Asset mockAsset = Mockito.mock(Asset.class);
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Sds sds = new Sds(123, "12345", "Test Product", "en", modified);
        
        // Execute
        asset.setAsset(mockAsset);
        asset.setSds(sds);
        
        // Verify
        assertEquals(mockAsset, asset.getAsset());
        assertEquals(sds, asset.getSds());
        assertEquals(123, asset.getId());
    }
    
    @Test
    void testGetId() {
        // Setup
        SdsAsset asset = new SdsAsset();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Sds sds = new Sds(123, "12345", "Test Product", "en", modified);
        asset.setSds(sds);
        
        // Execute
        Integer id = asset.getId();
        
        // Verify
        assertEquals(123, id);
    }
    
    @Test
    void testGetIdWithNullSds() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        String name = asset.getName();
        
        // Verify
        assertEquals("test.pdf", name);
    }
    
    @Test
    void testGetNameWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        String path = asset.getPath();
        
        // Verify
        assertEquals("/content/dam/test/test.pdf", path);
    }
    
    @Test
    void testGetPathWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        String mimeType = asset.getMimeType();
        
        // Verify
        assertEquals("application/pdf", mimeType);
    }
    
    @Test
    void testGetMimeTypeWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        Object metadata = asset.getMetadata("dc:title");
        
        // Verify
        assertEquals("Test Document", metadata);
    }
    
    @Test
    void testGetMetadataWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        String metadataValue = asset.getMetadataValue("dc:title");
        
        // Verify
        assertEquals("Test Document", metadataValue);
    }
    
    @Test
    void testGetMetadataValueWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        long lastModified = asset.getLastModified();
        
        // Verify
        assertEquals(1000L, lastModified);
    }
    
    @Test
    void testGetLastModifiedWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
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
        SdsAsset asset = new SdsAsset(mockAsset, null);
        
        // Execute
        String adapted = asset.adaptTo(String.class);
        
        // Verify
        assertEquals(adaptedValue, adapted);
    }
    
    @Test
    void testAdaptToWithNullAsset() {
        // Setup
        SdsAsset asset = new SdsAsset();
        
        // Execute
        String adapted = asset.adaptTo(String.class);
        
        // Verify
        assertNull(adapted);
    }
    
    @Test
    void testToString() {
        // Setup
        Asset mockAsset = Mockito.mock(Asset.class);
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Sds sds = new Sds(123, "12345", "Test Product", "en", modified);
        SdsAsset asset = new SdsAsset(mockAsset, sds);
        
        // Execute
        String result = asset.toString();
        
        // Verify
        assertTrue(result.contains("asset="));
        assertTrue(result.contains("sds="));
    }
}
