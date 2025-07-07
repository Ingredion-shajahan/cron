package com.ingredion.core.services.traits;

import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ImporterLoggingTraitTest {

    // Create a concrete implementation of the trait for testing
    private static class TestImporterLogging implements ImporterLoggingTrait {
        // No additional implementation needed
    }

    @Test
    void testLogResults_WithoutElapsedTime() {
        // Given
        TestImporterLogging testLogger = new TestImporterLogging();
        List<ImporterResult> results = createTestResults();
        
        // When
        List<ImporterResult> returnedResults = testLogger.logResults(results);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(5, returnedResults.size(), "The returned list should have the same size as the input list");
    }
    
    @Test
    void testLogResults_WithElapsedTime() {
        // Given
        TestImporterLogging testLogger = new TestImporterLogging();
        List<ImporterResult> results = createTestResults();
        long elapsedTime = 10L;
        
        // When
        List<ImporterResult> returnedResults = testLogger.logResults(results, elapsedTime);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(5, returnedResults.size(), "The returned list should have the same size as the input list");
    }
    
    @Test
    void testLogResults_WithEmptyList() {
        // Given
        TestImporterLogging testLogger = new TestImporterLogging();
        List<ImporterResult> results = new ArrayList<>();
        
        // When
        List<ImporterResult> returnedResults = testLogger.logResults(results);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(0, returnedResults.size(), "The returned list should be empty");
    }
    
    @Test
    void testLogResults_WithAllStatusTypes() {
        // Given
        TestImporterLogging testLogger = new TestImporterLogging();
        List<ImporterResult> results = new ArrayList<>();
        
        // Add one result for each possible ImportStatus
        for (ImportStatus status : ImportStatus.values()) {
            results.add(new ImporterResult("/path/" + status.name(), "Item " + status.name(), status));
        }
        
        // When
        List<ImporterResult> returnedResults = testLogger.logResults(results);
        
        // Then
        assertSame(results, returnedResults, "The logResults method should return the same list that was passed in");
        assertEquals(ImportStatus.values().length, returnedResults.size(), 
                "The returned list should have one entry for each ImportStatus");
    }
    
    private List<ImporterResult> createTestResults() {
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path/1", "Item 1", ImportStatus.CREATED));
        results.add(new ImporterResult("/path/2", "Item 2", ImportStatus.UPDATED));
        results.add(new ImporterResult("/path/3", "Item 3", ImportStatus.IGNORED));
        results.add(new ImporterResult("/path/4", "Item 4", ImportStatus.DELETED));
        results.add(new ImporterResult("/path/5", "Item 5", ImportStatus.FAILED));
        return results;
    }
}
