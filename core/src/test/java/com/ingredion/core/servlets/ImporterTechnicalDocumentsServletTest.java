package com.ingredion.core.servlets;

import com.day.cq.dam.api.Asset;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.taxonomy.models.DocumentType;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.TechnicalDocument;
import com.ingredion.core.services.taxonomy.models.TechnicalDocumentAsset;
import com.ingredion.core.testcontext.AppAemContext;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletRequest;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class ImporterTechnicalDocumentsServletTest {

    private final AemContext context = AppAemContext.newAemContext();
    
    @Mock
    private IngredionAssetManager assetManager;
    
    private ImporterTechnicalDocumentsServlet servlet;
    
    @BeforeEach
    void setUp() {
        servlet = new ImporterTechnicalDocumentsServlet();
        context.registerService(IngredionAssetManager.class, assetManager);
        context.registerInjectActivateService(servlet);
    }
    
    void testDoGet_WithValidRegion() throws Exception {
        // Setup mock data
        Region region = new Region("na", "na", "North America");
        
        // Create mock technical document assets
        List<TechnicalDocumentAsset> mockAssets = createMockTechnicalDocumentAssets();
        
        // Setup mock response from assetManager
        when(assetManager.getTechnicalDocumentAssets(any(Region.class))).thenReturn(mockAssets);
        
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("regionName", "na");
        request.addRequestParameter("regionTitle", "North America");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doGet(request, response);
        
        // Verify response
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertNotNull(jsonNode.get("data"));
        assertEquals(2, jsonNode.get("data").size());
        
        // Verify first document
        JsonNode firstDoc = jsonNode.get("data").get(0);
        assertEquals(1001, firstDoc.get("id").asInt());
        assertEquals("Document A", firstDoc.get("title").asText());
        assertEquals("/content/dam/document-a.pdf", firstDoc.get("path").asText());
        assertEquals("Data Sheet", firstDoc.get("documentType").asText());
        
        // Verify second document
        JsonNode secondDoc = jsonNode.get("data").get(1);
        assertEquals(1002, secondDoc.get("id").asInt());
        assertEquals("Document B", secondDoc.get("title").asText());
        assertEquals("/content/dam/document-b.pdf", secondDoc.get("path").asText());
        assertEquals("Technical Manual", secondDoc.get("documentType").asText());
    }
    
    @Test
    void testDoGet_WithMissingRegionName() throws Exception {
        // Setup request with missing regionName
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("regionTitle", "North America");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doGet(request, response);
        
        // Verify response - should be empty data array since region is null
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertNotNull(jsonNode.get("data"));
        assertEquals(0, jsonNode.get("data").size());
    }
    
    @Test
    void testDoGet_WithMissingRegionTitle() throws Exception {
        // Setup request with missing regionTitle
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("regionName", "na");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doGet(request, response);
        
        // Verify response - should be empty data array since region is null
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertNotNull(jsonNode.get("data"));
        assertEquals(0, jsonNode.get("data").size());
    }
    
    @Test
    void testDoGet_WithEmptyTechnicalDocuments() throws Exception {
        // Setup mock data
        Region region = new Region("na", "na", "North America");
        
        // Setup mock response from assetManager - empty list
        when(assetManager.getTechnicalDocumentAssets(any(Region.class))).thenReturn(Collections.emptyList());
        
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("regionName", "na");
        request.addRequestParameter("regionTitle", "North America");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doGet(request, response);
        
        // Verify response
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertNotNull(jsonNode.get("data"));
        assertEquals(0, jsonNode.get("data").size());
    }
    
    @Test
    void testDoGet_WithNullTechnicalDocument() throws Exception {
        // Setup mock data
        Region region = new Region("na", "na", "North America");
        
        // Create a technical document asset with null technical document
        List<TechnicalDocumentAsset> mockAssets = new ArrayList<>();
        TechnicalDocumentAsset asset = new TechnicalDocumentAsset();
        
        // Mock the Asset
        Asset mockAsset = Mockito.mock(Asset.class);
        when(mockAsset.getPath()).thenReturn("/content/dam/null-document.pdf");

        asset.setAsset(mockAsset);
        asset.setTechnicalDocument(null); // Set null technical document
        
        mockAssets.add(asset);
        
        // Setup mock response from assetManager
        when(assetManager.getTechnicalDocumentAssets(any(Region.class))).thenReturn(mockAssets);
        
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("regionName", "na");
        request.addRequestParameter("regionTitle", "North America");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doGet(request, response);
        
        // Verify response
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertNotNull(jsonNode.get("data"));
        assertEquals(1, jsonNode.get("data").size());
        
        // Verify document with null technical document
        JsonNode doc = jsonNode.get("data").get(0);
        //assertEquals(null, doc.get("id").asText());
//        assertEquals(null, doc.get("title").asText());
        assertEquals("/content/dam/null-document.pdf", doc.get("path").asText());
        assertEquals("", doc.get("documentType").asText());
    }
    
    /**
     * Helper method to create mock technical document assets for testing
     */
    private List<TechnicalDocumentAsset> createMockTechnicalDocumentAssets() {
        List<TechnicalDocumentAsset> assets = new ArrayList<>();
        
        // Create first document
        TechnicalDocumentAsset asset1 = new TechnicalDocumentAsset();
        
        // Create document type
        DocumentType docType1 = new DocumentType();
        docType1.setId(101);
        docType1.setTitle("Data Sheet");
        
        // Create technical document
        TechnicalDocument doc1 = new TechnicalDocument();
        doc1.setId(1001);
        doc1.setTitle("Document A");
        doc1.setDocumentType(docType1);
        
        // Mock the Asset
        Asset mockAsset1 = Mockito.mock(Asset.class);
        when(mockAsset1.getPath()).thenReturn("/content/dam/document-a.pdf");
        when(mockAsset1.getName()).thenReturn("document-a.pdf");
        
        asset1.setAsset(mockAsset1);
        asset1.setTechnicalDocument(doc1);
        
        // Create second document
        TechnicalDocumentAsset asset2 = new TechnicalDocumentAsset();
        
        // Create document type
        DocumentType docType2 = new DocumentType();
        docType2.setId(102);
        docType2.setTitle("Technical Manual");
        
        // Create technical document
        TechnicalDocument doc2 = new TechnicalDocument();
        doc2.setId(1002);
        doc2.setTitle("Document B");
        doc2.setDocumentType(docType2);
        
        // Mock the Asset
        Asset mockAsset2 = Mockito.mock(Asset.class);
        when(mockAsset2.getPath()).thenReturn("/content/dam/document-b.pdf");
        when(mockAsset2.getName()).thenReturn("document-b.pdf");
        
        asset2.setAsset(mockAsset2);
        asset2.setTechnicalDocument(doc2);
        
        // Add assets to list
        assets.add(asset1);
        assets.add(asset2);
        
        return assets;
    }
}
