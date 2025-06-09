package com.ingredion.core.servlets;

import com.day.cq.dam.api.Asset;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.SdsAsset;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.ServletException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImporterSdsDocumentsServletTest {

    @Mock
    private IngredionAssetManager assetManager;

    @Mock
    private SdsLocaleService sdsLocaleService;

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private SlingHttpServletResponse response;

    @Mock
    private Asset asset;

    @InjectMocks
    private ImporterSdsDocumentsServlet servlet;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeEach
    void setUp() throws Exception {
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        
        lenient().when(response.getWriter()).thenReturn(printWriter);
    }

    @Test
    void testDoGet() throws IOException, ServletException {
        // Setup
        List<SdsLocale> mockLocales = createMockSdsLocales();
        List<SdsAsset> mockAssets = createMockSdsAssets();
        
        when(sdsLocaleService.getSdsLocales()).thenReturn(mockLocales);
        when(assetManager.getSdsAssets()).thenReturn(mockAssets);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(sdsLocaleService).getSdsLocales();
        verify(assetManager).getSdsAssets();
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
        assertTrue(jsonOutput.contains("\"path\""), "JSON should contain path field");
        assertTrue(jsonOutput.contains("\"productName\""), "JSON should contain productName field");
        assertTrue(jsonOutput.contains("\"productNumber\""), "JSON should contain productNumber field");
        assertTrue(jsonOutput.contains("\"region\""), "JSON should contain region field");
        assertTrue(jsonOutput.contains("\"language\""), "JSON should contain language field");
        assertTrue(jsonOutput.contains("Test Product 1"), "JSON should contain product name");
        assertTrue(jsonOutput.contains("North America"), "JSON should contain region name");
        assertTrue(jsonOutput.contains("English"), "JSON should contain language name");
    }

    @Test
    void testDoGet_NoLocalesFound() throws IOException, ServletException {
        // Setup
        List<SdsLocale> emptyLocales = new ArrayList<>();
        List<SdsAsset> mockAssets = createMockSdsAssets();
        
        when(sdsLocaleService.getSdsLocales()).thenReturn(emptyLocales);
        when(assetManager.getSdsAssets()).thenReturn(mockAssets);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(sdsLocaleService).getSdsLocales();
        verify(assetManager).getSdsAssets();
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"region\":\"\""), "Region should be empty when no locale is found");
        assertTrue(jsonOutput.contains("\"language\":\"\""), "Language should be empty when no locale is found");
    }

    @Test
    void testDoGet_NoAssetsFound() throws IOException, ServletException {
        // Setup
        List<SdsLocale> mockLocales = createMockSdsLocales();
        List<SdsAsset> emptyAssets = new ArrayList<>();
        
        when(sdsLocaleService.getSdsLocales()).thenReturn(mockLocales);
        when(assetManager.getSdsAssets()).thenReturn(emptyAssets);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(sdsLocaleService).getSdsLocales();
        verify(assetManager).getSdsAssets();
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\":[]"), "Data should be an empty array when no assets are found");
    }

    @Test
    void testDoGet_WithException() throws IOException {
        // Setup
        when(sdsLocaleService.getSdsLocales()).thenThrow(new RuntimeException("Test exception"));
        
        // Execute and verify
        assertThrows(RuntimeException.class, () -> servlet.doGet(request, response));
    }

    @Test
    void testSetAssetManager_UsingReflection() throws Exception {
        // Create a new instance of the servlet
        ImporterSdsDocumentsServlet newServlet = new ImporterSdsDocumentsServlet();
        
        // Create a mock asset manager
        IngredionAssetManager mockManager = mock(IngredionAssetManager.class);
        
        // Use reflection to set the private field
        Field field = ImporterSdsDocumentsServlet.class.getDeclaredField("assetManager");
        field.setAccessible(true);
        field.set(newServlet, mockManager);
        
        // Verify the field was set correctly
        assertEquals(mockManager, field.get(newServlet), "Field should be set to mock manager");
    }

    @Test
    void testSetSdsLocaleService_UsingReflection() throws Exception {
        // Create a new instance of the servlet
        ImporterSdsDocumentsServlet newServlet = new ImporterSdsDocumentsServlet();
        
        // Create a mock locale service
        SdsLocaleService mockService = mock(SdsLocaleService.class);
        
        // Use reflection to set the private field
        Field field = ImporterSdsDocumentsServlet.class.getDeclaredField("sdsLocaleService");
        field.setAccessible(true);
        field.set(newServlet, mockService);
        
        // Verify the field was set correctly
        assertEquals(mockService, field.get(newServlet), "Field should be set to mock service");
    }

    @Test
    void testDoGetWithNullAssetPath() throws IOException, ServletException {
        // Setup
        List<SdsLocale> mockLocales = createMockSdsLocales();
        List<SdsAsset> mockAssets = new ArrayList<>();
        
        // Create an asset with null path
        SdsAsset assetWithNullPath = createMockSdsAsset(null, "Test Product Null", "PN123", "en");
        mockAssets.add(assetWithNullPath);
        
        when(sdsLocaleService.getSdsLocales()).thenReturn(mockLocales);
        when(assetManager.getSdsAssets()).thenReturn(mockAssets);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(sdsLocaleService).getSdsLocales();
        verify(assetManager).getSdsAssets();
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"path\":null"), "JSON should contain null path");
    }

    // Helper methods to create mock data
    private List<SdsLocale> createMockSdsLocales() {
        List<SdsLocale> locales = new ArrayList<>();
        locales.add(new SdsLocale("North America", "English", "en"));
        locales.add(new SdsLocale("Europe", "French", "fr"));
        locales.add(new SdsLocale("Asia", "Japanese", "ja"));
        return locales;
    }
    
    private List<SdsAsset> createMockSdsAssets() {
        List<SdsAsset> assets = new ArrayList<>();
        assets.add(createMockSdsAsset("/content/dam/sds/product1.pdf", "Test Product 1", "PN001", "en"));
        assets.add(createMockSdsAsset("/content/dam/sds/product2.pdf", "Test Product 2", "PN002", "fr"));
        assets.add(createMockSdsAsset("/content/dam/sds/product3.pdf", "Test Product 3", "PN003", "ja"));
        return assets;
    }
    
    private SdsAsset createMockSdsAsset(String path, String productName, String productNumber, String languageCode) {
        Asset mockAsset = mock(Asset.class);
        when(mockAsset.getPath()).thenReturn(path);
        
        Calendar lastModified = Calendar.getInstance();
        Sds sds = new Sds(123, productNumber, productName, languageCode, lastModified);
        
        SdsAsset sdsAsset = new SdsAsset(mockAsset, sds);
        return sdsAsset;
    }
}
