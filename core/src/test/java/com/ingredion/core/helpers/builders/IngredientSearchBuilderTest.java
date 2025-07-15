package com.ingredion.core.helpers.builders;

import com.ingredion.core.bean.AppliedFacets;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class IngredientSearchBuilderTest {

    @Test
    void testConstructorAndGetters() {
        // Arrange
        String searchText = "starch";
        String searchSortBy = "relevance";
        int pageNumber = 1;
        int pageSize = 10;
        String ingredientSearchPath = "/content/ingredients/path";
        List<String> applicationIdList = Arrays.asList("app1", "app2");
        List<AppliedFacets> appliedFacets = new ArrayList<>();
        appliedFacets.add(new AppliedFacets("Region", "EMEA", 5, "region"));
        List<String> subApplicationIdList = Arrays.asList("subapp1", "subapp2");
        List<String> productTypeList = Arrays.asList("type1", "type2");

        // Act
        IngredientSearchBuilder builder = new IngredientSearchBuilder(
                searchText,
                searchSortBy,
                pageNumber,
                pageSize,
                ingredientSearchPath,
                applicationIdList,
                appliedFacets,
                subApplicationIdList,
                productTypeList
        );

        // Assert
        assertEquals(searchText, builder.getSearchText(), "Search text should match");
        assertEquals(searchSortBy, builder.getSearchSortBy(), "Search sort by should match");
        assertEquals(pageNumber, builder.getPageNumber(), "Page number should match");
        assertEquals(pageSize, builder.getPageSize(), "Page size should match");
        assertEquals(ingredientSearchPath, builder.getIngredientSearchPath(), "Ingredient search path should match");
        assertEquals(applicationIdList, builder.getApplicationIdList(), "Application ID list should match");
        assertEquals(appliedFacets, builder.getAppliedFacetsJsonList(), "Applied facets should match");
        assertEquals(subApplicationIdList, builder.getSubApplicationIdList(), "Sub application ID list should match");
        assertEquals(productTypeList, builder.getProductTypeList(), "Product type list should match");
    }

    @Test
    void testSetters() {
        // Arrange
        IngredientSearchBuilder builder = new IngredientSearchBuilder(
                "initial",
                "initial",
                0,
                0,
                "initial",
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        String newSearchText = "modified search";
        String newSearchSortBy = "name";
        int newPageNumber = 2;
        int newPageSize = 20;
        String newIngredientSearchPath = "/content/ingredients/new-path";
        List<String> newApplicationIdList = Arrays.asList("newapp1", "newapp2");
        List<AppliedFacets> newAppliedFacets = new ArrayList<>();
        newAppliedFacets.add(new AppliedFacets("Category", "Food", 10, "category"));
        List<String> newSubApplicationIdList = Arrays.asList("newsubapp1", "newsubapp2");
        List<String> newProductTypeList = Arrays.asList("newtype1", "newtype2");

        // Act
        builder.setSearchText(newSearchText);
        builder.setSearchSortBy(newSearchSortBy);
        builder.setPageNumber(newPageNumber);
        builder.setPageSize(newPageSize);
        builder.setIngredientSearchPath(newIngredientSearchPath);
        builder.setApplicationIdList(newApplicationIdList);
        builder.setAppliedFacetsJsonList(newAppliedFacets);
        builder.setSubApplicationIdList(newSubApplicationIdList);
        builder.setProductTypeList(newProductTypeList);

        // Assert
        assertEquals(newSearchText, builder.getSearchText(), "Search text should be updated");
        assertEquals(newSearchSortBy, builder.getSearchSortBy(), "Search sort by should be updated");
        assertEquals(newPageNumber, builder.getPageNumber(), "Page number should be updated");
        assertEquals(newPageSize, builder.getPageSize(), "Page size should be updated");
        assertEquals(newIngredientSearchPath, builder.getIngredientSearchPath(), "Ingredient search path should be updated");
        assertEquals(newApplicationIdList, builder.getApplicationIdList(), "Application ID list should be updated");
        assertEquals(newAppliedFacets, builder.getAppliedFacetsJsonList(), "Applied facets should be updated");
        assertEquals(newSubApplicationIdList, builder.getSubApplicationIdList(), "Sub application ID list should be updated");
        assertEquals(newProductTypeList, builder.getProductTypeList(), "Product type list should be updated");
    }

    @Test
    void testWithNullValues() {
        // Arrange & Act
        IngredientSearchBuilder builder = new IngredientSearchBuilder(
                null,
                null,
                0,
                0,
                null,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        // Assert
        assertNull(builder.getSearchText(), "Search text should be null");
        assertNull(builder.getSearchSortBy(), "Search sort by should be null");
        assertEquals(0, builder.getPageNumber(), "Page number should be 0");
        assertEquals(0, builder.getPageSize(), "Page size should be 0");
        assertNull(builder.getIngredientSearchPath(), "Ingredient search path should be null");
        assertTrue(builder.getApplicationIdList().isEmpty(), "Application ID list should be null");
        assertTrue(builder.getAppliedFacetsJsonList().isEmpty(), "Applied facets should be null");
        assertTrue(builder.getSubApplicationIdList().isEmpty(), "Sub application ID list should be null");
        assertTrue(builder.getProductTypeList().isEmpty(), "Product type list should be null");
    }

    @Test
    void testWithEmptyLists() {
        // Arrange
        List<String> emptyAppIds = new ArrayList<>();
        List<AppliedFacets> emptyFacets = new ArrayList<>();
        List<String> emptySubAppIds = new ArrayList<>();
        List<String> emptyProductTypes = new ArrayList<>();

        // Act
        IngredientSearchBuilder builder = new IngredientSearchBuilder(
                "search",
                "sort",
                1,
                10,
                "path",
                emptyAppIds,
                emptyFacets,
                emptySubAppIds,
                emptyProductTypes
        );

        // Assert
        assertNotNull(builder.getApplicationIdList(), "Application ID list should not be null");
        assertTrue(builder.getApplicationIdList().isEmpty(), "Application ID list should be empty");
        assertNotNull(builder.getAppliedFacetsJsonList(), "Applied facets should not be null");
        assertTrue(builder.getAppliedFacetsJsonList().isEmpty(), "Applied facets should be empty");
        assertNotNull(builder.getSubApplicationIdList(), "Sub application ID list should not be null");
        assertTrue(builder.getSubApplicationIdList().isEmpty(), "Sub application ID list should be empty");
        assertNotNull(builder.getProductTypeList(), "Product type list should not be null");
        assertTrue(builder.getProductTypeList().isEmpty(), "Product type list should be empty");
    }
}
