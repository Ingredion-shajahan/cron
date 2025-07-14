package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductSummaryTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        ProductSummary productSummary = new ProductSummary();
        
        // Verify
        assertNull(productSummary.getId());
        assertNull(productSummary.getName());
        assertNull(productSummary.getCfName());
        assertNull(productSummary.getCfPath());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String name = "Test Product - 12345";
        String cfName = "test-product";
        String cfPath = "/content/dam/ingredion/products/test-product";
        
        // Execute
        ProductSummary productSummary = new ProductSummary(id, name, cfName, cfPath);
        
        // Verify
        assertEquals(id, productSummary.getId());
        assertEquals(name, productSummary.getName());
        assertEquals(cfName, productSummary.getCfName());
        assertEquals(cfPath, productSummary.getCfPath());
    }
    
    @Test
    void testSetters() {
        // Setup
        ProductSummary productSummary = new ProductSummary();
        Integer id = 123;
        String name = "Test Product - 12345";
        String cfName = "test-product";
        String cfPath = "/content/dam/ingredion/products/test-product";
        
        // Execute
        productSummary.setId(id);
        productSummary.setName(name);
        productSummary.setCfName(cfName);
        productSummary.setCfPath(cfPath);
        
        // Verify
        assertEquals(id, productSummary.getId());
        assertEquals(name, productSummary.getName());
        assertEquals(cfName, productSummary.getCfName());
        assertEquals(cfPath, productSummary.getCfPath());
    }
    
    @Test
    void testGetProductNumber() {
        // Setup
        ProductSummary productSummary = new ProductSummary();
        productSummary.setName("Test Product - 12345");
        
        // Execute
        String productNumber = productSummary.getProductNumber();
        
        // Verify
        assertEquals("12345", productNumber);
    }
    
    @Test
    void testGetProductNumberWithNoHyphen() {
        // Setup
        ProductSummary productSummary = new ProductSummary();
        productSummary.setName("Test Product");
        
        // Execute
        String productNumber = productSummary.getProductNumber();
        
        // Verify
        assertEquals("", productNumber);
    }
    
    @Test
    void testToString() {
        // Setup
        ProductSummary productSummary = new ProductSummary();
        productSummary.setId(123);
        productSummary.setName("Test Product - 12345");
        productSummary.setCfName("test-product");
        productSummary.setCfPath("/content/dam/ingredion/products/test-product");
        
        // Execute
        String result = productSummary.toString();
        
        // Verify
        assertTrue(result.contains("id=123"));
        assertTrue(result.contains("name='Test Product - 12345'"));
        assertTrue(result.contains("cfName='test-product'"));
        assertTrue(result.contains("cfPath='/content/dam/ingredion/products/test-product'"));
    }
}
