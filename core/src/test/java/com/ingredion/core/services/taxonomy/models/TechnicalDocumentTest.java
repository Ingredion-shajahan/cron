package com.ingredion.core.services.taxonomy.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TechnicalDocumentTest {

    @Test
    void testDefaultConstructor() {
        // Execute
        TechnicalDocument document = new TechnicalDocument();
        
        // Verify
        assertNull(document.getId());
        assertNull(document.getTitle());
        assertNull(document.getModified());
        assertNull(document.getDocumentType());
        assertFalse(document.isPublick());
        assertFalse(document.isExtranet());
        assertNull(document.getProducts());
        assertNull(document.getUrl());
        assertNull(document.getLanguageCode());
        assertNull(document.getProductNumber());
    }
    
    @Test
    void testConstructorWithParameters() {
        // Setup
        Integer id = 123;
        String title = "Test Technical Document";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        DocumentType documentType = new DocumentType(1, "PDF", modified, 100, "PDF Document", true, false);
        boolean publick = true;
        boolean extranet = false;
        
        // Create products
        List<Product> products = new ArrayList<>();
        Product product = new Product();
        product.setId(200);
        product.setTitle("Test Product - 12345");
        products.add(product);
        
        String url = "https://example.com/document.pdf";
        String languageCode = "en";
        String productNumber = "12345";
        
        // Execute
        TechnicalDocument document = new TechnicalDocument(
                id, title, modified, documentType, publick, extranet, 
                products, url, languageCode, productNumber);
        
        // Verify
        assertEquals(id, document.getId());
        assertEquals(title, document.getTitle());
        assertEquals(modified, document.getModified());
        assertEquals(documentType, document.getDocumentType());
        assertTrue(document.isPublick());
        assertFalse(document.isExtranet());
        assertEquals(1, document.getProducts().size());
        assertEquals(200, document.getProducts().get(0).getId());
        assertEquals(url, document.getUrl());
        assertEquals(languageCode, document.getLanguageCode());
        assertEquals(productNumber, document.getProductNumber());
    }
    
    @Test
    void testSetters() {
        // Setup
        TechnicalDocument document = new TechnicalDocument();
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        DocumentType documentType = new DocumentType(1, "PDF", modified, 100, "PDF Document", true, false);
        
        // Create products
        List<Product> products = new ArrayList<>();
        Product product = new Product();
        product.setId(200);
        product.setTitle("Test Product - 12345");
        products.add(product);
        
        String url = "https://example.com/document.pdf";
        String languageCode = "en";
        String productNumber = "12345";
        
        // Execute
        document.setDocumentType(documentType);
        document.setPublick(true);
        document.setExtranet(false);
        document.setProducts(products);
        document.setUrl(url);
        document.setLanguageCode(languageCode);
        document.setProductNumber(productNumber);
        
        // Verify
        assertEquals(documentType, document.getDocumentType());
        assertTrue(document.isPublick());
        assertFalse(document.isExtranet());
        assertEquals(1, document.getProducts().size());
        assertEquals(200, document.getProducts().get(0).getId());
        assertEquals(url, document.getUrl());
        assertEquals(languageCode, document.getLanguageCode());
        assertEquals(productNumber, document.getProductNumber());
    }
    
    @Test
    void testProductsDefensiveCopy() {
        // Setup
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        List<Product> products = new ArrayList<>();
        Product product = new Product();
        product.setId(200);
        product.setTitle("Test Product - 12345");
        products.add(product);
        
        TechnicalDocument document = new TechnicalDocument(
                123, "Test", modified, null, true, false, 
                products, "url", "en", "12345");
        
        // Verify that the products list is a defensive copy
        List<Product> retrievedProducts = document.getProducts();
        assertEquals(1, retrievedProducts.size());
        
        // Try to modify the original list
        products.add(new Product());
        
        // Verify that the document's list is unchanged
        assertEquals(1, document.getProducts().size());
    }
    
    @Test
    void testToString() {
        // Setup
        Integer id = 123;
        String title = "Test Technical Document";
        Calendar modified = new GregorianCalendar(2023, Calendar.JANUARY, 15);
        DocumentType documentType = new DocumentType(1, "PDF", modified, 100, "PDF Document", true, false);
        boolean publick = true;
        boolean extranet = false;
        
        // Create products
        List<Product> products = new ArrayList<>();
        Product product = new Product();
        product.setId(200);
        product.setTitle("Test Product - 12345");
        products.add(product);
        
        String url = "https://example.com/document.pdf";
        String languageCode = "en";
        String productNumber = "12345";
        
        TechnicalDocument document = new TechnicalDocument(
                id, title, modified, documentType, publick, extranet, 
                products, url, languageCode, productNumber);
        
        // Execute
        String result = document.toString();
        
        // Verify
        assertTrue(result.contains("title=Test Technical Document"));
        assertTrue(result.contains("documentType="));
        assertTrue(result.contains("public=true"));
        assertTrue(result.contains("extranet=false"));
        assertTrue(result.contains("products="));
        assertTrue(result.contains("Test Product - 12345"));
        assertTrue(result.contains("url=https://example.com/document.pdf"));
        assertTrue(result.contains("languageCode=en"));
        assertTrue(result.contains("productNumber=12345"));
    }
}
