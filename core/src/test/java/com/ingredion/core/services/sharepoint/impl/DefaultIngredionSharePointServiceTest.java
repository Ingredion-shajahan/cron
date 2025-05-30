package com.ingredion.core.services.sharepoint.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.http.HttpEntity;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.osgi.service.component.ComponentContext;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultIngredionSharePointServiceTest {

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ComponentContext componentContext;

    @InjectMocks
    private DefaultIngredionSharePointService service;

    private SharePointConfig config;

    @BeforeEach
    void setUp() throws Exception {
        // Create a minimal configuration for the service with only what's needed for tests
        config = mock(SharePointConfig.class);
        when(config.region_name()).thenReturn("NA");
        when(config.region_title()).thenReturn("North America");
        
        // Activate the service with the configuration
        service.activate(config);
    }

    @Test
    void testGetRegion() {
        // Test the getRegion method
        Region region = service.getRegion();
        
        assertNotNull(region);
        assertEquals("NA", region.getName());
        assertEquals("North America", region.getTitle());
    }

    @Test
    void testGetTechnicalDocument() throws Exception {
        // Create a spy on the service to intercept the buildHttpClient method
        DefaultIngredionSharePointService serviceSpy = spy(service);
        
        // Setup configuration for buildHttpClient - use lenient() to avoid UnnecessaryStubbingException
        lenient().when(config.domain()).thenReturn("NA");
        lenient().when(config.username()).thenReturn("test.user");
        lenient().when(config.password()).thenReturn("test.password");
        lenient().when(config.connectTimeout()).thenReturn(180000);
        lenient().when(config.socketTimeout()).thenReturn(180000);
        
        // Create mocks for HTTP components
        CloseableHttpClient httpClient = mock(CloseableHttpClient.class);
        CloseableHttpResponse httpResponse = mock(CloseableHttpResponse.class);
        HttpEntity httpEntity = mock(HttpEntity.class);
        StatusLine statusLine = mock(StatusLine.class);
        
        // Setup mock response for document download
        when(httpResponse.getEntity()).thenReturn(httpEntity);
        lenient().when(httpResponse.getStatusLine()).thenReturn(statusLine);
        lenient().when(statusLine.getStatusCode()).thenReturn(200);
        
        byte[] documentBytes = "Test document content".getBytes();
        when(httpEntity.getContent()).thenReturn(new ByteArrayInputStream(documentBytes));
        when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        
        // Make the service use our mock HttpClient
        doReturn(httpClient).when(serviceSpy).buildHttpClient(any(SharePointConfig.class));
        
        // Call the method under test
        String testUrl = "https://ingredion.sharepoint.com/sites/document.pdf";
        InputStream result = serviceSpy.getTechnicalDocument(testUrl);
        
        // Verify the result
        assertNotNull(result);
        byte[] resultBytes = result.readAllBytes();
        assertArrayEquals(documentBytes, resultBytes);
    }

    @Test
    void testGetTechnicalDocument_NullEntity() throws Exception {
        // Create a spy on the service to intercept the buildHttpClient method
        DefaultIngredionSharePointService serviceSpy = spy(service);
        
        // Setup configuration for buildHttpClient - use lenient() to avoid UnnecessaryStubbingException
        lenient().when(config.domain()).thenReturn("NA");
        lenient().when(config.username()).thenReturn("test.user");
        lenient().when(config.password()).thenReturn("test.password");
        lenient().when(config.connectTimeout()).thenReturn(180000);
        lenient().when(config.socketTimeout()).thenReturn(180000);
        
        // Create mocks for HTTP components
        CloseableHttpClient httpClient = mock(CloseableHttpClient.class);
        CloseableHttpResponse httpResponse = mock(CloseableHttpResponse.class);
        StatusLine statusLine = mock(StatusLine.class);
        
        // Setup mock response with null entity
        when(httpResponse.getEntity()).thenReturn(null);
        lenient().when(httpResponse.getStatusLine()).thenReturn(statusLine);
        lenient().when(statusLine.getStatusCode()).thenReturn(200);
        when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        
        // Make the service use our mock HttpClient
        doReturn(httpClient).when(serviceSpy).buildHttpClient(any(SharePointConfig.class));
        
        // Call the method under test
        String testUrl = "https://ingredion.sharepoint.com/sites/document.pdf";
        InputStream result = serviceSpy.getTechnicalDocument(testUrl);
        
        // Verify the result is null
        assertNull(result);
    }

    @Test
    void testGetTechnicalDocument_Exception() throws Exception {
        // Create a spy on the service to intercept the buildHttpClient method
        DefaultIngredionSharePointService serviceSpy = spy(service);
        
        // Setup configuration for buildHttpClient - use lenient() to avoid UnnecessaryStubbingException
        lenient().when(config.domain()).thenReturn("NA");
        lenient().when(config.username()).thenReturn("test.user");
        lenient().when(config.password()).thenReturn("test.password");
        lenient().when(config.connectTimeout()).thenReturn(180000);
        lenient().when(config.socketTimeout()).thenReturn(180000);
        
        // Create mocks for HTTP components
        CloseableHttpClient httpClient = mock(CloseableHttpClient.class);
        
        // Setup mock to throw exception
        when(httpClient.execute(any(HttpGet.class))).thenThrow(new RuntimeException("Test exception"));
        
        // Make the service use our mock HttpClient
        doReturn(httpClient).when(serviceSpy).buildHttpClient(any(SharePointConfig.class));
        
        // Call the method under test
        String testUrl = "https://ingredion.sharepoint.com/sites/document.pdf";
        InputStream result = serviceSpy.getTechnicalDocument(testUrl);
        
        // Verify the result is null due to exception
        assertNull(result);
    }

    @Test
    void testInvalidateCache() {
        // First make sure the cache is initialized by calling a method that uses it
        service.getRegion();
        
        // Call the method under test
        service.invalidateCache();
        
        // No direct way to verify cache invalidation, but we can ensure no exceptions are thrown
        assertDoesNotThrow(() -> service.getRegion());
    }

    @Test
    void testModified() {
        // Create a new configuration with only the properties needed for the test
        SharePointConfig newConfig = mock(SharePointConfig.class);
        when(newConfig.region_name()).thenReturn("EU");
        when(newConfig.region_title()).thenReturn("Europe");
        
        // Call the method under test
        service.modified(newConfig);
        
        // Verify the configuration was updated by checking the region
        Region region = service.getRegion();
        assertEquals("EU", region.getName());
        assertEquals("Europe", region.getTitle());
    }

    @Test
    void testDeactivate() {
        // Just verify that deactivate() doesn't throw an exception
        assertDoesNotThrow(() -> service.deactivate());
    }
}
