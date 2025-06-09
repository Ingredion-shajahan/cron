package com.ingredion.core.services.sds.services.impl;

import com.ingredion.core.services.sds.models.SdsLocale;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.List;
import java.util.Map;

import static com.ingredion.core.services.constants.IngredionImporterConstants.LOCALES_PATH;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultSdsLocaleServiceTest {

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Session session;

    @Mock
    private Node parentNode;

    @Mock
    private NodeIterator nodeIterator;

    @Mock
    private Node localeNode1;

    @Mock
    private Node localeNode2;

    @Mock
    private Property regionProperty1;

    @Mock
    private Property languageProperty1;

    @Mock
    private Property languageCodeProperty1;

    @Mock
    private Property regionProperty2;

    @Mock
    private Property languageProperty2;

    @Mock
    private Property languageCodeProperty2;

    @InjectMocks
    private DefaultSdsLocaleService sdsLocaleService;

    @BeforeEach
    void setUp() throws Exception {
        // No setup needed beyond the mocks
    }


    void testGetSdsLocalesSuccess() throws LoginException, RepositoryException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(LOCALES_PATH)).thenReturn(parentNode);
        when(parentNode.getNodes()).thenReturn(nodeIterator);
        
        // Mock two locale nodes
        when(nodeIterator.hasNext()).thenReturn(true, true, false);
        when(nodeIterator.nextNode()).thenReturn(localeNode1, localeNode2);
        
        // Mock properties for first locale
        when(localeNode1.getProperty("region")).thenReturn(regionProperty1);
        when(localeNode1.getProperty("language")).thenReturn(languageProperty1);
        when(localeNode1.hasProperty("languageCode")).thenReturn(true);
        when(localeNode1.getProperty("languageCode")).thenReturn(languageCodeProperty1);
        when(regionProperty1.getString()).thenReturn("NA");
        when(languageProperty1.getString()).thenReturn("English");
        when(languageCodeProperty1.getString()).thenReturn("en");
        
        // Mock properties for second locale
        when(localeNode2.getProperty("region")).thenReturn(regionProperty2);
        when(localeNode2.getProperty("language")).thenReturn(languageProperty2);
        when(localeNode2.hasProperty("languageCode")).thenReturn(true);
        when(localeNode2.getProperty("languageCode")).thenReturn(languageCodeProperty2);
        when(regionProperty2.getString()).thenReturn("EU");
        when(languageProperty2.getString()).thenReturn("French");
        when(languageCodeProperty2.getString()).thenReturn("fr");

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // Verify first locale
        SdsLocale locale1 = result.get(0);
        assertEquals("NA", locale1.getRegion());
        assertEquals("English", locale1.getLanguage());
        assertEquals("en", locale1.getLanguageCode());
        
        // Verify second locale
        SdsLocale locale2 = result.get(1);
        assertEquals("EU", locale2.getRegion());
        assertEquals("French", locale2.getLanguage());
        assertEquals("fr", locale2.getLanguageCode());
        
        // Verify resource resolver was closed
        verify(resourceResolver).close();
    }

    @Test
    void testGetSdsLocalesWithLoginException() throws LoginException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenThrow(new LoginException("Test login exception"));

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    void testGetSdsLocalesWithRepositoryException() throws LoginException, RepositoryException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(LOCALES_PATH)).thenThrow(new RepositoryException("Test repository exception"));

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        // Verify resource resolver was closed
        verify(resourceResolver).close();
    }

    @Test
    void testGetSdsLocalesWithNullSession() throws LoginException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(null);

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
    }

    void testGetSdsLocalesWithNullParentNode() throws LoginException, RepositoryException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(LOCALES_PATH)).thenReturn(null);

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        // Verify resource resolver was closed
        verify(resourceResolver).close();
    }

    void testGetSdsLocalesWithNodeError() throws LoginException, RepositoryException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(anyMap())).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        when(session.getNode(LOCALES_PATH)).thenReturn(parentNode);
        when(parentNode.getNodes()).thenReturn(nodeIterator);
        
        // Mock node with error
        when(nodeIterator.hasNext()).thenReturn(true, false);
        when(nodeIterator.nextNode()).thenReturn(localeNode1);
        when(localeNode1.getProperty("region")).thenThrow(new RepositoryException("Test property exception"));

        // When
        List<SdsLocale> result = sdsLocaleService.getSdsLocales();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        // Verify resource resolver was closed
        verify(resourceResolver).close();
    }

    @Test
    void testActivateAndDeactivate() {
        // Given
        DefaultSdsLocaleService service = new DefaultSdsLocaleService();
        
        // When
        service.activate();
        service.deactivate();
        
        // Then
        // No exceptions should be thrown
    }

    @Test
    void testGetterAndSetter() {
        // Given
        ResourceResolverFactory factory = mock(ResourceResolverFactory.class);
        
        // When
        sdsLocaleService.setResourceResolverFactory(factory);
        
        // Then
        assertEquals(factory, sdsLocaleService.getResourceResolverFactory());
    }

    @Test
    void testServiceResolverParams() throws LoginException {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(argThat(map -> 
            "sdsLocaleService".equals(map.get(ResourceResolverFactory.SUBSERVICE)))
        )).thenReturn(resourceResolver);
        when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        
        // When
        sdsLocaleService.getSdsLocales();
        
        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(argThat(map -> 
            "sdsLocaleService".equals(map.get(ResourceResolverFactory.SUBSERVICE))
        ));
    }
}
