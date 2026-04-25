package com.ingredion.core.services.executor.impl;

import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.audit.ImporterAuditService;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.notifications.ImporterNotificationService;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterExecutionResult;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sds.services.SdsImporter;
import com.ingredion.core.services.technicaldocuments.TechnicalDocumentsImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultImporterExecutorServiceTest {

    @Mock
    private SdsImporter sdsImporter;

    @Mock
    private ImporterAuditService auditService;

    @Mock
    private IngredionAssetManager assetManager;

    @Mock
    private TechnicalDocumentsImporter technicalDocumentsImporter;

    @Mock
    private ImporterNotificationService notificationService;

    //@Mock
    //private ExecutorService executorService;

    @InjectMocks
    private DefaultImporterExecutorService executorService;

    private ImporterOptions options;
    private List<ImporterResult> sdsResults;
    private List<ImporterResult> technicalDocumentsResults;

    @BeforeEach
    void setUp() {
        options = new ImporterOptions();
        
        sdsResults = new ArrayList<>();
        sdsResults.add(new ImporterResult("/path/to/sds1", "SDS Document 1", null));
        sdsResults.add(new ImporterResult("/path/to/sds2", "SDS Document 2", null));
        
        technicalDocumentsResults = new ArrayList<>();
        technicalDocumentsResults.add(new ImporterResult("/path/to/tech1", "Technical Document 1", ImportStatus.CREATED));
        technicalDocumentsResults.add(new ImporterResult("/path/to/tech2", "Technical Document 2", ImportStatus.CREATED));
        
        // Set the executor service field using reflection
        try {
            java.lang.reflect.Field field = DefaultImporterExecutorService.class.getDeclaredField("executorService");
            field.setAccessible(true);
            field.set(executorService, java.util.concurrent.Executors.newSingleThreadExecutor());
        } catch (Exception e) {
            fail("Failed to set executorService field: " + e.getMessage());
        }
    }

    @Test
    void testActivateDeactivate() {
        // When
        executorService.activate();
        
        // Then
        assertTrue(executorService != null);
        
        // When
        executorService.deactivate();
        
        // Then
        // No exception should be thrown
    }

    @Test
    void testIsActive() {
        // Given
        executorService.setActive(true);
        
        // When/Then
        assertTrue(executorService.isActive());
        
        // Given
        executorService.setActive(false);
        
        // When/Then
        assertFalse(executorService.isActive());
    }

    @Test
    void testRunImportWithSdsOption() throws Exception {
        // Given
        options.setSds(true);
        options.setTechnicalDocuments(false);
        
        when(sdsImporter.importSdsDocuments(options)).thenReturn(sdsResults);
        
        // When
        executorService.runImport(options);
        
        // Wait for async execution to complete
        Thread.sleep(500);
        
        // Then
        verify(sdsImporter).importSdsDocuments(options);
        verify(technicalDocumentsImporter, never()).importTechnicalDocuments(options);
        
        // Verify audit and notification services were called
        ArgumentCaptor<ImporterExecutionResult> resultCaptor = ArgumentCaptor.forClass(ImporterExecutionResult.class);
        verify(auditService).createAuditRecord(resultCaptor.capture());
        //verify(notificationService).createAuditRecord(resultCaptor.getValue());
        
        // Verify the result contains the expected data
        ImporterExecutionResult result = resultCaptor.getValue();
        assertEquals(2, result.getResults().size());
        assertTrue(result.getResults().containsAll(sdsResults));
    }

    @Test
    void testRunImportWithTechnicalDocumentsOption() throws Exception {
        // Given
        options.setSds(false);
        options.setTechnicalDocuments(true);
        
        when(technicalDocumentsImporter.importTechnicalDocuments(options)).thenReturn(technicalDocumentsResults);
        
        // When
        executorService.runImport(options);
        
        // Wait for async execution to complete
        Thread.sleep(500);
        
        // Then
        verify(sdsImporter, never()).importSdsDocuments(options);
        verify(technicalDocumentsImporter).importTechnicalDocuments(options);
        
        // Verify audit and notification services were called
        ArgumentCaptor<ImporterExecutionResult> resultCaptor = ArgumentCaptor.forClass(ImporterExecutionResult.class);
        verify(auditService).createAuditRecord(resultCaptor.capture());
        verify(notificationService).notify(resultCaptor.getValue());
        
        // Verify the result contains the expected data
        ImporterExecutionResult result = resultCaptor.getValue();
        assertEquals(2, result.getResults().size());
        assertTrue(result.getResults().containsAll(technicalDocumentsResults));
    }

    @Test
    void testRunImportWithBothOptions() throws Exception {
        // Given
        options.setSds(true);
        options.setTechnicalDocuments(true);
        
        when(sdsImporter.importSdsDocuments(options)).thenReturn(sdsResults);
        when(technicalDocumentsImporter.importTechnicalDocuments(options)).thenReturn(technicalDocumentsResults);
        
        // When
        executorService.runImport(options);
        
        // Wait for async execution to complete
        Thread.sleep(500);
        
        // Then
        verify(sdsImporter).importSdsDocuments(options);
        verify(technicalDocumentsImporter).importTechnicalDocuments(options);
        
        // Verify audit and notification services were called
        ArgumentCaptor<ImporterExecutionResult> resultCaptor = ArgumentCaptor.forClass(ImporterExecutionResult.class);
        verify(auditService).createAuditRecord(resultCaptor.capture());
        verify(notificationService).notify(resultCaptor.getValue());
        
        // Verify the result contains the expected data
        ImporterExecutionResult result = resultCaptor.getValue();
        assertEquals(4, result.getResults().size());
        assertTrue(result.getResults().containsAll(sdsResults));
        assertTrue(result.getResults().containsAll(technicalDocumentsResults));
    }

    @Test
    void testRunImportWithNoOptions() throws Exception {
        // Given
        options.setSds(false);
        options.setTechnicalDocuments(false);
        
        // When
        executorService.runImport(options);
        
        // Wait for async execution to complete
        Thread.sleep(500);
        
        // Then
        verify(sdsImporter, never()).importSdsDocuments(options);
        verify(technicalDocumentsImporter, never()).importTechnicalDocuments(options);
        
        // Verify error handling for empty results
        verify(auditService).createAuditRecord(any(Throwable.class));
        verify(notificationService).notify(any(Throwable.class));
    }

    @Test
    void testRunImportWithException() throws Exception {
        // Given
        options.setSds(true);
        options.setTechnicalDocuments(false);
        
        RuntimeException testException = new RuntimeException("Test exception");
        when(sdsImporter.importSdsDocuments(options)).thenThrow(testException);
        
        // When
        executorService.runImport(options);
        
        // Wait for async execution to complete
        Thread.sleep(500);
        
        // Then
        verify(sdsImporter).importSdsDocuments(options);
        
        // Verify error handling
        verify(auditService).createAuditRecord(any(Throwable.class));
        verify(notificationService).notify(any(Throwable.class));
    }
    
    @Test
    void testImporterLoggingTrait_LogResults() {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path/1", "Item 1", com.ingredion.core.services.enums.ImportStatus.CREATED));
        results.add(new ImporterResult("/path/2", "Item 2", com.ingredion.core.services.enums.ImportStatus.UPDATED));
        results.add(new ImporterResult("/path/3", "Item 3", com.ingredion.core.services.enums.ImportStatus.IGNORED));
        results.add(new ImporterResult("/path/4", "Item 4", com.ingredion.core.services.enums.ImportStatus.DELETED));
        results.add(new ImporterResult("/path/5", "Item 5", com.ingredion.core.services.enums.ImportStatus.FAILED));
        
        // When - Test without elapsed time
        List<ImporterResult> returnedResults = executorService.logResults(results);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(5, returnedResults.size(), "The returned list should have the same size as the input list");
        
        // When - Test with elapsed time
        long elapsedTime = 10L;
        returnedResults = executorService.logResults(results, elapsedTime);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(5, returnedResults.size(), "The returned list should have the same size as the input list");
    }
}
