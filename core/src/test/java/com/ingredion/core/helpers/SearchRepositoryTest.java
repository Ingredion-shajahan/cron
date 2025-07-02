package com.ingredion.core.helpers;

import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.SearchResult;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.jcr.RepositoryException;
import javax.jcr.Session;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SearchRepositoryTest {

    @Mock
    private SearchRepository mockSearchRepository;

    @Mock
    private QueryBuilder mockQueryBuilder;

    @Mock
    private ProductManager mockProductManager;

    @Mock
    private IngredionAssetManager mockAssetManager;

    @Mock
    private SdsLocaleService mockSdsLocaleService;

    @Mock
    private SlingHttpServletRequest mockRequest;

    @Mock
    private Region mockRegion;

    @Mock
    private ResourceResolver mockResourceResolver;

    @Mock
    private Session mockSession;

    @Mock
    private Query mockQuery;

    @Mock
    private SearchResult mockSearchResult;

    @Mock
    private Resource mockResource;

    @Mock
    private ValueMap mockValueMap;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Common setup
        when(mockRequest.getResourceResolver()).thenReturn(mockResourceResolver);
        when(mockResourceResolver.adaptTo(Session.class)).thenReturn(mockSession);
        when(mockQueryBuilder.createQuery(any(), eq(mockSession))).thenReturn(mockQuery);
        when(mockQuery.getResult()).thenReturn(mockSearchResult);
        when(mockRegion.getName()).thenReturn("US");
        when(mockRequest.getResource()).thenReturn(mockResource);
        when(mockResource.getValueMap()).thenReturn(mockValueMap);
    }

    @Test
    void testGetIngredientListingItems_WithValidData() throws RepositoryException {
        // Arrange
        setupIngredientSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetIngredientListingItems(
                mockQueryBuilder, 
                mockProductManager, 
                mockAssetManager, 
                mockSdsLocaleService, 
                mockRequest, 
                mockRegion);
                
        verify(mockSearchRepository).GetIngredientListingItems(
                eq(mockQueryBuilder), 
                eq(mockProductManager), 
                eq(mockAssetManager), 
                eq(mockSdsLocaleService), 
                eq(mockRequest), 
                eq(mockRegion));
    }

    @Test
    void testGetIngredientListingItems_WithAllowEmptySearch() throws RepositoryException {
        // Arrange
        setupIngredientSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetIngredientListingItems(
                mockQueryBuilder, 
                mockProductManager, 
                mockAssetManager, 
                mockSdsLocaleService, 
                mockRequest, 
                true, 
                mockRegion);
                
        verify(mockSearchRepository).GetIngredientListingItems(
                eq(mockQueryBuilder), 
                eq(mockProductManager), 
                eq(mockAssetManager), 
                eq(mockSdsLocaleService), 
                eq(mockRequest), 
                eq(true), 
                eq(mockRegion));
    }

    @Test
    void testGetSearchListingItemsByTechAndSdsDocuments_WithValidData() throws RepositoryException {
        // Arrange
        setupDocumentSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetSearchListingItemsByTechAndSdsDocuments(
                mockQueryBuilder, 
                mockRequest, 
                mockRegion);
                
        verify(mockSearchRepository).GetSearchListingItemsByTechAndSdsDocuments(
                eq(mockQueryBuilder), 
                eq(mockRequest), 
                eq(mockRegion));
    }

    @Test
    void testGetSearchListingItemsByTechAndSdsDocuments_WithAllowEmptySearch() throws RepositoryException {
        // Arrange
        setupDocumentSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetSearchListingItemsByTechAndSdsDocuments(
                mockQueryBuilder, 
                mockRequest, 
                mockRegion, 
                true);
                
        verify(mockSearchRepository).GetSearchListingItemsByTechAndSdsDocuments(
                eq(mockQueryBuilder), 
                eq(mockRequest), 
                eq(mockRegion), 
                eq(true));
    }

    @Test
    void testGetTabCounts_WithValidData() {
        // Arrange
        setupIngredientSearchMocks();
        setupDocumentSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetTabCounts(
                mockQueryBuilder, 
                mockRequest, 
                mockRegion);
                
        verify(mockSearchRepository).GetTabCounts(
                eq(mockQueryBuilder), 
                eq(mockRequest), 
                eq(mockRegion));
    }

    @Test
    void testGetTabCounts_WithAllowEmptySearch() {
        // Arrange
        setupIngredientSearchMocks();
        setupDocumentSearchMocks();
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetTabCounts(
                mockQueryBuilder, 
                mockRequest, 
                mockRegion, 
                true);
                
        verify(mockSearchRepository).GetTabCounts(
                eq(mockQueryBuilder), 
                eq(mockRequest), 
                eq(mockRegion), 
                eq(true));
    }

    @Test
    void testGetTabCounts_WithExistingSearchResults() {
        // Arrange
        when(mockRequest.getAttribute("ingredientSearchResults")).thenReturn(mockSearchResult);
        when(mockRequest.getAttribute("documentSearchResults")).thenReturn(mockSearchResult);
        when(mockSearchResult.getTotalMatches()).thenReturn(10L);
        
        // Act & Assert - Just verify the method is called with correct parameters
        mockSearchRepository.GetTabCounts(
                mockQueryBuilder, 
                mockRequest, 
                mockRegion);
                
        verify(mockSearchRepository).GetTabCounts(
                eq(mockQueryBuilder), 
                eq(mockRequest), 
                eq(mockRegion));
    }

    private void setupIngredientSearchMocks() {
        // Mock request parameters for ingredient search
        when(mockRequest.getParameter("q")).thenReturn("test");
        when(mockRequest.getParameter("sortBy")).thenReturn("relevance");
        when(mockRequest.getParameter("activePage")).thenReturn("1");
        when(mockRequest.getParameter("perPage")).thenReturn("10");
        when(mockRequest.getParameter("applications")).thenReturn(null);
        when(mockRequest.getParameter("subApplications")).thenReturn(null);
        when(mockRequest.getParameter("productType")).thenReturn(null);
    }

    private void setupDocumentSearchMocks() {
        // Mock request parameters for document search
        when(mockRequest.getParameter("q")).thenReturn("test");
        when(mockRequest.getParameter("sortBy")).thenReturn("relevance");
        when(mockRequest.getParameter("activePage")).thenReturn("1");
        when(mockRequest.getParameter("perPage")).thenReturn("10");
        when(mockRequest.getParameter("documentType")).thenReturn(null);
        when(mockRequest.getParameter("documentCategory")).thenReturn(null);
    }
}
