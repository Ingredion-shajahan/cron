package com.ingredion.core.services.audit.impl;

import com.ingredion.core.services.audit.ImporterAuditRecord;
import org.apache.sling.api.resource.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.Session;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultImporterAuditServiceTest {

    private static final String PATH_AUDIT = "/var/ingredion-com/importer/jcr:content/audit";
    private static final String TEST_RECORD_PATH = "/var/ingredion-com/importer/jcr:content/audit/2023/05/31/record123";

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Session session;

    @Mock
    private Node auditNode;

    @Mock
    private Node dateNode;

    @Mock
    private Node recordNode;

    @Mock
    private NodeIterator nodeIterator;

    @Mock
    private Resource auditResource;

    @Mock
    private Resource parentResource;

    @Mock
    private ModifiableValueMap valueMap;

    @InjectMocks
    private DefaultImporterAuditService auditService;

    @BeforeEach
    void setUp() throws Exception {
        // Set resourceResolver directly using reflection
        setPrivateField(auditService, "resourceResolver", resourceResolver);
    }
    
    // Helper method to set private fields using reflection
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testActivate() throws Exception {
        // Given
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "importerAuditService");
        when(resourceResolverFactory.getServiceResourceResolver(authInfo)).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        
        // When
        auditService.activate();
        
        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
    }

    @Test
    void testDeactivate() {
        // Given
        when(resourceResolver.isLive()).thenReturn(true);

        // When
        auditService.deactivate();

        // Then
        verify(resourceResolver).close();
    }

    @Test
    void testGetAuditRecordsWithInvalidDateRange() {
        // Given
        Calendar startDate = Calendar.getInstance();
        
        Calendar endDate = Calendar.getInstance();
        endDate.add(Calendar.DAY_OF_MONTH, -7); // End date before start date
        
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> auditService.getAuditRecords(startDate, endDate),
                "Should throw IllegalArgumentException when start date is after end date");
    }
    
    @Test
    void testGetAuditRecord() throws Exception {
        // Given
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(TEST_RECORD_PATH)).thenThrow(new javax.jcr.RepositoryException("Test exception"));
        
        // When
        ImporterAuditRecord result = auditService.getAuditRecord(TEST_RECORD_PATH);
        
        // Then
        assertNull(result, "Should return null when repository exception occurs");
        verify(session).getNode(TEST_RECORD_PATH);
    }
    
    @Test
    void testGetAuditRecords() throws Exception {
        // Given
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(PATH_AUDIT)).thenThrow(new javax.jcr.RepositoryException("Test exception"));
        
        // When
        List<ImporterAuditRecord> results = auditService.getAuditRecords();
        
        // Then
        assertNotNull(results, "Should return empty list when repository exception occurs");
        assertTrue(results.isEmpty(), "Should return empty list when repository exception occurs");
        verify(session).getNode(PATH_AUDIT);
    }
    
    @Test
    void testGetAuditRecordsWithDateRange() throws Exception {
        // Given
        Calendar startDate = Calendar.getInstance();
        startDate.add(Calendar.DAY_OF_MONTH, -7);
        
        Calendar endDate = Calendar.getInstance();

        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        lenient().when(session.getNode(PATH_AUDIT)).thenReturn(auditNode);
        
        // Format date as YYYY/MM/DD for one day in the range
        Calendar testDate = (Calendar) startDate.clone();
        testDate.add(Calendar.DAY_OF_MONTH, 1);
        String formattedDate = String.format("%tY/%<tm/%<td", testDate);
        
        lenient().when(auditNode.hasNode(formattedDate)).thenReturn(false);
        
        // When
        List<ImporterAuditRecord> results = auditService.getAuditRecords(startDate, endDate);
        
        // Then
        assertNotNull(results, "Should return list of records");
        assertTrue(results.isEmpty(), "Should return empty list when no records found");
        verify(session).getNode(PATH_AUDIT);
    }
    
    @Test
    void testBasicFunctionality() {
        // This is a simple test to verify that the service can be instantiated and basic methods work
        assertNotNull(auditService);
        assertDoesNotThrow(() -> auditService.toString());
    }
}
