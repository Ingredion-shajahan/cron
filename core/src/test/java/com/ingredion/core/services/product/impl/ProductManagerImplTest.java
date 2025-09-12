package com.ingredion.core.services.product.impl;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.osgi.service.component.ComponentContext;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProductManagerImplTest {

    @Mock
    private QueryBuilder queryBuilder;

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private Session session;

    @Mock
    private Query query;

    @Mock
    private SearchResult searchResult;

    @Mock
    private Hit hit;

    @Mock
    private Resource resource;

    @Mock
    private Resource masterResource;
    @InjectMocks
    private ProductManagerImpl productManager;

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private IngredionSharePointService sharePointService;

    @Mock
    private Region mockRegion;

    @Mock
    private Resource cfFolderResource;

    @Mock
    private Resource cfResource;

    @Mock
    private Resource jcrContentResource;

    @Mock
    private Resource dataResource;

    @Mock
    private ValueMap valueMap;

    @Mock
    private ContentFragment contentFragment;
    private final String REGION = "na";
    private final String PRODUCT_ID = "123";
    private final String PRODUCT_NAME = "Test Product";
    private final String CF_NAME = "test-product";
    private final String CF_PATH = "/content/dam/content-fragments/products/na/test-product";

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Set up the resourceResolver field manually since it's initialized in the activate method
        Field resourceResolverField = ProductManagerImpl.class.getDeclaredField("resourceResolver");
        resourceResolverField.setAccessible(true);
        resourceResolverField.set(productManager, resourceResolver);

        // Set up the sharePointServices field manually
        Field sharePointServicesField = ProductManagerImpl.class.getDeclaredField("sharePointServices");
        sharePointServicesField.setAccessible(true);
        List<IngredionSharePointService> services = new ArrayList<>();
        services.add(sharePointService);
        sharePointServicesField.set(productManager, services);

        // Common setup
        when(mockRegion.getName()).thenReturn("US");
        when(sharePointService.getRegion()).thenReturn(mockRegion);
    }

    @Test
    void testGetProductPages() {
        // Arrange
        List<Application> applications = new ArrayList<>();
        Application app = mock(Application.class);
        applications.add(app);

        List<SubApplication> subApplications = new ArrayList<>();
        SubApplication subApp = mock(SubApplication.class);
        subApplications.add(subApp);

        List<Attribute> attributes = new ArrayList<>();
        Attribute attribute = mock(Attribute.class);
        attributes.add(attribute);

        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(subApplications);
        when(sharePointService.getAttributes()).thenReturn(attributes);

        // Mock resource hierarchy
        when(resourceResolver.getResource("/content/dam/content-fragments/products/US")).thenReturn(cfFolderResource);
        when(cfFolderResource.getChildren()).thenReturn(Collections.singletonList(cfResource));
        when(cfResource.getChild("jcr:content")).thenReturn(jcrContentResource);
        when(jcrContentResource.getValueMap()).thenReturn(valueMap);
        when(valueMap.get("contentFragment", Boolean.class)).thenReturn(true);
        when(jcrContentResource.getChild("data")).thenReturn(dataResource);
        when(dataResource.getChild("master")).thenReturn(masterResource);
        when(masterResource.getValueMap()).thenReturn(valueMap);
        when(dataResource.adaptTo(ContentFragment.class)).thenReturn(contentFragment);

        // Mock product data
        when(valueMap.get("id", Integer.class)).thenReturn(123);
        when(valueMap.get("productName", String.class)).thenReturn("Test Product");
        when(valueMap.get("taxonomyId", Integer.class)).thenReturn(456);
        when(valueMap.get("public", false)).thenReturn(true);
        when(valueMap.get("extranet", false)).thenReturn(false);
        when(valueMap.get("brand", String.class)).thenReturn("Test Brand");
        when(valueMap.get("description", String.class)).thenReturn("Test Description");
        when(valueMap.get("applicationIds", String[].class)).thenReturn(new String[]{"1"});
        when(valueMap.get("subApplicationIds", String[].class)).thenReturn(new String[]{"2"});
        when(valueMap.get("attributeIds", String[].class)).thenReturn(new String[]{"3"});
        when(valueMap.get("productFamily", String[].class)).thenReturn(new String[]{"Family1"});
        when(valueMap.get("productType", String[].class)).thenReturn(new String[]{"Type1"});
        when(valueMap.get("country", String[].class)).thenReturn(new String[]{"Country1"});
        when(valueMap.get("growthPlatform", String[].class)).thenReturn(new String[]{"Platform1"});

        // Mock list items
        when(app.getId()).thenReturn(1);
        when(subApp.getId()).thenReturn(2);
        when(attribute.getId()).thenReturn(3);

        // Act
        List<ProductContentFragment> result = productManager.getProductPages(mockRegion);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 product content fragment");
        
        ProductContentFragment productCF = result.get(0);
        assertNotNull(productCF.getProduct(), "Product should not be null");
        assertEquals("Test Product", productCF.getProduct().getTitle(), "Product title should match");
        assertEquals(123, productCF.getProduct().getId(), "Product ID should match");
        assertEquals(456, productCF.getProduct().getTaxonomyId(), "Product taxonomy ID should match");
        assertTrue(productCF.getProduct().isPublick(), "Product should be public");
        assertFalse(productCF.getProduct().isExtranet(), "Product should not be extranet");
        assertEquals("Test Brand", productCF.getProduct().getBrand(), "Product brand should match");
        assertEquals("Test Description", productCF.getProduct().getDescription(), "Product description should match");
        
        // Verify interactions
        verify(resourceResolver).refresh();
        // Note: The implementation reads from content fragments, not SharePoint services
        verify(resourceResolver, atLeastOnce()).getResource(anyString());
    }


    void testGetProductPages_WithNullRegion() {
        // Act
        List<ProductContentFragment> result = productManager.getProductPages(null);

        // Assert
        assertNotNull(result, "Result should not be null even with null region");
        assertTrue(result.isEmpty(), "Result should be empty with null region");
        
        // Verify interactions
        verify(resourceResolver).refresh();
        verify(sharePointService, never()).getApplications();
    }

    @Test
    void testGetProductPages_WithNullCfFolder() {
        // Arrange
        when(resourceResolver.getResource(anyString())).thenReturn(null);

        // Act
        List<ProductContentFragment> result = productManager.getProductPages(mockRegion);

        // Assert
        assertNotNull(result, "Result should not be null even with null CF folder");
        assertTrue(result.isEmpty(), "Result should be empty with null CF folder");
    }

    @Test
    void testGetProductPages_WithNullJcrContent() {
        // Arrange
        when(resourceResolver.getResource("/content/dam/content-fragments/products/US")).thenReturn(cfFolderResource);
        when(cfFolderResource.getChildren()).thenReturn(Collections.singletonList(cfResource));
        when(cfResource.getChild("jcr:content")).thenReturn(null);

        // Act
        List<ProductContentFragment> result = productManager.getProductPages(mockRegion);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty with null jcr:content");
    }

    @Test
    void testGetProductPages_WithNonContentFragment() {
        // Arrange
        when(resourceResolver.getResource("/content/dam/content-fragments/products/US")).thenReturn(cfFolderResource);
        when(cfFolderResource.getChildren()).thenReturn(Collections.singletonList(cfResource));
        when(cfResource.getChild("jcr:content")).thenReturn(jcrContentResource);
        when(jcrContentResource.getValueMap()).thenReturn(valueMap);
        when(valueMap.get("contentFragment", Boolean.class)).thenReturn(false);

        // Act
        List<ProductContentFragment> result = productManager.getProductPages(mockRegion);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty with non-content fragment");
    }

    @Test
    void testGetProductPages_WithNullDataResource() {
        // Arrange
        when(resourceResolver.getResource("/content/dam/content-fragments/products/US")).thenReturn(cfFolderResource);
        when(cfFolderResource.getChildren()).thenReturn(Collections.singletonList(cfResource));
        when(cfResource.getChild("jcr:content")).thenReturn(jcrContentResource);
        when(jcrContentResource.getValueMap()).thenReturn(valueMap);
        when(valueMap.get("contentFragment", Boolean.class)).thenReturn(true);
        when(jcrContentResource.getChild("data")).thenReturn(null);

        // Act
        List<ProductContentFragment> result = productManager.getProductPages(mockRegion);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty with null data resource");
    }

    @Test
    void testCommit() throws PersistenceException {
        // Act
        productManager.commit();

        // Assert
        verify(resourceResolver).commit();
    }

    @Test
    void testCommit_WithException() throws PersistenceException {
        // Arrange
        doThrow(new RuntimeException("Test exception")).when(resourceResolver).commit();

        // Act - should not throw exception
        productManager.commit();

        // Assert
        verify(resourceResolver).commit();
    }

    @Test
    void testRevert() {
        // Act
        productManager.revert();

        // Assert
        verify(resourceResolver).revert();
    }

    @Test
    void testActivate() throws Exception {
        // Arrange
        ProductManagerImpl newProductManager = new ProductManagerImpl();
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "productPageManager");
        
        when(resourceResolverFactory.getServiceResourceResolver(eq(authInfo))).thenReturn(resourceResolver);
        
        // Use reflection to inject the mocked resourceResolverFactory
        Field resourceResolverFactoryField = ProductManagerImpl.class.getDeclaredField("resourceResolverFactory");
        resourceResolverFactoryField.setAccessible(true);
        resourceResolverFactoryField.set(newProductManager, resourceResolverFactory);
        
        // Act
        newProductManager.activate();
        
        // Assert
        verify(resourceResolverFactory).getServiceResourceResolver(eq(authInfo));
        
        // Verify that resourceResolver was set
        Field resourceResolverField = ProductManagerImpl.class.getDeclaredField("resourceResolver");
        resourceResolverField.setAccessible(true);
        assertSame(resourceResolver, resourceResolverField.get(newProductManager));
    }

    @Test
    void testDeactivate() {
        // Arrange
        when(resourceResolver.isLive()).thenReturn(true);
        
        // Act
        productManager.deactivate();
        
        // Assert
        verify(resourceResolver).close();
    }

    @Test
    void testDeactivate_WithNonLiveResolver() {
        // Arrange
        when(resourceResolver.isLive()).thenReturn(false);
        
        // Act
        productManager.deactivate();
        
        // Assert
        verify(resourceResolver, never()).close();
    }

    @Test
    void testGetProduct_WithNoResults() throws RepositoryException {
        // Setup
        when(request.getResourceResolver()).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(queryBuilder.createQuery(any(), eq(session))).thenReturn(query);
        when(query.getResult()).thenReturn(searchResult);

        List<Hit> hits = new ArrayList<>();
        when(searchResult.getHits()).thenReturn(hits);

        // Execute
        ProductSummary result = productManager.getProduct(REGION, PRODUCT_ID, queryBuilder, request);

        // Verify
        assertNull(result);
    }



    @Test
    void testGetProducts_WithNoResults() throws RepositoryException {
        // Setup
        when(request.getResourceResolver()).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(queryBuilder.createQuery(any(), eq(session))).thenReturn(query);
        when(query.getResult()).thenReturn(searchResult);

        List<Hit> hits = new ArrayList<>();
        when(searchResult.getHits()).thenReturn(hits);

        // Execute
        List<ProductSummary> results = productManager.getProducts(REGION, PRODUCT_ID, queryBuilder, request);

        // Verify
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }


    @Test
    void testMapResourceToProductSummary_WithValidResource() throws Exception {
        // Setup
        when(resource.getPath()).thenReturn(CF_PATH);
        when(resource.getName()).thenReturn(CF_NAME);
        when(resource.getChild("jcr:content/data/master")).thenReturn(masterResource);
        when(masterResource.getValueMap()).thenReturn(valueMap);
        when(valueMap.get("id", Integer.class)).thenReturn(Integer.valueOf(PRODUCT_ID));
        when(valueMap.get("productName", String.class)).thenReturn(PRODUCT_NAME);

        // Use reflection to access the private method
        java.lang.reflect.Method mapResourceMethod = ProductManagerImpl.class.getDeclaredMethod(
                "mapResourceToProductSummary", Resource.class);
        mapResourceMethod.setAccessible(true);

        // Execute the private method using reflection
        ProductSummary result = (ProductSummary) mapResourceMethod.invoke(productManager, resource);

        // Verify
        assertNotNull(result);
        assertEquals(Integer.valueOf(PRODUCT_ID), result.getId());
        assertEquals(PRODUCT_NAME, result.getName());
        assertEquals(CF_NAME, result.getCfName());
        assertEquals(CF_PATH, result.getCfPath());
    }

    @Test
    void testMapResourceToProductSummary_WithNullResource() throws Exception {
        // Use reflection to access the private method
        java.lang.reflect.Method mapResourceMethod = ProductManagerImpl.class.getDeclaredMethod(
                "mapResourceToProductSummary", Resource.class);
        mapResourceMethod.setAccessible(true);

        // Execute the private method using reflection
        ProductSummary result = (ProductSummary) mapResourceMethod.invoke(productManager, (Resource)null);

        // Verify
        assertNull(result);
    }

    @Test
    void testMapResourceToProductSummary_WithNullMasterResource() throws Exception {
        // Setup
        when(resource.getChild("jcr:content/data/master")).thenReturn(null);

        // Use reflection to access the private method
        java.lang.reflect.Method mapResourceMethod = ProductManagerImpl.class.getDeclaredMethod(
                "mapResourceToProductSummary", Resource.class);
        mapResourceMethod.setAccessible(true);

        // Execute the private method using reflection
        ProductSummary result = (ProductSummary) mapResourceMethod.invoke(productManager, resource);

        // Verify
        assertNull(result);
    }
}
