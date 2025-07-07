package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.*;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.resource.*;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ContentFragmentServiceimplTest {

    @InjectMocks
    private ContentFragmentServiceimpl contentFragmentService;

    @Mock
    private ResourceResolverFactory resolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Resource cfmResource;

    @Mock
    private Resource parentResource;

    @Mock
    private Resource cfResource;

    @Mock
    private FragmentTemplate fragmentTemplate;

    @Mock
    private ContentFragment contentFragment;

    @Mock
    private ContentElement contentElement;

    @Mock
    private FragmentData fragmentData;

    private static final String TEST_CF_MODEL_PATH = "/conf/test/settings/dam/cfm/models/test-model";
    private static final String TEST_FRAGMENT_PARENT = "/content/dam/test/fragments";
    private static final String TEST_FRAGMENT_NAME = "test-fragment";
    private static final String TEST_ELEMENT_NAME = "testElement";

    @BeforeEach
    void setUp() {
        // Default mock behavior
        when(resourceResolver.getResource(TEST_CF_MODEL_PATH)).thenReturn(cfmResource);
        when(cfmResource.adaptTo(FragmentTemplate.class)).thenReturn(fragmentTemplate);
        when(contentFragment.getElement(anyString())).thenReturn(contentElement);
        when(contentElement.getValue()).thenReturn(fragmentData);
    }
    
    // Define common variables used in tests
    private List<ImporterResult> results = new ArrayList<>();
    private Map<String, Object> appMap = new HashMap<>();

    @Test
    void testGetFragmentTpl_Success() {
        // Test
        FragmentTemplate result = contentFragmentService.getFragmentTpl(resourceResolver, TEST_CF_MODEL_PATH);

        // Verify
        assertNotNull(result);
        assertEquals(fragmentTemplate, result);
        verify(resourceResolver).getResource(TEST_CF_MODEL_PATH);
        verify(cfmResource).adaptTo(FragmentTemplate.class);
    }

    @Test
    void testGetFragmentTpl_ResourceNotFound() {
        // Setup
        when(resourceResolver.getResource(TEST_CF_MODEL_PATH)).thenReturn(null);

        // Test
        FragmentTemplate result = contentFragmentService.getFragmentTpl(resourceResolver, TEST_CF_MODEL_PATH);

        // Verify
        assertNull(result);
        verify(resourceResolver).getResource(TEST_CF_MODEL_PATH);
        verify(cfmResource, never()).adaptTo(FragmentTemplate.class);
    }

    @Test
    void testGetOrCreateFragment_ExistingFragment() throws Exception {
        // Setup
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);
            
            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(cfResource);
            when(cfResource.adaptTo(ContentFragment.class)).thenReturn(contentFragment);

            // Test
            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap);

            // Verify
            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getChild(TEST_FRAGMENT_NAME);
            verify(cfResource).adaptTo(ContentFragment.class);
            verify(fragmentTemplate, never()).createFragment(any(), anyString(), anyString());
        }
    }

    @Test
    void testGetOrCreateFragment_CreateNewFragment() throws Exception {
        // Setup
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);
            
            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenReturn(contentFragment);

            // Test
            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap);

            // Verify
            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getChild(TEST_FRAGMENT_NAME);
            verify(fragmentTemplate).createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME);
        }
    }

    @Test
    void testGetOrCreateFragment_ParentIsContentFragment() throws Exception {
        // Setup
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);
            
            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(contentFragment);
            when(parentResource.getParent()).thenReturn(cfResource);
            when(cfResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(cfResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenReturn(contentFragment);

            // Test
            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap);

            // Verify
            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getParent();
            verify(cfResource).getChild(TEST_FRAGMENT_NAME);
            verify(fragmentTemplate).createFragment(cfResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME);
        }
    }

    @Test
    void testGetOrCreateFragment_EmptyFragmentName() throws Exception {
        // Test
        ContentFragment result = contentFragmentService.getOrCreateFragment(
                resourceResolver,
                TEST_FRAGMENT_PARENT,
                "",
                fragmentTemplate,
                results, appMap);

        // Verify
        assertNull(result);
        // We can't verify static methods this way, so we just verify no interactions with mocks
        verifyNoInteractions(parentResource, cfResource);
    }

    @Test
    void testGetOrCreateFragment_PersistenceException() throws Exception {
        // Setup
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenThrow(new PersistenceException("Test exception"));

            // Test
            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap);

            // Verify
            assertNull(result);
        }
    }

    @Test
    void testGetOrCreateFragment_ContentFragmentException() throws Exception {
        // Setup
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);
            
            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenThrow(new ContentFragmentException("Test exception"));

            // Test
            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap);

            // Verify
            assertNull(result);
        }
    }

    @Test
    void testSetContent_String() throws Exception {
        // Setup
        String testValue = "Test String Value";
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(contentElement).setContent(testValue, contentElement.getContentType());
    }

    @Test
    void testSetContent_Calendar() throws Exception {
        // Setup
        Calendar testValue = Calendar.getInstance();
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_Integer() throws Exception {
        // Setup
        Integer testValue = 42;
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_Boolean() throws Exception {
        // Setup
        Boolean testValue = true;
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_StringArray() throws Exception {
        // Setup
        String[] testValue = new String[]{"value1", "value2"};
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_StringList() throws Exception {
        // Setup
        List<String> testValue = Arrays.asList("value1", "value2");
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(new String[]{"value1", "value2"});
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_IntegerList() throws Exception {
        // Setup
        List<Integer> testValue = Arrays.asList(1, 2, 3);
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(fragmentData).setValue(new Integer[]{1, 2, 3});
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_EmptyList() throws Exception {
        // Setup
        List<String> testValue = new ArrayList<>();
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_OtherObject() throws Exception {
        // Setup
        Object testValue = new Object();
        
        // Test
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(contentElement).setContent(testValue.toString(), contentElement.getContentType());
    }

    @Test
    void testSetContent_ContentFragmentException() throws Exception {
        // Setup
        String testValue = "Test String Value";
        doThrow(new ContentFragmentException("Test exception"))
            .when(contentElement).setContent(anyString(), anyString());
        
        // Test - should not throw exception
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);
        
        // Verify
        verify(contentElement).setContent(testValue, contentElement.getContentType());
    }

    @Test
    void testPopulateContentFragment() throws Exception {
        // Setup
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn(TEST_ELEMENT_NAME);
        
        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);
        
        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");
        
        // Test
        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);
        
        // Verify - use atLeastOnce() since getElement is called multiple times
        verify(contentFragment, atLeastOnce()).getElement(TEST_ELEMENT_NAME);
        verify(contentElement).setContent("Test Value", contentElement.getContentType());
    }

    @Test
    void testPopulateContentFragment_FieldNotInTemplate() throws Exception {
        // Setup
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn("differentElement");
        
        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);
        
        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");
        
        // Test
        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);
        
        // Verify
        verify(contentFragment, never()).getElement(TEST_ELEMENT_NAME);
    }

    @Test
    void testPopulateContentFragment_ElementNotFound() throws Exception {
        // Setup
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn(TEST_ELEMENT_NAME);
        
        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);
        
        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");
        
        when(contentFragment.getElement(TEST_ELEMENT_NAME)).thenReturn(null);
        
        // Test
        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);
        
        // Verify - use atLeastOnce() since getElement is called multiple times
        verify(contentFragment, atLeastOnce()).getElement(TEST_ELEMENT_NAME);
        verify(contentElement, never()).setContent(anyString(), anyString());
    }
}
