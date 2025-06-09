package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

class AbstractTaxonomyListItemTest {

    // Concrete implementation of AbstractTaxonomyListItem for testing
    private static class TestTaxonomyListItem extends AbstractTaxonomyListItem {
        // No additional implementation needed for testing
    }

    @Test
    void testGetSetTaxonomyId() {
        // Setup
        TestTaxonomyListItem item = new TestTaxonomyListItem();
        Integer taxonomyId = 456;
        
        // Execute
        item.setTaxonomyId(taxonomyId);
        
        // Verify
        assertEquals(taxonomyId, item.getTaxonomyId());
    }
    
    @Test
    void testInheritedMethods() {
        // Setup
        TestTaxonomyListItem item = new TestTaxonomyListItem();
        Integer id = 123;
        String title = "Test Title";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Execute
        item.setId(id);
        item.setTitle(title);
        item.setModified(modified);
        
        // Verify
        assertEquals(id, item.getId());
        assertEquals(title, item.getTitle());
        assertEquals(modified, item.getModified());
    }
    
    @Test
    void testDefaultValues() {
        // Setup & Execute
        TestTaxonomyListItem item = new TestTaxonomyListItem();
        
        // Verify
        assertNull(item.getId());
        assertNull(item.getTitle());
        assertNull(item.getModified());
        assertNull(item.getTaxonomyId());
    }
    
    @Test
    void testInheritance() {
        // Setup & Execute
        TestTaxonomyListItem item = new TestTaxonomyListItem();
        
        // Verify
        assertTrue(item instanceof AbstractListItem);
        assertTrue(item instanceof ListItem);
    }
}
