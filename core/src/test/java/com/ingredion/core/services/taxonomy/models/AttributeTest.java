package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AttributeTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        Attribute attribute = new Attribute();
        
        // Verify
        assertNull(attribute.getId());
        assertNull(attribute.getTitle());
        assertNull(attribute.getModified());
        assertNull(attribute.getSubApplications());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test Attribute";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Create SubApplications with Applications
        List<Application> apps = new ArrayList<>();
        apps.add(new Application(1, "App 1", modified));
        
        List<SubApplication> subApps = new ArrayList<>();
        subApps.add(new SubApplication(10, "SubApp 1", modified, apps));
        
        // Execute
        Attribute attribute = new Attribute(id, title, modified, subApps);
        
        // Verify
        assertEquals(id, attribute.getId());
        assertEquals(title, attribute.getTitle());
        assertEquals(modified, attribute.getModified());
        assertEquals(1, attribute.getSubApplications().size());
        assertEquals("SubApp 1", attribute.getSubApplications().get(0).getTitle());
    }
    
    @Test
    void testSetSubApplications() {
        // Setup
        Attribute attribute = new Attribute();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Create SubApplications with Applications
        List<Application> apps = new ArrayList<>();
        apps.add(new Application(1, "App 1", modified));
        
        List<SubApplication> subApps = new ArrayList<>();
        subApps.add(new SubApplication(10, "SubApp 1", modified, apps));
        
        // Execute
        attribute.setSubApplications(subApps);
        
        // Verify
        assertEquals(1, attribute.getSubApplications().size());
        assertEquals("SubApp 1", attribute.getSubApplications().get(0).getTitle());
    }
    
    @Test
    void testSubApplicationsDefensiveCopy() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<SubApplication> subApps = new ArrayList<>();
        subApps.add(new SubApplication(10, "SubApp 1", modified, Collections.emptyList()));
        Attribute attribute = new Attribute(123, "Test", modified, subApps);
        
        // Execute - try to modify the returned list
        try {
            attribute.getSubApplications().add(new SubApplication(20, "SubApp 2", modified, Collections.emptyList()));
            fail("Should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
        
        // Verify original list is unchanged
        assertEquals(1, attribute.getSubApplications().size());
        assertEquals("SubApp 1", attribute.getSubApplications().get(0).getTitle());
    }
    
    @Test
    void testToString() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Application> apps = new ArrayList<>();
        apps.add(new Application(1, "App 1", modified));
        
        List<SubApplication> subApps = new ArrayList<>();
        subApps.add(new SubApplication(10, "SubApp 1", modified, apps));
        subApps.add(new SubApplication(20, "SubApp 2", modified, apps));
        
        Attribute attribute = new Attribute(123, "Test Attribute", modified, subApps);
        
        // Execute
        String result = attribute.toString();
        
        // Verify
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("title=Test Attribute"));
        assertTrue(result.contains("SubApp 1"));
        assertTrue(result.contains("SubApp 2"));
    }
    
    @Test
    void testToStringWithNullSubApplications() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Attribute attribute = new Attribute(123, "Test Attribute", modified, null);
        
        // Execute
        String result = attribute.toString();
        
        // Verify
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("title=Test Attribute"));
        assertTrue(result.contains("subApplications=null"));
    }
    
    @Test
    void testToStringWithEmptySubApplications() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Attribute attribute = new Attribute(123, "Test Attribute", modified, Collections.emptyList());
        
        // Execute
        String result = attribute.toString();
        
        // Verify
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("title=Test Attribute"));
        assertTrue(result.contains("subApplications=null"));
    }
}
