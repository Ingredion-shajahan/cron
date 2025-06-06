package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        Application application = new Application();
        
        // Verify
        assertNull(application.getId());
        assertNull(application.getTitle());
        assertNull(application.getModified());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test Application";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Execute
        Application application = new Application(id, title, modified);
        
        // Verify
        assertEquals(id, application.getId());
        assertEquals(title, application.getTitle());
        assertEquals(modified, application.getModified());
    }
    
    @Test
    void testSetTitle() {
        // Setup
        Application application = new Application();
        String title = "New Application Title";
        
        // Execute
        application.setTitle(title);
        
        // Verify
        assertEquals(title, application.getTitle());
    }
    
    @Test
    void testToString() {
        // Setup
        Application application = new Application(123, "Test Application", new GregorianCalendar(2023, Calendar.JANUARY, 15));
        
        // Execute
        String result = application.toString();
        
        // Verify
        assertTrue(result.contains("title='Test Application'"));
    }
    
    @Test
    void testInheritedMethods() {
        // Setup
        Integer id = 456;
        String title = "Another Application";
        Calendar modified = new GregorianCalendar(2023, Calendar.FEBRUARY, 20);
        Application application = new Application();
        
        // Execute
        application.setId(id);
        application.setTitle(title);
        application.setModified(modified);
        
        // Verify
        assertEquals(id, application.getId());
        assertEquals(title, application.getTitle());
        assertEquals(modified, application.getModified());
    }
}
