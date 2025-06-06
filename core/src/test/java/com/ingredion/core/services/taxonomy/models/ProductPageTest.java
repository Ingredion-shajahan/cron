package com.ingredion.core.services.taxonomy.models;

import com.day.cq.wcm.api.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductPageTest {

    private Page page;
    private Product product;
    private ProductPage productPage;

    @BeforeEach
    void setUp() {
        page = mock(Page.class);
        product = mock(Product.class);
        productPage = new ProductPage(page, product);
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals(page, productPage.getPage());
        assertEquals(product, productPage.getProduct());
    }

    @Test
    void testSetters() {
        Page newPage = mock(Page.class);
        Product newProduct = mock(Product.class);
        productPage.setPage(newPage);
        productPage.setProduct(newProduct);
        assertEquals(newPage, productPage.getPage());
        assertEquals(newProduct, productPage.getProduct());
    }

    @Test
    void testIsPublickDelegatesToProduct() {
        when(product.isPublick()).thenReturn(true);
        assertTrue(productPage.isPublick());
        when(product.isPublick()).thenReturn(false);
        assertFalse(productPage.isPublick());
    }

    @Test
    void testIsPublickReturnsFalseIfProductNull() {
        ProductPage pp = new ProductPage(page, null);
        assertFalse(pp.isPublick());
    }

    @Test
    void testGetBrand() {
        when(product.getBrand()).thenReturn("Adobe");
        assertEquals("Adobe", productPage.getBrand());
    }

    @Test
    void testGetBrandNullIfProductNull() {
        ProductPage pp = new ProductPage(page, null);
        assertNull(pp.getBrand());
    }

    @Test
    void testToString() {
        String s = productPage.toString();
        // The default toString includes class name and field values
        assertTrue(s.contains("ProductPage"));
        assertTrue(s.contains("page="));
        assertTrue(s.contains("product="));
    }
}

