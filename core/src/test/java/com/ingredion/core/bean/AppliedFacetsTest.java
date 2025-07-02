package com.ingredion.core.bean;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppliedFacetsTest {

    @Test
    void testConstructorAndGetters() {
        // Arrange
        String expectedLabel = "Test Label";
        String expectedValue = "test-value";
        long expectedCount = 42;
        String expectedGroup = "Test Group";

        // Act
        AppliedFacets facet = new AppliedFacets(expectedLabel, expectedValue, expectedCount, expectedGroup);

        // Assert
        assertEquals(expectedLabel, facet.getLabel(), "Label should match the constructor value");
        assertEquals(expectedValue, facet.getValue(), "Value should match the constructor value");
        assertEquals(expectedCount, facet.getCount(), "Count should match the constructor value");
        assertEquals(expectedGroup, facet.getGroup(), "Group should match the constructor value");
    }

    @Test
    void testSetters() {
        // Arrange
        AppliedFacets facet = new AppliedFacets("Initial Label", "initial-value", 10, "Initial Group");
        
        String newLabel = "New Label";
        String newValue = "new-value";
        long newCount = 99;
        String newGroup = "New Group";

        // Act
        facet.setLabel(newLabel);
        facet.setValue(newValue);
        facet.setCount(newCount);
        facet.setGroup(newGroup);

        // Assert
        assertEquals(newLabel, facet.getLabel(), "Label should be updated");
        assertEquals(newValue, facet.getValue(), "Value should be updated");
        assertEquals(newCount, facet.getCount(), "Count should be updated");
        assertEquals(newGroup, facet.getGroup(), "Group should be updated");
    }
}
