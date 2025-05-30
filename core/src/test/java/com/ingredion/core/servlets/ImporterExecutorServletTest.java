package com.ingredion.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingredion.core.services.executor.ImporterExecutorService;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.testcontext.AppAemContext;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletRequest;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class ImporterExecutorServletTest {

    private final AemContext context = AppAemContext.newAemContext();
    
    @Mock
    private ImporterExecutorService executorService;
    
    @Captor
    private ArgumentCaptor<ImporterOptions> optionsCaptor;
    
    private ImporterExecutorServlet servlet;
    
    @BeforeEach
    void setUp() {
        servlet = new ImporterExecutorServlet();
        
        // Register the mock service
        context.registerService(ImporterExecutorService.class, executorService);
        
        // Register and activate the servlet
        context.registerInjectActivateService(servlet);
    }
    
    @Test
    void testDoPost_SuccessfulExecution() throws Exception {
        // Setup request with import options
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        request.addRequestParameter("options", "sds");
        request.addRequestParameter("options", "force");
        request.addRequestParameter("assetLimit", "100");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify the executor service was called with correct options
        verify(executorService).runImport(optionsCaptor.capture());
        ImporterOptions capturedOptions = optionsCaptor.getValue();
        
        assertTrue(capturedOptions.isTechnicalDocuments());
        assertTrue(capturedOptions.isSds());
        assertTrue(capturedOptions.isForce());
        assertEquals(100, capturedOptions.getAssetLimit());
        
        // Verify response
        assertEquals(200, response.getStatus());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertEquals("success", jsonNode.get("status").asText());
    }
    
    @Test
    void testDoPost_WithIOException() throws Exception {
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Setup mock to throw RuntimeException that simulates an IOException
        doThrow(new RuntimeException("I/O error: Network error")).when(executorService).runImport(any(ImporterOptions.class));
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify response
        assertEquals(500, response.getStatus());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertEquals("error", jsonNode.get("status").asText());
        assertTrue(jsonNode.get("message").asText().contains("Runtime error"));
        assertTrue(jsonNode.get("message").asText().contains("I/O error: Network error"));
    }
    
    @Test
    void testDoPost_WithIllegalArgumentException() throws Exception {
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Setup mock to throw IllegalArgumentException
        doThrow(new IllegalArgumentException("Invalid parameter")).when(executorService).runImport(any(ImporterOptions.class));
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify response
        assertEquals(500, response.getStatus());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertEquals("error", jsonNode.get("status").asText());
        assertTrue(jsonNode.get("message").asText().contains("Invalid argument"));
        assertTrue(jsonNode.get("message").asText().contains("Invalid parameter"));
    }
    
    @Test
    void testDoPost_WithRuntimeException() throws Exception {
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Setup mock to throw RuntimeException
        doThrow(new RuntimeException("Unexpected error")).when(executorService).runImport(any(ImporterOptions.class));
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify response
        assertEquals(500, response.getStatus());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertEquals("error", jsonNode.get("status").asText());
        assertTrue(jsonNode.get("message").asText().contains("Runtime error"));
        assertTrue(jsonNode.get("message").asText().contains("Unexpected error"));
    }
    
    @Test
    void testDoPost_WithGenericException() throws Exception {
        // Setup request
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Setup mock to throw a RuntimeException that simulates a generic Exception
        doThrow(new RuntimeException("Generic error")).when(executorService).runImport(any(ImporterOptions.class));
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify response
        assertEquals(500, response.getStatus());
        
        // Parse the JSON response
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        // Verify the JSON structure
        assertEquals("error", jsonNode.get("status").asText());
        assertTrue(jsonNode.get("message").asText().contains("Runtime error"));
        assertTrue(jsonNode.get("message").asText().contains("Generic error"));
    }
    
    @Test
    void testDoPost_WithInvalidOptionsParameter() throws Exception {
        // Setup request with invalid options parameter
        MockSlingHttpServletRequest request = context.request();
        // No options parameter provided
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify the executor service was still called (with default options)
        verify(executorService).runImport(any(ImporterOptions.class));
        
        // Verify response
        assertEquals(200, response.getStatus());
    }
    
    @Test
    void testDoPost_WithInvalidAssetLimitParameter() throws Exception {
        // Setup request with invalid assetLimit parameter
        MockSlingHttpServletRequest request = context.request();
        request.addRequestParameter("options", "technicalDocuments");
        request.addRequestParameter("assetLimit", "not-a-number");
        
        // Setup response
        MockSlingHttpServletResponse response = context.response();
        
        // Execute the servlet
        servlet.doPost(request, response);
        
        // Verify the executor service was called with default assetLimit
        verify(executorService).runImport(optionsCaptor.capture());
        ImporterOptions capturedOptions = optionsCaptor.getValue();
        
        assertEquals(-1, capturedOptions.getAssetLimit()); // Default value should be -1
        
        // Verify response
        assertEquals(200, response.getStatus());
    }
}
