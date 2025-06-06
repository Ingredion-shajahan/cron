package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        Product product = new Product();
        
        // Verify
        assertNull(product.getId());
        assertNull(product.getTitle());
        assertNull(product.getModified());
        assertNull(product.getTaxonomyId());
        assertFalse(product.isPublick());
        assertFalse(product.isExtranet());
        assertNull(product.getApplications());
        assertNull(product.getSubApplications());
        assertNull(product.getAttributes());
        assertNull(product.getBrand());
        assertNull(product.getExternalUrl());
        assertNull(product.getDescription());
        assertNull(product.getProductFamily());
        assertNull(product.getProductType());
        assertNull(product.getCountry());
        assertNull(product.getGrowthPlatform());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test Product - 12345";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        Integer taxonomyId = 456;
        boolean publick = true;
        boolean extranet = false;
        
        // Create applications, subApplications, and attributes
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        
        List<SubApplication> subApplications = new ArrayList<>();
        subApplications.add(new SubApplication(10, "SubApp 1", modified, Collections.emptyList()));
        
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute(100, "Attr 1", modified, Collections.emptyList()));
        
        String brand = "Test Brand";
        String externalUrl = "https://example.com/product";
        String description = "Test product description";
        String[] productFamily = new String[]{"Family 1", "Family 2"};
        String[] productType = new String[]{"Type 1", "Type 2"};
        String[] country = new String[]{"US", "CA"};
        String[] growthPlatform = new String[]{"Platform 1"};
        
        // Execute
        Product product = new Product(
                id, title, modified, taxonomyId, publick, extranet,
                applications, subApplications, attributes, brand, externalUrl, description,
                productFamily, productType, country, growthPlatform);
        
        // Verify
        assertEquals(id, product.getId());
        assertEquals(title, product.getTitle());
        assertEquals(modified, product.getModified());
        assertEquals(taxonomyId, product.getTaxonomyId());
        assertTrue(product.isPublick());
        assertFalse(product.isExtranet());
        assertEquals(1, product.getApplications().size());
        assertEquals("App 1", product.getApplications().get(0).getTitle());
        assertEquals(1, product.getSubApplications().size());
        assertEquals("SubApp 1", product.getSubApplications().get(0).getTitle());
        assertEquals(1, product.getAttributes().size());
        assertEquals("Attr 1", product.getAttributes().get(0).getTitle());
        assertEquals(brand, product.getBrand());
        assertEquals(externalUrl, product.getExternalUrl());
        assertEquals(description, product.getDescription());
        assertArrayEquals(productFamily, product.getProductFamily());
        assertArrayEquals(productType, product.getProductType());
        assertArrayEquals(country, product.getCountry());
        assertArrayEquals(growthPlatform, product.getGrowthPlatform());
    }
    
    @Test
    void testSetters() {
        // Setup
        Product product = new Product();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        // Create applications, subApplications, and attributes
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        
        List<SubApplication> subApplications = new ArrayList<>();
        subApplications.add(new SubApplication(10, "SubApp 1", modified, Collections.emptyList()));
        
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute(100, "Attr 1", modified, Collections.emptyList()));
        
        String brand = "Test Brand";
        String externalUrl = "https://example.com/product";
        String description = "Test product description";
        String[] productFamily = new String[]{"Family 1", "Family 2"};
        String[] productType = new String[]{"Type 1", "Type 2"};
        String[] country = new String[]{"US", "CA"};
        String[] growthPlatform = new String[]{"Platform 1"};
        
        // Execute
        product.setPublick(true);
        product.setExtranet(false);
        product.setApplications(applications);
        product.setSubApplications(subApplications);
        product.setAttributes(attributes);
        product.setBrand(brand);
        product.setExternalUrl(externalUrl);
        product.setDescription(description);
        product.setProductFamily(productFamily);
        product.setProductType(productType);
        product.setCountry(country);
        product.setGrowthPlatform(growthPlatform);
        
        // Verify
        assertTrue(product.isPublick());
        assertTrue(product.getPublick());
        assertFalse(product.isExtranet());
        assertFalse(product.getExtranet());
        assertEquals(1, product.getApplications().size());
        assertEquals("App 1", product.getApplications().get(0).getTitle());
        assertEquals(1, product.getSubApplications().size());
        assertEquals("SubApp 1", product.getSubApplications().get(0).getTitle());
        assertEquals(1, product.getAttributes().size());
        assertEquals("Attr 1", product.getAttributes().get(0).getTitle());
        assertEquals(brand, product.getBrand());
        assertEquals(externalUrl, product.getExternalUrl());
        assertEquals(description, product.getDescription());
        assertArrayEquals(productFamily, product.getProductFamily());
        assertArrayEquals(productType, product.getProductType());
        assertArrayEquals(country, product.getCountry());
        assertArrayEquals(growthPlatform, product.getGrowthPlatform());
    }
    
    @Test
    void testGetProductNumber() {
        // Setup
        Product product = new Product();
        product.setTitle("Test Product - 12345");
        
        // Execute
        String productNumber = product.getProductNumber();
        
        // Verify
        assertEquals("12345", productNumber);
    }
    
    @Test
    void testGetProductNumberWithNoHyphen() {
        // Setup
        Product product = new Product();
        product.setTitle("Test Product");
        
        // Execute
        String productNumber = product.getProductNumber();
        
        // Verify
        assertEquals("", productNumber);
    }
    
    @Test
    void testGetApplicationTitles() {
        // Setup
        Product product = new Product();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        List<Application> applications = new ArrayList<>();
        applications.add(new Application(1, "App 1", modified));
        applications.add(new Application(2, "App 2", modified));
        applications.add(null); // Add a null application to test filtering
        
        product.setApplications(applications);
        
        // Execute
        List<String> titles = product.getApplicationTitles();
        
        // Verify
        assertEquals(2, titles.size());
        assertTrue(titles.contains("App 1"));
        assertTrue(titles.contains("App 2"));
    }
    
    @Test
    void testGetApplicationTitlesWithNullApplications() {
        // Setup
        Product product = new Product();
        
        // Execute
        List<String> titles = product.getApplicationTitles();
        
        // Verify
        assertTrue(titles.isEmpty());
    }
    
    @Test
    void testGetSubApplicationTitles() {
        // Setup
        Product product = new Product();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        List<SubApplication> subApplications = new ArrayList<>();
        subApplications.add(new SubApplication(10, "SubApp 1", modified, Collections.emptyList()));
        subApplications.add(new SubApplication(20, "SubApp 2", modified, Collections.emptyList()));
        subApplications.add(null); // Add a null subApplication to test filtering
        
        product.setSubApplications(subApplications);
        
        // Execute
        List<String> titles = product.getSubApplicationTitles();
        
        // Verify
        assertEquals(2, titles.size());
        assertTrue(titles.contains("SubApp 1"));
        assertTrue(titles.contains("SubApp 2"));
    }
    
    @Test
    void testGetSubApplicationTitlesWithNullSubApplications() {
        // Setup
        Product product = new Product();
        
        // Execute
        List<String> titles = product.getSubApplicationTitles();
        
        // Verify
        assertTrue(titles.isEmpty());
    }
    
    @Test
    void testGetAttributeTitles() {
        // Setup
        Product product = new Product();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute(100, "Attr 1", modified, Collections.emptyList()));
        attributes.add(new Attribute(200, "Attr 2", modified, Collections.emptyList()));
        attributes.add(null); // Add a null attribute to test filtering
        
        product.setAttributes(attributes);
        
        // Execute
        List<String> titles = product.getAttributeTitles();
        
        // Verify
        assertEquals(2, titles.size());
        assertTrue(titles.contains("Attr 1"));
        assertTrue(titles.contains("Attr 2"));
    }
    
    @Test
    void testGetAttributeTitlesWithNullAttributes() {
        // Setup
        Product product = new Product();
        
        // Execute
        List<String> titles = product.getAttributeTitles();
        
        // Verify
        assertTrue(titles.isEmpty());
    }
    
    @Test
    void testToString() {
        // Setup
        Product product = new Product();
        product.setId(123);
        product.setTitle("Test Product - 12345");
        product.setPublick(true);
        product.setBrand("Test Brand");
        
        // Execute
        String result = product.toString();
        
        // Verify
        assertTrue(result.contains("title=Test Product - 12345"));
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("public=true"));
        assertTrue(result.contains("brand=Test Brand"));
    }
}
