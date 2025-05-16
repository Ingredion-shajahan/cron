package com.ingredion.core.services.options;
import org.apache.sling.api.SlingHttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

class ImporterOptionsTest {

    @Mock
    SlingHttpServletRequest request;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void technicalDocsAndForceParsedTrue() {
        // Arrange
        String[] optionValues = {"technicalDocuments", "force"};
        lenient().when(request.getParameterValues("options")).thenReturn(optionValues);
        lenient().when(request.getParameter("assetLimit")).thenReturn("99");

        // Act
        ImporterOptions options = ImporterOptions.fromRequest(request);

        // Assert
        assertTrue(options.getTechnicalDocuments());
        assertTrue(options.getForce());
        assertFalse(options.getSds());
        assertEquals(99, options.getAssetLimit());
    }

    @Test
    void sdsParsedTrueAssetLimitSkippedOnInvalid() {
        lenient().when(request.getParameterValues("options")).thenReturn(new String[]{"sds"});
        lenient().when(request.getParameter("assetLimit")).thenReturn("notanumber");

        ImporterOptions options = ImporterOptions.fromRequest(request);

        assertFalse(options.getTechnicalDocuments());
        assertFalse(options.getForce());
        assertTrue(options.getSds());
        assertEquals(-1, options.getAssetLimit());
    }

    @Test
    void optionsNullSafeAndDefaultAssetLimit() {
        lenient().when(request.getParameterValues("options")).thenReturn(null);
        lenient().when(request.getParameter("assetLimit")).thenReturn(null);

        ImporterOptions options = ImporterOptions.fromRequest(request);

        assertFalse(options.getTechnicalDocuments());
        assertFalse(options.getForce());
        assertFalse(options.getSds());
        assertEquals(-1, options.getAssetLimit());
    }

    @Test
    void testReflectionSetPrivateField() throws Exception {
        ImporterOptions options = new ImporterOptions();

        // Set private field using reflection
        Field forceField = ImporterOptions.class.getDeclaredField("force");
        forceField.setAccessible(true);
        forceField.set(options, true);

        assertTrue(options.getForce());
    }
}
