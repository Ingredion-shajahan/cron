package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.*;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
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

    @Mock
    private ImporterOptions importerOptions;

    @Mock
    private ImportStatus status;

    private static final String TEST_CF_MODEL_PATH = "/conf/test/settings/dam/cfm/models/test-model";
    private static final String TEST_FRAGMENT_PARENT = "/content/dam/test/fragments";
    private static final String TEST_FRAGMENT_NAME = "test-fragment";
    private static final String TEST_ELEMENT_NAME = "testElement";

    @BeforeEach
    void setUp() {
        importerOptions.setProducts(true);

        when(resourceResolver.getResource(TEST_CF_MODEL_PATH)).thenReturn(cfmResource);
        when(cfmResource.adaptTo(FragmentTemplate.class)).thenReturn(fragmentTemplate);
        when(contentFragment.getElement(anyString())).thenReturn(contentElement);
        when(contentElement.getValue()).thenReturn(fragmentData);
    }

    @Test
    void testGetFragmentTpl_Success() {
        FragmentTemplate result = contentFragmentService.getFragmentTpl(resourceResolver, TEST_CF_MODEL_PATH);

        assertNotNull(result);
        assertEquals(fragmentTemplate, result);
        verify(resourceResolver).getResource(TEST_CF_MODEL_PATH);
        verify(cfmResource).adaptTo(FragmentTemplate.class);
    }

    @Test
    void testGetFragmentTpl_ResourceNotFound() {
        when(resourceResolver.getResource(TEST_CF_MODEL_PATH)).thenReturn(null);

        FragmentTemplate result = contentFragmentService.getFragmentTpl(resourceResolver, TEST_CF_MODEL_PATH);

        assertNull(result);
        verify(resourceResolver).getResource(TEST_CF_MODEL_PATH);
        verify(cfmResource, never()).adaptTo(FragmentTemplate.class);
    }

    @Test
    void testGetOrCreateFragment_ExistingFragment() throws Exception {
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);

            when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(cfResource);
            when(cfResource.adaptTo(ContentFragment.class)).thenReturn(contentFragment);

            List<ImporterResult> results = new ArrayList<>();
            Map<String, Object> appMap = new HashMap<>();

            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap, importerOptions);

            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getChild(TEST_FRAGMENT_NAME);
            verify(cfResource).adaptTo(ContentFragment.class);
            verify(fragmentTemplate, never()).createFragment(any(), anyString(), anyString());
        }
    }

    @Test
    void testGetOrCreateFragment_CreateNewFragment() throws Exception {
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);

            when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenReturn(contentFragment);

            List<ImporterResult> results = new ArrayList<>();
            Map<String, Object> appMap = new HashMap<>();

            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap, importerOptions);

            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getChild(TEST_FRAGMENT_NAME);
            verify(fragmentTemplate).createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME);
        }
    }

    @Test
    void testGetOrCreateFragment_ParentIsContentFragment() throws Exception {
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);

            when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(contentFragment);
            when(parentResource.getParent()).thenReturn(cfResource);
            when(cfResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(cfResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenReturn(contentFragment);

            List<ImporterResult> results = new ArrayList<>();
            Map<String, Object> appMap = new HashMap<>();

            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap, importerOptions);

            assertNotNull(result);
            assertEquals(contentFragment, result);
            verify(parentResource).getParent();
            verify(cfResource).getChild(TEST_FRAGMENT_NAME);
            verify(fragmentTemplate).createFragment(cfResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME);
        }
    }

    @Test
    void testGetOrCreateFragment_EmptyFragmentName() throws Exception {
        when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

        List<ImporterResult> results = new ArrayList<>();
        Map<String, Object> appMap = new HashMap<>();

        ContentFragment result = contentFragmentService.getOrCreateFragment(
                resourceResolver,
                TEST_FRAGMENT_PARENT,
                "",
                fragmentTemplate,
                results, appMap, importerOptions);

        assertNull(result);
        verifyNoInteractions(parentResource, cfResource);
    }

    @Test
    void testGetOrCreateFragment_PersistenceException() throws Exception {
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenThrow(new PersistenceException("Test exception"));

            when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

            List<ImporterResult> results = new ArrayList<>();
            Map<String, Object> appMap = new HashMap<>();

            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap, importerOptions);

            assertNull(result);
        }
    }

    @Test
    void testGetOrCreateFragment_ContentFragmentException() throws Exception {
        try (MockedStatic<ResourceUtil> resourceUtilMock = Mockito.mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getOrCreateResource(
                    eq(resourceResolver),
                    eq(TEST_FRAGMENT_PARENT),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(JcrResourceConstants.NT_SLING_FOLDER),
                    eq(false)
            )).thenReturn(parentResource);

            when(fragmentTemplate.getElements()).thenReturn(Collections.emptyIterator());

            when(parentResource.adaptTo(ContentFragment.class)).thenReturn(null);
            when(parentResource.getChild(TEST_FRAGMENT_NAME)).thenReturn(null);
            when(fragmentTemplate.createFragment(parentResource, TEST_FRAGMENT_NAME, TEST_FRAGMENT_NAME))
                    .thenThrow(new ContentFragmentException("Test exception"));

            List<ImporterResult> results = new ArrayList<>();
            Map<String, Object> appMap = new HashMap<>();

            ContentFragment result = contentFragmentService.getOrCreateFragment(
                    resourceResolver,
                    TEST_FRAGMENT_PARENT,
                    TEST_FRAGMENT_NAME,
                    fragmentTemplate,
                    results, appMap, importerOptions);

            assertNull(result);
        }
    }

    @Test
    void testSetContent_String() throws Exception {
        String testValue = "Test String Value";

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(contentElement).setContent(testValue, contentElement.getContentType());
    }

    @Test
    void testSetContent_Calendar() throws Exception {
        Calendar testValue = Calendar.getInstance();

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_Integer() throws Exception {
        Integer testValue = 42;

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_Boolean() throws Exception {
        Boolean testValue = true;

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_StringArray() throws Exception {
        String[] testValue = new String[]{"value1", "value2"};

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(testValue);
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_StringList() throws Exception {
        List<String> testValue = Arrays.asList("value1", "value2");

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(new String[]{"value1", "value2"});
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_IntegerList() throws Exception {
        List<Integer> testValue = Arrays.asList(1, 2, 3);

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(fragmentData).setValue(new Integer[]{1, 2, 3});
        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_EmptyList() throws Exception {
        List<String> testValue = new ArrayList<>();

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(contentElement).setValue(fragmentData);
    }

    @Test
    void testSetContent_OtherObject() throws Exception {
        Object testValue = new Object();

        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(contentElement).setContent(testValue.toString(), contentElement.getContentType());
    }

    @Test
    void testSetContent_ContentFragmentException() throws Exception {
        String testValue = "Test String Value";
        doThrow(new ContentFragmentException("Test exception"))
                .when(contentElement).setContent(anyString(), anyString());

        // Should not throw an exception
        contentFragmentService.setContent(contentFragment, TEST_ELEMENT_NAME, testValue);

        verify(contentElement).setContent(testValue, contentElement.getContentType());
    }

    @Test
    void testPopulateContentFragment() throws Exception {
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn(TEST_ELEMENT_NAME);

        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);

        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");

        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);

        verify(contentFragment, atLeastOnce()).getElement(TEST_ELEMENT_NAME);
        verify(contentElement).setContent("Test Value", contentElement.getContentType());
    }

    @Test
    void testPopulateContentFragment_FieldNotInTemplate() throws Exception {
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn("differentElement");

        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);

        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");

        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);

        verify(contentFragment, never()).getElement(TEST_ELEMENT_NAME);
    }

    @Test
    void testPopulateContentFragment_ElementNotFound() throws Exception {
        ElementTemplate elementTemplate = mock(ElementTemplate.class);
        when(elementTemplate.getName()).thenReturn(TEST_ELEMENT_NAME);

        Iterator<ElementTemplate> elementIterator = Collections.singletonList(elementTemplate).iterator();
        when(fragmentTemplate.getElements()).thenReturn(elementIterator);

        Map<String, Object> fields = new HashMap<>();
        fields.put(TEST_ELEMENT_NAME, "Test Value");

        when(contentFragment.getElement(TEST_ELEMENT_NAME)).thenReturn(null);

        contentFragmentService.populateContentFragment(resourceResolver, contentFragment, fragmentTemplate, fields);

        verify(contentFragment, atLeastOnce()).getElement(TEST_ELEMENT_NAME);
        verify(contentElement, never()).setContent(anyString(), anyString());
    }
}
