package com.ingredion.core.services.taxonomy.models;

import com.adobe.cq.dam.cfm.ContentFragment;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Calendar;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductContentFragmentTest {

    @Mock
    private ContentFragment mockContentFragment;

    @Mock
    private Product mockProduct;

    @Mock
    private Resource mockResource;

    private ProductContentFragment productContentFragment;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testDefaultConstructor() {
        // Act
        productContentFragment = new ProductContentFragment();

        // Assert
        assertNull(productContentFragment.getCf(), "Content fragment should be null");
        assertNull(productContentFragment.getProduct(), "Product should be null");
        assertNull(productContentFragment.getCfResource(), "CF resource should be null");
    }

    @Test
    void testParameterizedConstructor() {
        // Act
        productContentFragment = new ProductContentFragment(mockContentFragment, mockProduct, mockResource);

        // Assert
        assertSame(mockContentFragment, productContentFragment.getCf(), "Content fragment should match");
        assertSame(mockProduct, productContentFragment.getProduct(), "Product should match");
        assertSame(mockResource, productContentFragment.getCfResource(), "CF resource should match");
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        productContentFragment = new ProductContentFragment();
        ContentFragment newContentFragment = mock(ContentFragment.class);
        Product newProduct = mock(Product.class);
        Resource newResource = mock(Resource.class);

        // Act
        productContentFragment.setPage(newContentFragment);
        productContentFragment.setProduct(newProduct);
        productContentFragment.setCfResource(newResource);

        // Assert
        assertSame(newContentFragment, productContentFragment.getCf(), "Content fragment should be updated");
        assertSame(newProduct, productContentFragment.getProduct(), "Product should be updated");
        assertSame(newResource, productContentFragment.getCfResource(), "CF resource should be updated");
    }

    @Test
    void testIsPublick_WithPublicProduct() {
        // Arrange
        when(mockProduct.isPublick()).thenReturn(true);
        productContentFragment = new ProductContentFragment(mockContentFragment, mockProduct, mockResource);

        // Act
        boolean result = productContentFragment.isPublick();

        // Assert
        assertTrue(result, "Should return true for public product");
        verify(mockProduct).isPublick();
    }

    @Test
    void testIsPublick_WithNonPublicProduct() {
        // Arrange
        when(mockProduct.isPublick()).thenReturn(false);
        productContentFragment = new ProductContentFragment(mockContentFragment, mockProduct, mockResource);

        // Act
        boolean result = productContentFragment.isPublick();

        // Assert
        assertFalse(result, "Should return false for non-public product");
        verify(mockProduct).isPublick();
    }

    @Test
    void testIsPublick_WithNullProduct() {
        // Arrange
        productContentFragment = new ProductContentFragment(mockContentFragment, null, mockResource);

        // Act
        boolean result = productContentFragment.isPublick();

        // Assert
        assertFalse(result, "Should return false for null product");
    }

    @Test
    void testGetBrand_WithValidProduct() {
        // Arrange
        String expectedBrand = "Test Brand";
        when(mockProduct.getBrand()).thenReturn(expectedBrand);
        productContentFragment = new ProductContentFragment(mockContentFragment, mockProduct, mockResource);

        // Act
        String result = productContentFragment.getBrand();

        // Assert
        assertEquals(expectedBrand, result, "Should return the product's brand");
        verify(mockProduct).getBrand();
    }

    @Test
    void testGetBrand_WithNullProduct() {
        // Arrange
        productContentFragment = new ProductContentFragment(mockContentFragment, null, mockResource);

        // Act
        String result = productContentFragment.getBrand();

        // Assert
        assertNull(result, "Should return null for null product");
    }

    @Test
    void testToString() {
        // Arrange
        productContentFragment = new ProductContentFragment(mockContentFragment, mockProduct, mockResource);

        // Act
        String result = productContentFragment.toString();

        // Assert
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("ProductPage"), "toString should contain class name");
        assertTrue(result.contains("cf="), "toString should contain content fragment info");
        assertTrue(result.contains("product="), "toString should contain product info");
    }

    @Test
    void testCompleteScenario() {
        // Arrange
        Calendar modified = Calendar.getInstance();
        Product realProduct = new Product(
                123, "Test Product", modified, 456,
                true, false,
                null, null, null,
                "Test Brand", "http://example.com", "Test Description",
                new String[]{"Family1"}, new String[]{"Type1"}, new String[]{"Country1"}, new String[]{"Platform1"}
        );
        
        // Act
        productContentFragment = new ProductContentFragment(mockContentFragment, realProduct, mockResource);
        
        // Assert
        assertTrue(productContentFragment.isPublick(), "Should be public");
        assertEquals("Test Brand", productContentFragment.getBrand(), "Brand should match");
        assertEquals(realProduct, productContentFragment.getProduct(), "Product should match");
        assertEquals(mockContentFragment, productContentFragment.getCf(), "Content fragment should match");
        assertEquals(mockResource, productContentFragment.getCfResource(), "Resource should match");
    }
}
