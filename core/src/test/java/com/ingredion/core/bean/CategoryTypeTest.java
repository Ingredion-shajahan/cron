package com.ingredion.core.bean;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class CategoryTypeTest {

    @Test
    void testConstructorWithKeyAndLabel() {
        // Arrange
        int expectedKey = 1;
        String expectedLabel = "Test Category";
        String expectedValue;
        try {
            expectedValue = URLEncoder.encode(expectedLabel, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            expectedValue = expectedLabel;
        }

        // Act
        CategoryType category = new CategoryType(expectedKey, expectedLabel);

        // Assert
        assertEquals(expectedKey, category.getKey(), "Key should match the constructor value");
        assertEquals(expectedLabel, category.getLabel(), "Label should match the constructor value");
        assertEquals(expectedValue, category.getValue(), "Value should be URL encoded from the label");
        assertNull(category.getChildren(), "Children should be null");
    }

    @Test
    void testConstructorWithKeyLabelAndChildren() {
        // Arrange
        int expectedKey = 1;
        String expectedLabel = "Parent Category";
        String expectedValue;
        try {
            expectedValue = URLEncoder.encode(expectedLabel, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            expectedValue = expectedLabel;
        }

        List<CategoryType> expectedChildren = new ArrayList<>();
        expectedChildren.add(new CategoryType(2, "Child Category 1"));
        expectedChildren.add(new CategoryType(3, "Child Category 2"));

        // Act
        CategoryType category = new CategoryType(expectedKey, expectedLabel, expectedChildren);

        // Assert
        assertEquals(expectedKey, category.getKey(), "Key should match the constructor value");
        assertEquals(expectedLabel, category.getLabel(), "Label should match the constructor value");
        assertEquals(expectedValue, category.getValue(), "Value should be URL encoded from the label");
        assertEquals(expectedChildren, category.getChildren(), "Children should match the constructor value");
        assertEquals(2, category.getChildren().size(), "Should have 2 children");
    }

    @Test
    void testSetters() {
        // Arrange
        CategoryType category = new CategoryType(1, "Initial Category");
        
        int newKey = 5;
        String newLabel = "Updated Category";
        String newValue = "custom-value";
        List<CategoryType> newChildren = new ArrayList<>();
        newChildren.add(new CategoryType(6, "New Child"));

        // Act
        category.setKey(newKey);
        category.setLabel(newLabel);
        category.setValue(newValue);
        category.setChildren(newChildren);

        // Assert
        assertEquals(newKey, category.getKey(), "Key should be updated");
        assertEquals(newLabel, category.getLabel(), "Label should be updated");
        assertEquals(newValue, category.getValue(), "Value should be updated");
        assertEquals(newChildren, category.getChildren(), "Children should be updated");
        assertEquals(1, category.getChildren().size(), "Should have 1 child");
    }

    @Test
    void testURLEncodingWithSpecialCharacters() {
        // Arrange
        String labelWithSpecialChars = "Category & Special Characters!";
        String expectedValue;
        try {
            expectedValue = URLEncoder.encode(labelWithSpecialChars, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            expectedValue = labelWithSpecialChars;
        }

        // Act
        CategoryType category = new CategoryType(1, labelWithSpecialChars);

        // Assert
        assertEquals(expectedValue, category.getValue(), "Value should be properly URL encoded");
        assertTrue(category.getValue().contains("+"), "URL encoded value should contain '+' for spaces");
    }
}
