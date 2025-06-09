package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SubApplicationTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        SubApplication subApplication = new SubApplication();
        
        // Verify
        assertNull(subApplication.getId());
        assertNull(subApplication.getTitle());
        assertNull(subApplication.getModified());
        assertNull(subApplication.getApplications());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test SubApplication";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        applications.add(new Application(2, "App 2", modified));
        
        // Execute
        SubApplication subApplication = new SubApplication(id, title, modified, applications);
        
        // Verify
        assertEquals(id, subApplication.getId());
        assertEquals(title, subApplication.getTitle());
        assertEquals(modified, subApplication.getModified());
        assertEquals(2, subApplication.getApplications().size());
        assertEquals("App 1", subApplication.getApplications().get(0).getTitle());
        assertEquals("App 2", subApplication.getApplications().get(1).getTitle());
    }
    
    @Test
    void testSetApplications() {
        // Setup
        SubApplication subApplication = new SubApplication();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        applications.add(new Application(2, "App 2", modified));
        
        // Execute
        subApplication.setApplications(applications);
        
        // Verify
        assertEquals(2, subApplication.getApplications().size());
        assertEquals("App 1", subApplication.getApplications().get(0).getTitle());
        assertEquals("App 2", subApplication.getApplications().get(1).getTitle());
    }
    
    @Test
    void testApplicationsDefensiveCopy() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        SubApplication subApplication = new SubApplication(123, "Test", modified, applications);
        
        // Execute - try to modify the returned list
        try {
            subApplication.getApplications().add(new Application(2, "App 2", modified));
            fail("Should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
        
        // Verify original list is unchanged
        assertEquals(1, subApplication.getApplications().size());
        assertEquals("App 1", subApplication.getApplications().get(0).getTitle());
    }
    
    @Test
    void testToString() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        applications.add(new Application(2, "App 2", modified));
        SubApplication subApplication = new SubApplication(123, "Test SubApplication", modified, applications);
        
        // Execute
        String result = subApplication.toString();
        
        // Verify
        assertTrue(result.contains("title=Test SubApplication"));
        assertTrue(result.contains("App 1"));
        assertTrue(result.contains("App 2"));
    }
    
    @Test
    void testToStringWithNullApplications() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        SubApplication subApplication = new SubApplication(123, "Test SubApplication", modified, null);
        
        // Execute
        String result = subApplication.toString();
        
        // Verify
        assertTrue(result.contains("title=Test SubApplication"));
        assertFalse(result.contains("null"));
    }
    
    @Test
    void testToStringWithEmptyApplications() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        SubApplication subApplication = new SubApplication(123, "Test SubApplication", modified, Collections.emptyList());
        
        // Execute
        String result = subApplication.toString();
        
        // Verify
        assertTrue(result.contains("title=Test SubApplication"));
        assertFalse(result.contains("null"));
    }
}
