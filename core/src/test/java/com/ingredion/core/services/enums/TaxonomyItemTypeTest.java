package com.ingredion.core.services.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaxonomyItemTypeTest {

    @Test
    void testEnumValues() {
        // Test that the enum has the expected number of values
        assertEquals(4, TaxonomyItemType.values().length);
        
        // Test that the enum contains the expected values
        assertNotNull(TaxonomyItemType.valueOf("APPLICATIONS"));
        assertNotNull(TaxonomyItemType.valueOf("SUBAPPLICATIONS"));
        assertNotNull(TaxonomyItemType.valueOf("ATTRIBUTES"));
        assertNotNull(TaxonomyItemType.valueOf("DOCUMENT_TYPES"));
    }

    @Test
    void testGetName() {
        // Test that getName() returns the expected values
        assertEquals("applications", TaxonomyItemType.APPLICATIONS.getName());
        assertEquals("subapplications", TaxonomyItemType.SUBAPPLICATIONS.getName());
        assertEquals("attributes", TaxonomyItemType.ATTRIBUTES.getName());
        assertEquals("document_types", TaxonomyItemType.DOCUMENT_TYPES.getName());
    }

    @Test
    void testEnumOrdinals() {
        // Test that the enum ordinals are as expected
        assertEquals(0, TaxonomyItemType.APPLICATIONS.ordinal());
        assertEquals(1, TaxonomyItemType.SUBAPPLICATIONS.ordinal());
        assertEquals(2, TaxonomyItemType.ATTRIBUTES.ordinal());
        assertEquals(3, TaxonomyItemType.DOCUMENT_TYPES.ordinal());
    }

    @Test
    void testValueOf() {
        // Test that valueOf() returns the expected enum constants
        assertSame(TaxonomyItemType.APPLICATIONS, TaxonomyItemType.valueOf("APPLICATIONS"));
        assertSame(TaxonomyItemType.SUBAPPLICATIONS, TaxonomyItemType.valueOf("SUBAPPLICATIONS"));
        assertSame(TaxonomyItemType.ATTRIBUTES, TaxonomyItemType.valueOf("ATTRIBUTES"));
        assertSame(TaxonomyItemType.DOCUMENT_TYPES, TaxonomyItemType.valueOf("DOCUMENT_TYPES"));
    }

    @Test
    void testValueOfWithInvalidName() {
        // Test that valueOf() throws IllegalArgumentException for invalid names
        assertThrows(IllegalArgumentException.class, () -> TaxonomyItemType.valueOf("INVALID_NAME"));
    }

    @Test
    void testToString() {
        // Test that toString() returns the expected string representation
        assertEquals("APPLICATIONS", TaxonomyItemType.APPLICATIONS.toString());
        assertEquals("SUBAPPLICATIONS", TaxonomyItemType.SUBAPPLICATIONS.toString());
        assertEquals("ATTRIBUTES", TaxonomyItemType.ATTRIBUTES.toString());
        assertEquals("DOCUMENT_TYPES", TaxonomyItemType.DOCUMENT_TYPES.toString());
    }
}
