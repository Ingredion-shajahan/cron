package com.ingredion.core.bean;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SearchFacetTest {

    @Test
    void testConstructorAndGetters() {
        // Arrange
        String expectedLabel = "Test Facet";
        String expectedValue = "test-facet";
        long expectedCount = 25;

        // Act
        SearchFacet facet = new SearchFacet(expectedLabel, expectedValue, expectedCount);

        // Assert
        assertEquals(expectedLabel, facet.getLabel(), "Label should match the constructor value");
        assertEquals(expectedValue, facet.getValue(), "Value should match the constructor value");
        assertEquals(expectedCount, facet.getCount(), "Count should match the constructor value");
    }

    @Test
    void testSetters() {
        // Arrange
        SearchFacet facet = new SearchFacet("Initial Label", "initial-value", 10);
        
        String newLabel = "Updated Facet";
        String newValue = "updated-facet";
        long newCount = 50;

        // Act
        facet.setLabel(newLabel);
        facet.setValue(newValue);
        facet.setCount(newCount);

        // Assert
        assertEquals(newLabel, facet.getLabel(), "Label should be updated");
        assertEquals(newValue, facet.getValue(), "Value should be updated");
        assertEquals(newCount, facet.getCount(), "Count should be updated");
    }

    @Test
    void testWithZeroCount() {
        // Arrange & Act
        SearchFacet facet = new SearchFacet("Zero Count", "zero-count", 0);

        // Assert
        assertEquals(0, facet.getCount(), "Count should be zero");
    }

    @Test
    void testWithNegativeCount() {
        // Arrange & Act
        SearchFacet facet = new SearchFacet("Negative Count", "negative-count", -5);

        // Assert
        assertEquals(-5, facet.getCount(), "Count should be negative");
        
        // Act - update to positive
        facet.setCount(10);
        
        // Assert
        assertEquals(10, facet.getCount(), "Count should be updated to positive");
    }
}
