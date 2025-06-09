package com.ingredion.core.services.sds.models;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.RepositoryException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SdsLocaleTest {

    @Test
    void testConstructorAndGetters() {
        // Given
        String region = "NA";
        String language = "English";
        String languageCode = "en";

        // When
        SdsLocale sdsLocale = new SdsLocale(region, language, languageCode);

        // Then
        assertEquals(region, sdsLocale.getRegion());
        assertEquals(language, sdsLocale.getLanguage());
        assertEquals(languageCode, sdsLocale.getLanguageCode());
    }

    @Test
    void testFromNodeWithAllProperties() throws RepositoryException {
        // Given
        Node node = Mockito.mock(Node.class);
        Property regionProperty = Mockito.mock(Property.class);
        Property languageProperty = Mockito.mock(Property.class);
        Property languageCodeProperty = Mockito.mock(Property.class);

        when(node.getProperty("region")).thenReturn(regionProperty);
        when(node.getProperty("language")).thenReturn(languageProperty);
        when(node.hasProperty("languageCode")).thenReturn(true);
        when(node.getProperty("languageCode")).thenReturn(languageCodeProperty);

        when(regionProperty.getString()).thenReturn("NA");
        when(languageProperty.getString()).thenReturn("English");
        when(languageCodeProperty.getString()).thenReturn("en");

        // When
        SdsLocale sdsLocale = SdsLocale.fromNode(node);

        // Then
        assertNotNull(sdsLocale);
        assertEquals("NA", sdsLocale.getRegion());
        assertEquals("English", sdsLocale.getLanguage());
        assertEquals("en", sdsLocale.getLanguageCode());
    }

    @Test
    void testFromNodeWithoutLanguageCode() throws RepositoryException {
        // Given
        Node node = Mockito.mock(Node.class);
        Property regionProperty = Mockito.mock(Property.class);
        Property languageProperty = Mockito.mock(Property.class);

        when(node.getProperty("region")).thenReturn(regionProperty);
        when(node.getProperty("language")).thenReturn(languageProperty);
        when(node.hasProperty("languageCode")).thenReturn(false);

        when(regionProperty.getString()).thenReturn("NA");
        when(languageProperty.getString()).thenReturn("English");

        // When
        SdsLocale sdsLocale = SdsLocale.fromNode(node);

        // Then
        assertNotNull(sdsLocale);
        assertEquals("NA", sdsLocale.getRegion());
        assertEquals("English", sdsLocale.getLanguage());
        assertEquals("", sdsLocale.getLanguageCode());
    }

    @Test
    void testFromNodeWithRepositoryException() throws RepositoryException {
        // Given
        Node node = Mockito.mock(Node.class);
        when(node.getProperty("region")).thenThrow(new RepositoryException("Test exception"));

        // When
        SdsLocale sdsLocale = SdsLocale.fromNode(node);

        // Then
        assertNull(sdsLocale);
    }

    @Test
    void testToString() {
        // Given
        SdsLocale sdsLocale = new SdsLocale("NA", "English", "en");

        // When
        String result = sdsLocale.toString();

        // Then
        assertEquals("SdsLocale(region=NA, language=English, languageCode=en)", result);
    }
}
