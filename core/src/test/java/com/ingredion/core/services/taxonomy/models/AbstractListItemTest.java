package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

class AbstractListItemTest {

    // Concrete implementation of AbstractListItem for testing
    private static class TestListItem extends AbstractListItem {
        // No additional implementation needed for testing
    }

    @Test
    void testGetSetId() {
        // Setup
        TestListItem item = new TestListItem();
        Integer id = 123;
        
        // Execute
        item.setId(id);
        
        // Verify
        assertEquals(id, item.getId());
    }
    
    @Test
    void testGetSetTitle() {
        // Setup
        TestListItem item = new TestListItem();
        String title = "Test Title";
        
        // Execute
        item.setTitle(title);
        
        // Verify
        assertEquals(title, item.getTitle());
    }
    
    @Test
    void testGetSetModified() {
        // Setup
        TestListItem item = new TestListItem();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Execute
        item.setModified(modified);
        
        // Verify
        assertEquals(modified, item.getModified());
    }
    
    @Test
    void testDefaultValues() {
        // Setup & Execute
        TestListItem item = new TestListItem();
        
        // Verify
        assertNull(item.getId());
        assertNull(item.getTitle());
        assertNull(item.getModified());
    }
    
    @Test
    void testImplementsListItemInterface() {
        // Setup & Execute
        TestListItem item = new TestListItem();
        
        // Verify
        assertTrue(item instanceof ListItem);
    }
}
