package com.ingredion.core.services.taxonomy.models;

import com.day.cq.wcm.api.Page;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class RegionTest {

    @Test
    void testConstructorAndGetters() {
        // Setup
        String path = "/content/regions/na";
        String name = "na";
        String title = "North America";
        
        // Execute
        Region region = new Region(path, name, title);
        
        // Verify
        assertEquals(path, region.getPath());
        assertEquals(name, region.getName());
        assertEquals(title, region.getTitle());
    }
    
    @Test
    void testSetters() {
        // Setup
        Region region = new Region("/content/regions/na", "na", "North America");
        
        // Execute
        region.setPath("/content/regions/emea");
        region.setName("emea");
        region.setTitle("Europe, Middle East, and Africa");
        
        // Verify
        assertEquals("/content/regions/emea", region.getPath());
        assertEquals("emea", region.getName());
        assertEquals("Europe, Middle East, and Africa", region.getTitle());
    }
    
    @Test
    void testFromPage() {
        // Setup
        Page mockPage = Mockito.mock(Page.class);
        when(mockPage.getPath()).thenReturn("/content/regions/apac");
        when(mockPage.getName()).thenReturn("apac");
        when(mockPage.getTitle()).thenReturn("Asia Pacific");
        
        // Execute
        Region region = Region.fromPage(mockPage);
        
        // Verify
        assertNotNull(region);
        assertEquals("/content/regions/apac", region.getPath());
        assertEquals("apac", region.getName());
        assertEquals("Asia Pacific", region.getTitle());
    }
    
    @Test
    void testFromPageWithNullPage() {
        // Execute
        Region region = Region.fromPage(null);
        
        // Verify
        assertNull(region);
    }
    
    @Test
    void testToString() {
        // Setup
        Region region = new Region("/content/regions/na", "na", "North America");
        
        // Execute
        String result = region.toString();
        
        // Verify
        assertTrue(result.contains("path=/content/regions/na"));
        assertTrue(result.contains("name=na"));
        assertTrue(result.contains("title=North America"));
    }
}
