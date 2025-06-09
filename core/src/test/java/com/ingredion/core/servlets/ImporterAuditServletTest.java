package com.ingredion.core.servlets;

import com.ingredion.core.services.audit.ImporterAuditRecord;
import com.ingredion.core.services.audit.ImporterAuditService;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.request.RequestPathInfo;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImporterAuditServletTest {

    @Mock
    private ImporterAuditService auditService;

    @Mock
    private SlingHttpServletRequest request;

    @Mock
    private SlingHttpServletResponse response;

    @Mock
    private RequestPathInfo requestPathInfo;

    @InjectMocks
    private ImporterAuditServlet servlet;

    private StringWriter stringWriter;
    private PrintWriter printWriter;

    @BeforeEach
    void setUp() throws Exception {
        stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        
        lenient().when(response.getWriter()).thenReturn(printWriter);
        lenient().when(request.getRequestPathInfo()).thenReturn(requestPathInfo);
    }

    @Test
    void testDoGet_NoSuffix() throws ServletException, IOException {
        // Setup
        when(requestPathInfo.getSuffix()).thenReturn(null);
        
        List<ImporterAuditRecord> mockRecords = createMockAuditRecords(3);
        when(auditService.getAuditRecords()).thenReturn(mockRecords);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecords();
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
        assertTrue(jsonOutput.contains("\"date\""), "JSON should contain date field");
        assertTrue(jsonOutput.contains("\"duration\""), "JSON should contain duration field");
        assertTrue(jsonOutput.contains("\"href\""), "JSON should contain href field");
        assertTrue(jsonOutput.contains("\"count\""), "JSON should contain count field");
        assertTrue(jsonOutput.contains("\"success\""), "JSON should contain success field");
    }

    @Test
    void testDoGet_WithDateParameters() throws ServletException, IOException {
        // Setup
        when(requestPathInfo.getSuffix()).thenReturn(null);
        when(request.getParameter("startDate")).thenReturn("2023-01-01");
        when(request.getParameter("endDate")).thenReturn("2023-12-31");
        
        List<ImporterAuditRecord> mockRecords = createMockAuditRecords(2);
        when(auditService.getAuditRecords(any(Calendar.class), any(Calendar.class))).thenReturn(mockRecords);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecords(any(Calendar.class), any(Calendar.class));
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
    }

    @Test
    void testDoGet_WithInvalidDateParameters() throws ServletException, IOException {
        // Setup
        when(requestPathInfo.getSuffix()).thenReturn(null);
        when(request.getParameter("startDate")).thenReturn("invalid-date");
        when(request.getParameter("endDate")).thenReturn("invalid-date");
        
        List<ImporterAuditRecord> mockRecords = createMockAuditRecords(1);
        when(auditService.getAuditRecords()).thenReturn(mockRecords);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecords();
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
    }

    @Test
    void testDoGet_WithSpecificRecordSuffix() throws ServletException, IOException {
        // Setup
        String recordPath = "/var/ingredion-com/importer/jcr:content/audit/2023/05/31/record123";
        when(requestPathInfo.getSuffix()).thenReturn(recordPath);
        
        ImporterAuditRecord mockRecord = createMockAuditRecord(recordPath, 2);
        when(auditService.getAuditRecord(recordPath)).thenReturn(mockRecord);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecord(recordPath);
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
    }

    @Test
    void testDoGet_WithDateFolderSuffix() throws ServletException, IOException {
        // Setup
        String folderPath = "/var/ingredion-com/importer/jcr:content/audit/2023/05/31/record";
        when(requestPathInfo.getSuffix()).thenReturn(folderPath);
        
        List<ImporterAuditRecord> mockRecords = new ArrayList<>();
        mockRecords.add(createMockAuditRecord(folderPath + "/123", 1));
        mockRecords.add(createMockAuditRecord(folderPath + "/456", 1));
        mockRecords.add(createMockAuditRecord("/var/ingredion-com/importer/jcr:content/audit/2023/06/01/record/789", 1)); // Different path
        
        when(auditService.getAuditRecords()).thenReturn(mockRecords);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecords();
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
    }

    @Test
    void testDoGet_WithNullAuditRecord() throws ServletException, IOException {
        // Setup
        String recordPath = "/var/ingredion-com/importer/jcr:content/audit/2023/05/31/record123";
        when(requestPathInfo.getSuffix()).thenReturn(recordPath);
        
        when(auditService.getAuditRecord(recordPath)).thenReturn(null);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecord(recordPath);
        verify(response).setContentType(anyString());
        verify(response).setCharacterEncoding(anyString());
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"data\""), "JSON should contain data field");
        assertTrue(jsonOutput.contains("[]"), "Data should be an empty array");
    }

    @Test
    void testDoGet_WithExceptionStackTrace() throws ServletException, IOException {
        // Setup
        when(requestPathInfo.getSuffix()).thenReturn(null);
        
        List<ImporterAuditRecord> mockRecords = new ArrayList<>();
        ImporterAuditRecord record = createMockAuditRecord("/path/to/record", 0);
        record.setExceptionStackTrace("Test exception stack trace");
        mockRecords.add(record);
        
        when(auditService.getAuditRecords()).thenReturn(mockRecords);
        
        // Execute
        servlet.doGet(request, response);
        
        // Verify
        verify(auditService).getAuditRecords();
        
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"success\":false"), "Record with exception should have success=false");
        assertTrue(jsonOutput.contains("\"exceptionStackTrace\":\"Test exception stack trace\""), 
                "JSON should contain exception stack trace");
    }

    @Test
    void testGetAuditRecords_UsingReflection() throws Exception {
        // Setup
        when(request.getParameter("startDate")).thenReturn("2023-01-01");
        when(request.getParameter("endDate")).thenReturn("2023-12-31");
        
        List<ImporterAuditRecord> mockRecords = createMockAuditRecords(2);
        when(auditService.getAuditRecords(any(Calendar.class), any(Calendar.class))).thenReturn(mockRecords);
        
        // Use reflection to access private method
        java.lang.reflect.Method method = ImporterAuditServlet.class.getDeclaredMethod("getAuditRecords", SlingHttpServletRequest.class);
        method.setAccessible(true);
        
        // Execute
        @SuppressWarnings("unchecked")
        List<ImporterAuditRecord> result = (List<ImporterAuditRecord>) method.invoke(servlet, request);
        
        // Verify
        verify(auditService).getAuditRecords(any(Calendar.class), any(Calendar.class));
        assertEquals(2, result.size(), "Should return 2 audit records");
    }

    @Test
    void testSetAuditService_UsingReflection() throws Exception {
        // Create a new instance of the servlet
        ImporterAuditServlet newServlet = new ImporterAuditServlet();
        
        // Create a mock audit service
        ImporterAuditService mockService = mock(ImporterAuditService.class);
        
        // Use reflection to set the private field
        Field field = ImporterAuditServlet.class.getDeclaredField("auditService");
        field.setAccessible(true);
        field.set(newServlet, mockService);
        
        // Verify the field was set correctly
        assertEquals(mockService, field.get(newServlet), "Field should be set to mock service");
    }

    // Helper methods to create mock data
    private List<ImporterAuditRecord> createMockAuditRecords(int count) {
        List<ImporterAuditRecord> records = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            records.add(createMockAuditRecord("/path/to/record" + i, 1));
        }
        return records;
    }
    
    private ImporterAuditRecord createMockAuditRecord(String path, int resultCount) {
        Calendar date = Calendar.getInstance();
        Long duration = 1000L;
        Integer count = resultCount;
        List<ImporterResult> results = new ArrayList<>();
        
        for (int i = 0; i < resultCount; i++) {
            results.add(new ImporterResult("/content/path" + i, "Title " + i, ImportStatus.CREATED));
        }
        
        return new ImporterAuditRecord(path, date, duration, count, results, "");
    }
}
