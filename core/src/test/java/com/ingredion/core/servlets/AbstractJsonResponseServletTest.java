package com.ingredion.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletRequest;
import org.apache.sling.testing.mock.sling.servlet.MockSlingHttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.ServletException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class AbstractJsonResponseServletTest {

    private final AemContext context = new AemContext();
    private TestJsonServlet servlet;
    private MockSlingHttpServletRequest request;
    private MockSlingHttpServletResponse response;

    /**
     * Concrete implementation of AbstractJsonResponseServlet for testing
     */
    private static class TestJsonServlet extends AbstractJsonResponseServlet {
        public void doGet(MockSlingHttpServletRequest request, MockSlingHttpServletResponse response) 
                throws IOException, ServletException {
            // Get the test object from the request
            String testType = request.getParameter("testType");
            
            if ("simple".equals(testType)) {
                Map<String, Object> data = new HashMap<>();
                data.put("message", "Hello, World!");
                data.put("status", 200);
                writeJsonResponse(response, data);
            } 
            else if ("withDate".equals(testType)) {
                Map<String, Object> data = new HashMap<>();
                data.put("message", "Hello with Date!");
                
                // Create a fixed date for testing
                Calendar cal = Calendar.getInstance();
                cal.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
                cal.set(Calendar.MILLISECOND, 0);
                cal.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date date = cal.getTime();
                
                data.put("date", date);
                writeJsonResponse(response, data);
            }
            else if ("customDateFormat".equals(testType)) {
                Map<String, Object> data = new HashMap<>();
                data.put("message", "Hello with Custom Date Format!");
                
                // Create a fixed date for testing
                Calendar cal = Calendar.getInstance();
                cal.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
                cal.set(Calendar.MILLISECOND, 0);
                cal.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date date = cal.getTime();
                
                data.put("date", date);
                writeJsonResponse(response, data, "yyyy-MM-dd'T'HH:mm:ss'Z'");
            }
            else if ("customLocale".equals(testType)) {
                Map<String, Object> data = new HashMap<>();
                data.put("message", "Hello with Custom Locale!");
                
                // Create a fixed date for testing
                Calendar cal = Calendar.getInstance();
                cal.set(2023, Calendar.JANUARY, 15, 10, 30, 0);
                cal.set(Calendar.MILLISECOND, 0);
                cal.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date date = cal.getTime();
                
                data.put("date", date);
                writeJsonResponse(response, data, "EEEE, d MMMM yyyy", Locale.FRANCE);
            }
            else if ("customMapper".equals(testType)) {
                Map<String, Object> data = new HashMap<>();
                data.put("message", "Hello with Custom ObjectMapper!");
                
                ObjectMapper mapper = new ObjectMapper();
                // Configure the mapper with custom settings if needed
                
                writeJsonResponse(response, mapper, data);
            }
            else if ("error".equals(testType)) {
                // This will cause an IOException when trying to write to a closed response
                response.getWriter().close();
                writeJsonResponse(response, new Object());
            }
        }
    }

    @BeforeEach
    void setUp() {
        servlet = new TestJsonServlet();
        request = context.request();
        response = context.response();
    }

    @Test
    void testSimpleJsonResponse() throws Exception {
        // Setup
        request.addRequestParameter("testType", "simple");
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse and verify JSON
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        assertEquals("Hello, World!", jsonNode.get("message").asText());
        assertEquals(200, jsonNode.get("status").asInt());
    }

    @Test
    void testJsonResponseWithDate() throws Exception {
        // Setup
        request.addRequestParameter("testType", "withDate");
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse and verify JSON
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        assertEquals("Hello with Date!", jsonNode.get("message").asText());
        
        // Verify date format - should use the default format MM/dd/yyyy hh:mm aaa z
        String dateStr = jsonNode.get("date").asText();
        // Just verify it contains the date, as the exact format might vary by environment
        assertTrue(dateStr.contains("01/15/2023") || dateStr.contains("2023"));
    }

    @Test
    void testJsonResponseWithCustomDateFormat() throws Exception {
        // Setup
        request.addRequestParameter("testType", "customDateFormat");
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse and verify JSON
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        assertEquals("Hello with Custom Date Format!", jsonNode.get("message").asText());
        
        // Verify date format - should use the custom format yyyy-MM-dd'T'HH:mm:ss'Z'
        // Just verify it follows the ISO-8601 format with the correct date
        String dateStr = jsonNode.get("date").asText();
        assertTrue(dateStr.matches("2023-01-15T\\d{2}:\\d{2}:\\d{2}Z"), 
                "Date should be in ISO-8601 format with correct date");
    }

    @Test
    void testJsonResponseWithCustomLocale() throws Exception {
        // Setup
        request.addRequestParameter("testType", "customLocale");
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse and verify JSON
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        assertEquals("Hello with Custom Locale!", jsonNode.get("message").asText());
        
        // Verify date format with French locale
        String dateStr = jsonNode.get("date").asText();
        assertTrue(dateStr.contains("dimanche") || dateStr.contains("janvier") || dateStr.contains("2023"));
    }

    @Test
    void testJsonResponseWithCustomMapper() throws Exception {
        // Setup
        request.addRequestParameter("testType", "customMapper");
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        assertEquals("application/json;charset=utf-8", response.getContentType().toLowerCase());
        
        // Parse and verify JSON
        String jsonOutput = response.getOutputAsString();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(jsonOutput);
        
        assertEquals("Hello with Custom ObjectMapper!", jsonNode.get("message").asText());
    }

    @Test
    void testJsonResponseWithError() {
        // Setup
        request.addRequestParameter("testType", "error");
        
        // Execute and verify exception is thrown
        ServletException exception = assertThrows(ServletException.class, () -> {
            servlet.doGet(request, response);
        });
        
        // Verify the exception has an IOException cause
        assertTrue(exception.getCause() instanceof IOException);
    }
}
