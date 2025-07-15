package com.ingredion.core.helpers.builders;

import com.ingredion.core.bean.AppliedFacets;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DocumentSearchBuilderTest {

    @Test
    void testConstructorAndGetters() {
        // Arrange
        String documentCategory = "Technical";
        String searchText = "polymer";
        String searchSortBy = "relevance";
        int pageNumber = 1;
        int pageSize = 10;
        String resourceSearchPath1 = "/content/documents/path1";
        String resourceSearchPath2 = "/content/documents/path2";
        List<AppliedFacets> appliedFacets = new ArrayList<>();
        appliedFacets.add(new AppliedFacets("Format", "PDF", 5, "format"));
        List<String> documentTypes = Arrays.asList("Data Sheet", "Technical Specification");

        // Act
        DocumentSearchBuilder builder = new DocumentSearchBuilder(
                documentCategory,
                searchText,
                searchSortBy,
                pageNumber,
                pageSize,
                resourceSearchPath1,
                resourceSearchPath2,
                appliedFacets,
                documentTypes
        );

        // Assert
        assertEquals(documentCategory, builder.getDocumentCategory(), "Document category should match");
        assertEquals(searchText, builder.getSearchText(), "Search text should match");
        assertEquals(searchSortBy, builder.getSearchSortBy(), "Search sort by should match");
        assertEquals(pageNumber, builder.getPageNumber(), "Page number should match");
        assertEquals(pageSize, builder.getPageSize(), "Page size should match");
        assertEquals(resourceSearchPath1, builder.getResourceSearchPath1(), "Resource search path 1 should match");
        assertEquals(resourceSearchPath2, builder.getResourceSearchPath2(), "Resource search path 2 should match");
        assertEquals(appliedFacets, builder.getAppliedFacetsJsonList(), "Applied facets should match");
        assertEquals(documentTypes, builder.getDocumentTypeList(), "Document types should match");
    }

    @Test
    void testSetters() {
        // Arrange
        DocumentSearchBuilder builder = new DocumentSearchBuilder(
                "Initial",
                "initial",
                "initial",
                0,
                0,
                "initial1",
                "initial2",
                new ArrayList<>(),
                new ArrayList<>()
        );

        String newDocumentCategory = "Updated";
        String newSearchText = "updated search";
        String newSearchSortBy = "date";
        int newPageNumber = 2;
        int newPageSize = 20;
        String newResourceSearchPath1 = "/content/updated/path1";
        String newResourceSearchPath2 = "/content/updated/path2";
        List<AppliedFacets> newAppliedFacets = new ArrayList<>();
        newAppliedFacets.add(new AppliedFacets("Region", "Europe", 10, "region"));
        List<String> newDocumentTypes = Arrays.asList("User Manual", "Safety Guidelines");

        // Act
        builder.setDocumentCategory(newDocumentCategory);
        builder.setSearchText(newSearchText);
        builder.setSearchSortBy(newSearchSortBy);
        builder.setPageNumber(newPageNumber);
        builder.setPageSize(newPageSize);
        builder.setResourceSearchPath1(newResourceSearchPath1);
        builder.setResourceSearchPath2(newResourceSearchPath2);
        builder.setAppliedFacetsJsonList(newAppliedFacets);
        builder.setDocumentTypeList(newDocumentTypes);

        // Assert
        assertEquals(newDocumentCategory, builder.getDocumentCategory(), "Document category should be updated");
        assertEquals(newSearchText, builder.getSearchText(), "Search text should be updated");
        assertEquals(newSearchSortBy, builder.getSearchSortBy(), "Search sort by should be updated");
        assertEquals(newPageNumber, builder.getPageNumber(), "Page number should be updated");
        assertEquals(newPageSize, builder.getPageSize(), "Page size should be updated");
        assertEquals(newResourceSearchPath1, builder.getResourceSearchPath1(), "Resource search path 1 should be updated");
        assertEquals(newResourceSearchPath2, builder.getResourceSearchPath2(), "Resource search path 2 should be updated");
        assertEquals(newAppliedFacets, builder.getAppliedFacetsJsonList(), "Applied facets should be updated");
        assertEquals(newDocumentTypes, builder.getDocumentTypeList(), "Document types should be updated");
    }

    @Test
    void testWithNullValues() {
        // Arrange & Act
        DocumentSearchBuilder builder = new DocumentSearchBuilder(
                null,
                null,
                null,
                0,
                0,
                null,
                null,
                new ArrayList<>(),
                new ArrayList<>()
        );

        // Assert
        assertNull(builder.getDocumentCategory(), "Document category should be null");
        assertNull(builder.getSearchText(), "Search text should be null");
        assertNull(builder.getSearchSortBy(), "Search sort by should be null");
        assertEquals(0, builder.getPageNumber(), "Page number should be 0");
        assertEquals(0, builder.getPageSize(), "Page size should be 0");
        assertNull(builder.getResourceSearchPath1(), "Resource search path 1 should be null");
        assertNull(builder.getResourceSearchPath2(), "Resource search path 2 should be null");
        assertTrue(builder.getAppliedFacetsJsonList().isEmpty(), "Applied facets should be null");
        assertTrue(builder.getDocumentTypeList().isEmpty(), "Document types should be null");
    }

    @Test
    void testWithEmptyLists() {
        // Arrange
        List<AppliedFacets> emptyFacets = new ArrayList<>();
        List<String> emptyDocTypes = new ArrayList<>();

        // Act
        DocumentSearchBuilder builder = new DocumentSearchBuilder(
                "Category",
                "search",
                "sort",
                1,
                10,
                "path1",
                "path2",
                emptyFacets,
                emptyDocTypes
        );

        // Assert
        assertNotNull(builder.getAppliedFacetsJsonList(), "Applied facets should not be null");
        assertTrue(builder.getAppliedFacetsJsonList().isEmpty(), "Applied facets should be empty");
        assertNotNull(builder.getDocumentTypeList(), "Document types should not be null");
        assertTrue(builder.getDocumentTypeList().isEmpty(), "Document types should be empty");
    }
}
