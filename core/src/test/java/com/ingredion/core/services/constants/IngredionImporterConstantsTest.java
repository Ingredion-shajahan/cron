package com.ingredion.core.services.constants;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IngredionImporterConstantsTest {

    @Test
    void testConstantsExist() {
        // Verify public constants
        assertNotNull(IngredionImporterConstants.PRODUCT_NAME);
        assertEquals("productName", IngredionImporterConstants.PRODUCT_NAME);
        
        assertNotNull(IngredionImporterConstants.DESCRIPTION);
        assertEquals("description", IngredionImporterConstants.DESCRIPTION);
        
        assertNotNull(IngredionImporterConstants.PRODUCT_ID);
        assertEquals("productId", IngredionImporterConstants.PRODUCT_ID);
        
        assertNotNull(IngredionImporterConstants.ID);
        assertEquals("id", IngredionImporterConstants.ID);
    }

    @Test
    void testPathConstants() {
        // Verify path constants
        assertNotNull(IngredionImporterConstants.PATH_DAM);
        assertEquals("/content/dam/ingredion", IngredionImporterConstants.PATH_DAM);
        
        assertNotNull(IngredionImporterConstants.PATH_SDS);
        assertEquals("/content/dam/ingredion/sds-documents", IngredionImporterConstants.PATH_SDS);
        
        assertNotNull(IngredionImporterConstants.PATH_TECHNICAL_DOCUMENTS);
        assertEquals("/content/dam/ingredion/technical-documents", IngredionImporterConstants.PATH_TECHNICAL_DOCUMENTS);
        
        assertNotNull(IngredionImporterConstants.PATH_TAXONOMY);
        assertEquals("/var/ingredion/taxonomy", IngredionImporterConstants.PATH_TAXONOMY);
    }

    @Test
    void testPropertyConstants() {
        // Verify property constants
        assertNotNull(IngredionImporterConstants.PROPERTY_ID);
        assertEquals("ingredion:id", IngredionImporterConstants.PROPERTY_ID);
        
        assertNotNull(IngredionImporterConstants.PROPERTY_DISPLAY_NAME);
        assertEquals("ingredion:displayName", IngredionImporterConstants.PROPERTY_DISPLAY_NAME);
        
        assertNotNull(IngredionImporterConstants.PROPERTY_PUBLIC);
        assertEquals("ingredion:public", IngredionImporterConstants.PROPERTY_PUBLIC);
    }

    @Test
    void testContentFragmentPathConstants() {
        // Verify CFM path constants
        assertNotNull(IngredionImporterConstants.APPLICATIONS_CFM_PATH);
        assertEquals("/conf/ingredion/pdp/settings/dam/cfm/models/applications", IngredionImporterConstants.APPLICATIONS_CFM_PATH);
        
        assertNotNull(IngredionImporterConstants.PRODUCTS_CFM_PATH);
        assertEquals("/conf/ingredion/pdp/settings/dam/cfm/models/products", IngredionImporterConstants.PRODUCTS_CFM_PATH);
        
        assertNotNull(IngredionImporterConstants.CF_PARENT_FOLDER);
        assertEquals("/content/dam/content-fragments/", IngredionImporterConstants.CF_PARENT_FOLDER);
    }

    @Test
    void testDefaultValues() {
        // Verify default values
        assertNotNull(IngredionImporterConstants.DEFAULT_REGION_NAME);
        assertEquals("na", IngredionImporterConstants.DEFAULT_REGION_NAME);
        
        assertNotNull(IngredionImporterConstants.DEFAULT_REGION_TITLE);
        assertEquals("North America", IngredionImporterConstants.DEFAULT_REGION_TITLE);
    }

    @Test
    void testNamespaceConstants() {
        // Verify namespace constants
        assertNotNull(IngredionImporterConstants.NAMESPACE_PREFIX);
        assertEquals("ingredion", IngredionImporterConstants.NAMESPACE_PREFIX);
        
        assertNotNull(IngredionImporterConstants.NAMESPACE_URI);
        assertEquals("http://www.ingredion.com/aem/ns/1.0", IngredionImporterConstants.NAMESPACE_URI);
    }

    @Test
    void testFormatConstants() {
        // Verify format constants
        assertNotNull(IngredionImporterConstants.DATE_FORMAT);
        assertEquals("yyyy-MM-dd'T'HH:mm:ss'Z'", IngredionImporterConstants.DATE_FORMAT);
        
        assertNotNull(IngredionImporterConstants.NON_VALID_CHARS);
        assertNotNull(IngredionImporterConstants.NON_VALID_CHARS_BPA_REPORT);
    }

    @Test
    void testLocalesPath() {
        // Verify locales path
        assertNotNull(IngredionImporterConstants.LOCALES_PATH);
        assertEquals("/var/ingredion/locales", IngredionImporterConstants.LOCALES_PATH);
    }
}
