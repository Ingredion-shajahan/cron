package com.ingredion.core.helpers;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.Rendition;
import com.google.common.net.MediaType;
import com.ingredion.core.bean.SdsDocumentView;
import com.ingredion.core.bean.TechnicalDocumentsView;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import com.ingredion.core.services.taxonomy.models.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IngredientAssetsTest {

    private IngredientAssets ingredientAssets;

    @Mock
    private IngredionAssetManager mockAssetManager;

    @Mock
    private Region mockRegion;

    @Mock
    private Product mockProduct;

    @Mock
    private SdsLocaleService mockSdsLocaleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ingredientAssets = new IngredientAssets();
    }

    @Test
    void testGetTechnicalDocumentAssets_WithValidData() {
        // Arrange
        List<TechnicalDocumentAsset> expectedAssets = new ArrayList<>();
        TechnicalDocumentAsset asset1 = mock(TechnicalDocumentAsset.class);
        TechnicalDocument technicalDocument1 = mock(TechnicalDocument.class);
        DocumentType documentType1 = mock(DocumentType.class);
        when(documentType1.isPublick()).thenReturn(true);
        when(technicalDocument1.getDocumentType()).thenReturn(documentType1);
        when(asset1.getTechnicalDocument()).thenReturn(technicalDocument1);
        expectedAssets.add(asset1);

        when(mockAssetManager.getTechnicalDocumentAssets(mockRegion, mockProduct)).thenReturn(expectedAssets);

        // Act
        List<TechnicalDocumentAsset> result = ingredientAssets.getTechnicalDocumentAssets(mockAssetManager, mockRegion, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 technical document asset");
        assertSame(asset1, result.get(0), "Should return the expected asset");
    }

    @Test
    void testGetTechnicalDocumentAssets_WithNullRegion() {
        // Act
        List<TechnicalDocumentAsset> result = ingredientAssets.getTechnicalDocumentAssets(mockAssetManager, null, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when region is null");
        verify(mockAssetManager, never()).getTechnicalDocumentAssets(any(), any());
    }

    @Test
    void testGetTechnicalDocumentAssets_WithNullProduct() {
        // Act
        List<TechnicalDocumentAsset> result = ingredientAssets.getTechnicalDocumentAssets(mockAssetManager, mockRegion, null);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when product is null");
        verify(mockAssetManager, never()).getTechnicalDocumentAssets(any(), any());
    }

    @Test
    void testGetTechnicalDocumentAssets_WithException() {
        // Arrange
        when(mockAssetManager.getTechnicalDocumentAssets(mockRegion, mockProduct)).thenThrow(new RuntimeException("Test exception"));

        // Act
        List<TechnicalDocumentAsset> result = ingredientAssets.getTechnicalDocumentAssets(mockAssetManager, mockRegion, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null even when exception occurs");
        assertTrue(result.isEmpty(), "Result should be empty when exception occurs");
    }

    @Test
    void testGetSelectedTechnicalDocumentAssets_WithValidData() {
        // Arrange
        List<String> assetIds = Arrays.asList("1", "2");
        
        List<TechnicalDocumentAsset> allAssets = new ArrayList<>();
        TechnicalDocumentAsset asset1 = mock(TechnicalDocumentAsset.class);
        TechnicalDocument technicalDocument1 = mock(TechnicalDocument.class);
        when(technicalDocument1.getId()).thenReturn(1);
        when(asset1.getTechnicalDocument()).thenReturn(technicalDocument1);
        allAssets.add(asset1);
        
        TechnicalDocumentAsset asset2 = mock(TechnicalDocumentAsset.class);
        TechnicalDocument technicalDocument2 = mock(TechnicalDocument.class);
        when(technicalDocument2.getId()).thenReturn(2);
        when(asset2.getTechnicalDocument()).thenReturn(technicalDocument2);
        allAssets.add(asset2);
        
        // Mock the getTechnicalDocumentAssets method
        IngredientAssets spyIngredientAssets = spy(ingredientAssets);
        doReturn(allAssets).when(spyIngredientAssets).getTechnicalDocumentAssets(mockAssetManager, mockRegion, mockProduct);

        // Act
        List<TechnicalDocumentAsset> result = spyIngredientAssets.getSelectedTechnicalDocumentAssets(mockAssetManager, assetIds, mockRegion, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.size(), "Should return 2 selected technical document assets");
    }

    @Test
    void testGetSdsDocumentAssets_WithValidData() {
        // Arrange
        List<SdsAsset> expectedAssets = new ArrayList<>();
        SdsAsset asset1 = mock(SdsAsset.class);
        expectedAssets.add(asset1);

        when(mockAssetManager.getSdsAssets(mockProduct)).thenReturn(expectedAssets);

        // Act
        List<SdsAsset> result = ingredientAssets.getSdsDocumentAssets(mockAssetManager, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 SDS document asset");
        assertSame(asset1, result.get(0), "Should return the expected asset");
    }

    @Test
    void testGetSdsDocumentAssets_WithNullProduct() {
        // Act
        List<SdsAsset> result = ingredientAssets.getSdsDocumentAssets(mockAssetManager, null);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when product is null");
        verify(mockAssetManager, never()).getSdsAssets(any());
    }

    @Test
    void testGetSdsDocumentAssets_WithException() {
        // Arrange
        when(mockAssetManager.getSdsAssets(mockProduct)).thenThrow(new RuntimeException("Test exception"));

        // Act
        List<SdsAsset> result = ingredientAssets.getSdsDocumentAssets(mockAssetManager, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null even when exception occurs");
        assertTrue(result.isEmpty(), "Result should be empty when exception occurs");
    }

    @Test
    void testGetSelectedSdsDocumentAssets_WithValidData() {
        // Arrange
        List<String> assetIds = Arrays.asList("1", "2");
        
        List<SdsAsset> allAssets = new ArrayList<>();
        SdsAsset asset1 = mock(SdsAsset.class);
        when(asset1.getId()).thenReturn(1);
        allAssets.add(asset1);
        
        SdsAsset asset2 = mock(SdsAsset.class);
        when(asset2.getId()).thenReturn(2);
        allAssets.add(asset2);
        
        // Mock the getSdsDocumentAssets method
        IngredientAssets spyIngredientAssets = spy(ingredientAssets);
        doReturn(allAssets).when(spyIngredientAssets).getSdsDocumentAssets(mockAssetManager, mockProduct);

        // Act
        List<SdsAsset> result = spyIngredientAssets.getSelectedSdsDocumentAssets(mockAssetManager, assetIds, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.size(), "Should return 2 selected SDS document assets");
    }

    @Test
    void testGetFileName() {
        // Arrange
        String expectedTitle = "Test Product";
        when(mockProduct.getTitle()).thenReturn(expectedTitle);

        // Act
        String result = ingredientAssets.getFileName(mockProduct);

        // Assert
        assertEquals(expectedTitle, result, "Should return the product title as file name");
    }


    void testGetOutputStream() throws IOException {
        // Arrange
        List<TechnicalDocumentAsset> technicalDocuments = new ArrayList<>();
        TechnicalDocumentAsset techAsset = mock(TechnicalDocumentAsset.class);
        when(techAsset.getName()).thenReturn("tech_doc.pdf");
        
        Asset techDamAsset = mock(Asset.class);
        Rendition techRendition = mock(Rendition.class);
        InputStream techStream = new ByteArrayInputStream("tech content".getBytes());
        when(techRendition.getStream()).thenReturn(techStream);
        when(techDamAsset.getOriginal()).thenReturn(techRendition);
        
        com.ingredion.core.services.taxonomy.models.SdsAsset techModelAsset = mock(com.ingredion.core.services.taxonomy.models.SdsAsset.class);
        when(techModelAsset.getAsset().getOriginal()).thenReturn(techRendition);
        when(techAsset.getAsset()).thenReturn(techModelAsset.getAsset());
        
        technicalDocuments.add(techAsset);
        
        List<SdsAsset> sdsDocuments = new ArrayList<>();
        SdsAsset sdsAsset = mock(SdsAsset.class);
        when(sdsAsset.getName()).thenReturn("sds_doc.pdf");
        
        Asset sdsDamAsset = mock(Asset.class);
        Rendition sdsRendition = mock(Rendition.class);
        InputStream sdsStream = new ByteArrayInputStream("sds content".getBytes());
        when(sdsRendition.getStream()).thenReturn(sdsStream);
        when(sdsDamAsset.getOriginal()).thenReturn(sdsRendition);
        
        com.ingredion.core.services.taxonomy.models.SdsAsset sdsModelAsset = mock(com.ingredion.core.services.taxonomy.models.SdsAsset.class);
        when(sdsModelAsset.getAsset().getOriginal()).thenReturn(sdsRendition);
        when(sdsAsset.getAsset()).thenReturn(sdsModelAsset.getAsset());
        
        sdsDocuments.add(sdsAsset);

        // Act
        byte[] result = ingredientAssets.getOutputStream(technicalDocuments, sdsDocuments);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.length > 0, "Result should contain data");
    }


    void testGetTechnicalDocumentAssetsViewList_WithValidData() {
        // Arrange
        List<TechnicalDocumentAsset> technicalDocumentAssets = new ArrayList<>();
        TechnicalDocumentAsset asset = mock(TechnicalDocumentAsset.class);
        
        TechnicalDocument technicalDocument = mock(TechnicalDocument.class);
        DocumentType documentType = mock(DocumentType.class);
        when(documentType.isPublick()).thenReturn(true);
        when(documentType.getDisplayName()).thenReturn("Data Sheet");
        when(technicalDocument.getDocumentType()).thenReturn(documentType);
        when(asset.getTechnicalDocument()).thenReturn(technicalDocument);
        
        when(asset.getMimeType()).thenReturn("application/pdf");
        when(asset.getPath()).thenReturn("/content/dam/test.pdf");
        when(asset.getMetadataValue("ingredion:id")).thenReturn("123");
        
        com.ingredion.core.services.taxonomy.models.SdsAsset modelAsset = mock(com.ingredion.core.services.taxonomy.models.SdsAsset.class);
        Rendition rendition = mock(Rendition.class);
        when(rendition.getSize()).thenReturn(1024L);
        when(modelAsset.getAsset().getOriginal()).thenReturn(rendition);
        when(asset.getAsset()).thenReturn(modelAsset.getAsset());
        
        technicalDocumentAssets.add(asset);
        
        when(mockAssetManager.getTechnicalDocumentAssets(mockRegion, mockProduct)).thenReturn(technicalDocumentAssets);

        // Act
        List<TechnicalDocumentsView> result = ingredientAssets.getTechnicalDocumentAssetsViewList(mockAssetManager, mockRegion, mockProduct);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 technical document view");
        assertEquals("Data Sheet", result.get(0).getDocumentType(), "Should have correct document type");
        assertEquals("PDF", result.get(0).getFormat(), "Should have correct format");
        assertEquals("1 KB", result.get(0).getSize(), "Should have correct size");
        assertEquals("/content/dam/test.pdf", result.get(0).getPath(), "Should have correct path");
        assertEquals("123", result.get(0).getId(), "Should have correct ID");
    }


    void testGetSdsAssetsViewList_WithValidData() {
        // Arrange
        List<SdsAsset> sdsAssets = new ArrayList<>();
        SdsAsset asset = mock(SdsAsset.class);
        
        Sds sds = mock(Sds.class);
        when(sds.getLanguageCode()).thenReturn("en");
        when(asset.getSds()).thenReturn(sds);
        
        when(asset.getPath()).thenReturn("/content/dam/sds.pdf");
        when(asset.getId()).thenReturn(123);
        
        com.ingredion.core.services.taxonomy.models.SdsAsset modelAsset = mock(com.ingredion.core.services.taxonomy.models.SdsAsset.class);
        Rendition rendition = mock(Rendition.class);
        when(rendition.getSize()).thenReturn(2048L);
        //when(modelAsset.getAsset().getOriginal()).thenReturn(rendition);
        //when(asset.getAsset()).thenReturn(modelAsset.getAsset());
        
        sdsAssets.add(asset);
        
        when(mockAssetManager.getSdsAssets(mockProduct)).thenReturn(sdsAssets);
        
        List<SdsLocale> sdsLocales = new ArrayList<>();
        SdsLocale locale = new SdsLocale("US", "English", "en");
        sdsLocales.add(locale);
        when(mockSdsLocaleService.getSdsLocales()).thenReturn(sdsLocales);

        // Act
        List<SdsDocumentView> result = ingredientAssets.getSdsAssetsViewList(mockAssetManager, mockProduct, mockSdsLocaleService);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1, result.size(), "Should return 1 SDS document view");
        assertEquals("2 KB", result.get(0).getSize(), "Should have correct size");
        assertEquals("/content/dam/sds.pdf", result.get(0).getPath(), "Should have correct path");
        assertEquals("123", result.get(0).getId(), "Should have correct ID");
        assertNotNull(result.get(0).getLocale(), "Should have locale");
        assertEquals("en", result.get(0).getLocale().getLanguageCode(), "Should have correct language code");
    }
}
