package com.ingredion.core.services.sharepoint.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.cache.LoadingCache;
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
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.osgi.service.component.ComponentContext;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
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

    @Spy
    @InjectMocks
    private DefaultIngredionSharePointService service;

    @Mock
    private LoadingCache<String, Object> cache;

    private SharePointConfig config;

    @BeforeEach
    void setUp() throws Exception {
        // Create a minimal configuration for the service with only what's needed for tests
        config = mock(SharePointConfig.class);
        when(config.region_name()).thenReturn("NA");
        when(config.region_title()).thenReturn("North America");
        when(config.sharepoint_title_applications()).thenReturn("Applications Master");
        when(config.sharepoint_title_subapplications()).thenReturn("SubApplicationsMaster");
        when(config.sharepoint_title_attributes()).thenReturn("Attributes");
        when(config.sharepoint_title_products()).thenReturn("Product Master");
        when(config.sharepoint_title_document_types()).thenReturn("Product Master Document Types");
        when(config.sharepoint_title_technical_documents()).thenReturn("Product");
        
        // Inject cache mock into service
        Field cacheField = DefaultIngredionSharePointService.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(service, cache);
        
        // Setup default empty lists for cache to avoid CacheLoader$InvalidCacheLoadException
        List<Map<String, Object>> emptyList = new ArrayList<>();
        lenient().when(cache.get(anyString())).thenReturn(emptyList);
        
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

    /**
     * Test for the static getInteger method
     */
    @Test
    void testGetInteger() throws Exception {
        // We need to use reflection to access the private static method
        Method getIntegerMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "getInteger", Map.class, String.class);
        getIntegerMethod.setAccessible(true);
        
        // Test with Integer value
        Map<String, Object> map1 = new HashMap<>();
        map1.put("id", 123);
        Integer result1 = (Integer) getIntegerMethod.invoke(null, map1, "id");
        assertEquals(123, result1);
        
        // Test with String value that can be parsed as Integer
        Map<String, Object> map2 = new HashMap<>();
        map2.put("id", "456");
        Integer result2 = (Integer) getIntegerMethod.invoke(null, map2, "id");
        assertEquals(456, result2);
        
        // Test with Double value
        Map<String, Object> map3 = new HashMap<>();
        map3.put("id", 789.0);
        Integer result3 = (Integer) getIntegerMethod.invoke(null, map3, "id");
        assertEquals(789, result3);
        
        // Test with null value
        Map<String, Object> map4 = new HashMap<>();
        map4.put("id", null);
        Integer result4 = (Integer) getIntegerMethod.invoke(null, map4, "id");
        assertNull(result4);
        
        // Test with missing key
        Map<String, Object> map5 = new HashMap<>();
        Integer result5 = (Integer) getIntegerMethod.invoke(null, map5, "id");
        assertNull(result5);
    }

    /**
     * Test for the static getIntegerList method
     */
    @Test
    void testGetIntegerList() throws Exception {
        // We need to use reflection to access the private static method
        Method getIntegerListMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "getIntegerList", Map.class, String.class);
        getIntegerListMethod.setAccessible(true);
        
        // Test with List of Integers
        Map<String, Object> map1 = new HashMap<>();
        List<Integer> intList = Arrays.asList(1, 2, 3);
        map1.put("ids", intList);
        List<Integer> result1 = (List<Integer>) getIntegerListMethod.invoke(null, map1, "ids");
        assertEquals(intList, result1);
        
        // Test with List of mixed types
        Map<String, Object> map2 = new HashMap<>();
        List<Object> mixedList = Arrays.asList(4, "5", 6.0);
        map2.put("ids", mixedList);
        List<Integer> result2 = (List<Integer>) getIntegerListMethod.invoke(null, map2, "ids");
        assertEquals(Arrays.asList(4, 5, 6), result2);
        
        // Test with single Integer
        Map<String, Object> map3 = new HashMap<>();
        map3.put("ids", 7);
        List<Integer> result3 = (List<Integer>) getIntegerListMethod.invoke(null, map3, "ids");
        assertEquals(Collections.singletonList(7), result3);
        
        // Test with null value
        Map<String, Object> map4 = new HashMap<>();
        map4.put("ids", null);
        List<Integer> result4 = (List<Integer>) getIntegerListMethod.invoke(null, map4, "ids");
        assertTrue(result4.isEmpty());
        
        // Test with missing key
        Map<String, Object> map5 = new HashMap<>();
        List<Integer> result5 = (List<Integer>) getIntegerListMethod.invoke(null, map5, "ids");
        assertTrue(result5.isEmpty());
    }

    /**
     * Test for the static getModified method
     */
    @Test
    void testGetModified() throws Exception {
        // We need to use reflection to access the private static method
        Method getModifiedMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "getModified", Map.class);
        getModifiedMethod.setAccessible(true);
        
        // Test with valid date string
        Map<String, Object> map1 = new HashMap<>();
        String dateStr = "2023-01-15T10:30:00";
        map1.put("Modified", dateStr);
        
        Calendar result1 = (Calendar) getModifiedMethod.invoke(null, map1);
        
        // Verify the parsed date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        Date expectedDate = sdf.parse(dateStr);
        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setTime(expectedDate);
        
        assertEquals(expectedCal.get(Calendar.YEAR), result1.get(Calendar.YEAR));
        assertEquals(expectedCal.get(Calendar.MONTH), result1.get(Calendar.MONTH));
        assertEquals(expectedCal.get(Calendar.DAY_OF_MONTH), result1.get(Calendar.DAY_OF_MONTH));
        assertEquals(expectedCal.get(Calendar.HOUR_OF_DAY), result1.get(Calendar.HOUR_OF_DAY));
        assertEquals(expectedCal.get(Calendar.MINUTE), result1.get(Calendar.MINUTE));
        assertEquals(expectedCal.get(Calendar.SECOND), result1.get(Calendar.SECOND));
        
        // Test with invalid date format
        Map<String, Object> map2 = new HashMap<>();
        map2.put("Modified", "invalid-date");
        
        // When using reflection, exceptions are wrapped in InvocationTargetException
        InvocationTargetException exception1 = assertThrows(InvocationTargetException.class, 
                () -> getModifiedMethod.invoke(null, map2));
        assertTrue(exception1.getCause() instanceof RuntimeException);
        
        // Test with null date
        Map<String, Object> map3 = new HashMap<>();
        map3.put("Modified", null);
        
        // When using reflection, exceptions are wrapped in InvocationTargetException
        InvocationTargetException exception2 = assertThrows(InvocationTargetException.class, 
                () -> getModifiedMethod.invoke(null, map3));
        assertTrue(exception2.getCause() instanceof RuntimeException);
    }

    /**
     * Test for the buildHttpClient method
     */
    @Test
    void testBuildHttpClient() throws Exception {
        // Setup configuration for HTTP client
        when(config.domain()).thenReturn("testdomain");
        when(config.username()).thenReturn("testuser");
        when(config.password()).thenReturn("testpassword");
        when(config.connectTimeout()).thenReturn(5000);
        when(config.socketTimeout()).thenReturn(5000);
        
        // Call the method
        CloseableHttpClient httpClient = service.buildHttpClient(config);
        
        // Verify the client was created
        assertNotNull(httpClient);
        
        // We can't easily verify the internal configuration of the HttpClient,
        // but we can at least verify that the method doesn't throw exceptions
        // and returns a non-null client with the given configuration
        
        // Verify the method was called with the correct parameters
        verify(config).domain();
        verify(config).username();
        verify(config).password();
        verify(config).connectTimeout();
        verify(config).socketTimeout();
    }

    /**
     * Test for the buildHttpClient method with different timeout values
     */
    @Test
    void testBuildHttpClientWithDifferentTimeouts() throws Exception {
        // Setup configuration for HTTP client with different timeout values
        when(config.domain()).thenReturn("testdomain");
        when(config.username()).thenReturn("testuser");
        when(config.password()).thenReturn("testpassword");
        when(config.connectTimeout()).thenReturn(1000);  // Different from default
        when(config.socketTimeout()).thenReturn(2000);   // Different from default
        
        // Call the method
        CloseableHttpClient httpClient = service.buildHttpClient(config);
        
        // Verify the client was created
        assertNotNull(httpClient);
        
        // Verify the method was called with the correct parameters
        verify(config).connectTimeout();
        verify(config).socketTimeout();
    }

    /**
     * Test for the getListItemsAsJson method
     */
    @Test
    void testGetListItemsAsJson() throws Exception {
        // We need to use reflection to access the private method
        Method getListItemsAsJsonMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "getListItemsAsJson", String.class);
        getListItemsAsJsonMethod.setAccessible(true);
        
        // Setup mock HTTP client and response with lenient() to avoid UnnecessaryStubbingException
        CloseableHttpClient httpClient = mock(CloseableHttpClient.class);
        CloseableHttpResponse httpResponse = mock(CloseableHttpResponse.class);
        HttpEntity httpEntity = mock(HttpEntity.class);
        
        // Setup mock response content
        String jsonResponse = "{\"value\": [{\"ID\": 1, \"Title\": \"Test Item\"}]}";
        lenient().when(httpEntity.getContent()).thenReturn(new ByteArrayInputStream(jsonResponse.getBytes()));
        lenient().when(httpResponse.getEntity()).thenReturn(httpEntity);
        lenient().when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        
        // Setup service to use mock HTTP client
        doReturn(httpClient).when(service).buildHttpClient(any(SharePointConfig.class));
        
        // Setup configuration with lenient() to avoid UnnecessaryStubbingException
        lenient().when(config.sharepoint_url()).thenReturn("https://example.com");
        lenient().when(config.sharepoint_max_results()).thenReturn(1000);
        
        // Call the method under test
        Object result = getListItemsAsJsonMethod.invoke(service, "Test List");
        
        // Verify the result
        assertNotNull(result);
        assertTrue(result instanceof List);
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) result;
        assertEquals(1, resultList.size());
        assertEquals(1, resultList.get(0).get("ID"));
        assertEquals("Test Item", resultList.get(0).get("Title"));
    }

    /**
     * Test for the prettyPrintJson method
     */
    @Test
    void testPrettyPrintJson() throws Exception {
        // We need to use reflection to access the private method
        Method prettyPrintJsonMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "prettyPrintJson", String.class);
        prettyPrintJsonMethod.setAccessible(true);
        
        // Test with valid JSON
        String jsonInput = "{\"key\":\"value\"}";
        String result1 = (String) prettyPrintJsonMethod.invoke(service, jsonInput);
        assertTrue(result1.contains("key"));
        assertTrue(result1.contains("value"));
        
        // Test with invalid JSON
        String invalidJson = "not json";
        String result2 = (String) prettyPrintJsonMethod.invoke(service, invalidJson);
        assertEquals(invalidJson, result2);
    }

    /**
     * Test for the getStringArray method
     */
    @Test
    void testGetStringArray() throws Exception {
        // We need to use reflection to access the private static method
        Method getStringArrayMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "getStringArray", Map.class, String.class);
        getStringArrayMethod.setAccessible(true);
        
        // Test with List of Strings
        Map<String, Object> map1 = new HashMap<>();
        List<String> strList = Arrays.asList("value1", "value2");
        map1.put("key", strList);
        String[] result1 = (String[]) getStringArrayMethod.invoke(null, map1, "key");
        assertArrayEquals(new String[]{"value1", "value2"}, result1);
        
        // Test with String array
        Map<String, Object> map2 = new HashMap<>();
        String[] strArray = new String[]{"value3", "value4"};
        map2.put("key", strArray);
        String[] result2 = (String[]) getStringArrayMethod.invoke(null, map2, "key");
        assertArrayEquals(new String[]{"value3", "value4"}, result2);
        
        // Test with single String
        Map<String, Object> map3 = new HashMap<>();
        map3.put("key", "value5");
        String[] result3 = (String[]) getStringArrayMethod.invoke(null, map3, "key");
        assertArrayEquals(new String[]{"value5"}, result3);
        
        // Test with null value
        Map<String, Object> map4 = new HashMap<>();
        map4.put("key", null);
        String[] result4 = (String[]) getStringArrayMethod.invoke(null, map4, "key");
        assertEquals(0, result4.length);
        
        // Test with missing key
        Map<String, Object> map5 = new HashMap<>();
        String[] result5 = (String[]) getStringArrayMethod.invoke(null, map5, "key");
        assertEquals(0, result5.length);
    }

    /**
     * Test for the buildListItemMap method
     */
    @Test
    void testBuildListItemMap() throws Exception {
        // We need to use reflection to access the private static method
        Method buildListItemMapMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "buildListItemMap", List.class);
        buildListItemMapMethod.setAccessible(true);
        
        // Create test data
        List<ListItem> items = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        items.add(new Application(1, "App 1", cal));
        items.add(new Application(2, "App 2", cal));
        
        // Call the method under test
        Map<Integer, ListItem> result = (Map<Integer, ListItem>) buildListItemMapMethod.invoke(null, items);
        
        // Verify the result
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("App 1", result.get(1).getTitle());
        assertEquals("App 2", result.get(2).getTitle());
    }

    /**
     * Test for the buildDocumentTypeItemMap method
     */
    @Test
    void testBuildDocumentTypeItemMap() throws Exception {
        // We need to use reflection to access the private static method
        Method buildDocumentTypeItemMapMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "buildDocumentTypeItemMap", List.class);
        buildDocumentTypeItemMapMethod.setAccessible(true);
        
        // Create test data
        List<DocumentType> items = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        items.add(new DocumentType(1, "Doc Type 1", cal, 101, "Display 1", true, true));
        items.add(new DocumentType(2, "Doc Type 2", cal, 102, "Display 2", false, false));
        
        // Call the method under test
        Map<Integer, DocumentType> result = (Map<Integer, DocumentType>) buildDocumentTypeItemMapMethod.invoke(null, items);
        
        // Verify the result
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Doc Type 1", result.get(101).getTitle());
        assertEquals("Doc Type 2", result.get(102).getTitle());
    }

    /**
     * Test for the buildProductItemMap method
     */
    @Test
    void testBuildProductItemMap() throws Exception {
        // We need to use reflection to access the private static method
        Method buildProductItemMapMethod = DefaultIngredionSharePointService.class.getDeclaredMethod(
                "buildProductItemMap", List.class);
        buildProductItemMapMethod.setAccessible(true);
        
        // Create test data
        List<Product> items = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        items.add(new Product(1, "Product 1", cal, 101, true, true, 
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), 
                "Brand 1", "URL 1", "Desc 1", new String[]{}, new String[]{}, new String[]{}, new String[]{}));
        items.add(new Product(2, "Product 2", cal, 102, false, false, 
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), 
                "Brand 2", "URL 2", "Desc 2", new String[]{}, new String[]{}, new String[]{}, new String[]{}));
        
        // Call the method under test
        Map<Integer, Product> result = (Map<Integer, Product>) buildProductItemMapMethod.invoke(null, items);
        
        // Verify the result
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Product 1", result.get(101).getTitle());
        assertEquals("Product 2", result.get(102).getTitle());
    }
}
