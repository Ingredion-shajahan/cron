package com.ingredion.core.services.result;

import com.ingredion.core.services.enums.ImportStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImporterExecutionResultTest {

    @Test
    void testConstructorAndGetters() {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path1", "Title 1", ImportStatus.CREATED));
        results.add(new ImporterResult("/path2", "Title 2", ImportStatus.UPDATED));
        long duration = 42L;

        // When
        ImporterExecutionResult executionResult = new ImporterExecutionResult(results, duration);

        // Then
        assertEquals(2, executionResult.getResults().size());
        assertEquals(duration, executionResult.getDuration());
        assertEquals("/path1", executionResult.getResults().get(0).getPath());
        assertEquals("Title 1", executionResult.getResults().get(0).getTitle());
        assertEquals(ImportStatus.CREATED, executionResult.getResults().get(0).getStatus());
        assertEquals("/path2", executionResult.getResults().get(1).getPath());
        assertEquals("Title 2", executionResult.getResults().get(1).getTitle());
        assertEquals(ImportStatus.UPDATED, executionResult.getResults().get(1).getStatus());
    }

    @Test
    void testSettersAndGetters() {
        // Given
        List<ImporterResult> initialResults = new ArrayList<>();
        initialResults.add(new ImporterResult("/path1", "Title 1", ImportStatus.CREATED));
        long initialDuration = 42L;
        ImporterExecutionResult executionResult = new ImporterExecutionResult(initialResults, initialDuration);

        // When
        List<ImporterResult> newResults = new ArrayList<>();
        newResults.add(new ImporterResult("/path2", "Title 2", ImportStatus.UPDATED));
        newResults.add(new ImporterResult("/path3", "Title 3", ImportStatus.DELETED));
        long newDuration = 100L;
        executionResult.setResults(newResults);
        executionResult.setDuration(newDuration);

        // Then
        assertEquals(2, executionResult.getResults().size());
        assertEquals(newDuration, executionResult.getDuration());
        assertEquals("/path2", executionResult.getResults().get(0).getPath());
        assertEquals("Title 2", executionResult.getResults().get(0).getTitle());
        assertEquals(ImportStatus.UPDATED, executionResult.getResults().get(0).getStatus());
        assertEquals("/path3", executionResult.getResults().get(1).getPath());
        assertEquals("Title 3", executionResult.getResults().get(1).getTitle());
        assertEquals(ImportStatus.DELETED, executionResult.getResults().get(1).getStatus());
    }

    @Test
    void testConstructorWithNullResults() {
        // Given
        long duration = 42L;

        // When
        ImporterExecutionResult executionResult = new ImporterExecutionResult(null, duration);

        // Then
        assertNull(executionResult.getResults());
        assertEquals(duration, executionResult.getDuration());
    }

    @Test
    void testSetNullResults() {
        // Given
        List<ImporterResult> initialResults = new ArrayList<>();
        initialResults.add(new ImporterResult("/path1", "Title 1", ImportStatus.CREATED));
        long initialDuration = 42L;
        ImporterExecutionResult executionResult = new ImporterExecutionResult(initialResults, initialDuration);

        // When
        executionResult.setResults(null);

        // Then
        assertNull(executionResult.getResults());
        assertEquals(initialDuration, executionResult.getDuration());
    }

    @Test
    void testDefensiveCopy() {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path1", "Title 1", ImportStatus.CREATED));
        results.add(new ImporterResult("/path2", "Title 2", ImportStatus.UPDATED));
        long duration = 42L;
        ImporterExecutionResult executionResult = new ImporterExecutionResult(results, duration);

        // When - Modify the original list
        results.add(new ImporterResult("/path3", "Title 3", ImportStatus.DELETED));

        // Then - The execution result should not be affected
        assertEquals(2, executionResult.getResults().size());
        
        // When - Modify the list returned by getResults
        List<ImporterResult> returnedResults = executionResult.getResults();
        returnedResults.add(new ImporterResult("/path4", "Title 4", ImportStatus.FAILED));
        
        // Then - The execution result should not be affected
        assertEquals(2, executionResult.getResults().size());
    }
}
