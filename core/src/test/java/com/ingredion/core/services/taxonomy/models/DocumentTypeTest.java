package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

class DocumentTypeTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        DocumentType documentType = new DocumentType();
        
        // Verify
        assertNull(documentType.getId());
        assertNull(documentType.getTitle());
        assertNull(documentType.getModified());
        assertNull(documentType.getTaxonomyId());
        assertNull(documentType.getDisplayName());
        assertFalse(documentType.isPublick());
        assertFalse(documentType.isExtranet());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test Document Type";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Integer taxonomyId = 456;
        String displayName = "Test Display Name";
        boolean publick = true;
        boolean extranet = true;
        
        // Execute
        DocumentType documentType = new DocumentType(id, title, modified, taxonomyId, displayName, publick, extranet);
        
        // Verify
        assertEquals(id, documentType.getId());
        assertEquals(title, documentType.getTitle());
        assertEquals(modified, documentType.getModified());
        assertEquals(taxonomyId, documentType.getTaxonomyId());
        assertEquals(displayName, documentType.getDisplayName());
        assertTrue(documentType.isPublick());
        assertTrue(documentType.getPublick());
        assertTrue(documentType.isExtranet());
        assertTrue(documentType.getExtranet());
    }
    
    @Test
    void testSetters() {
        // Setup
        DocumentType documentType = new DocumentType();
        String displayName = "New Display Name";
        
        // Execute
        documentType.setDisplayName(displayName);
        documentType.setPublick(true);
        documentType.setExtranet(true);
        
        // Verify
        assertEquals(displayName, documentType.getDisplayName());
        assertTrue(documentType.isPublick());
        assertTrue(documentType.getPublick());
        assertTrue(documentType.isExtranet());
        assertTrue(documentType.getExtranet());
    }
    
    @Test
    void testInheritedSetters() {
        // Setup
        DocumentType documentType = new DocumentType();
        Integer id = 123;
        String title = "Test Document Type";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Integer taxonomyId = 456;
        
        // Execute
        documentType.setId(id);
        documentType.setTitle(title);
        documentType.setModified(modified);
        documentType.setTaxonomyId(taxonomyId);
        
        // Verify
        assertEquals(id, documentType.getId());
        assertEquals(title, documentType.getTitle());
        assertEquals(modified, documentType.getModified());
        assertEquals(taxonomyId, documentType.getTaxonomyId());
    }
    
    @Test
    void testToString() {
        // Setup
        Integer id = 123;
        String title = "Test Document Type";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Integer taxonomyId = 456;
        String displayName = "Test Display Name";
        boolean publick = true;
        boolean extranet = true;
        
        DocumentType documentType = new DocumentType(id, title, modified, taxonomyId, displayName, publick, extranet);
        
        // Execute
        String result = documentType.toString();
        
        // Verify
        assertTrue(result.contains("title=Test Document Type"));
        assertTrue(result.contains("displayName=Test Display Name"));
    }
}
