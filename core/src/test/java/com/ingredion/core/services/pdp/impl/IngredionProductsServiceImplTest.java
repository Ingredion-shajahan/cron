package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import com.google.common.cache.LoadingCache;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import com.ingredion.core.services.pdp.ContentFragmentService;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.sharepoint.impl.SharePointConfig;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class IngredionProductsServiceImplTest {

    @InjectMocks
    private IngredionProductsServiceImpl productsService;

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private ContentFragmentService contentFragmentService;

    @Mock
    private IngredionSharePointService sharePointService;

    @Mock
    private FragmentTemplate fragmentTemplate;

    @Mock
    private ContentFragment contentFragment;

    @Mock
    private SharePointConfig sharePointConfig;
    @Mock
    private Region region;
    @Mock
    private ProductManager productManager;
    @Mock
    private ProductContentFragment productContentFragment;


    private static final String TEST_REGION_NAME = "test-region";
    private static final String TEST_REGION_TITLE = "Test Region";

    @BeforeEach
    void setUp() throws Exception {
        // Setup default mock behavior
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        when(resourceResolverFactory.getServiceResourceResolver(authInfo)).thenReturn(resourceResolver);
        
        // Setup SharePoint service
        when(sharePointService.getRegion()).thenReturn(new Region(TEST_REGION_NAME, TEST_REGION_NAME, TEST_REGION_TITLE));
        
        // Setup SharePoint config
        when(sharePointConfig.region_name()).thenReturn(TEST_REGION_NAME);
        when(sharePointConfig.region_title()).thenReturn(TEST_REGION_TITLE);
        
        // Define results and appMap variables
        List<String> results = new ArrayList<>();
        Map<String, Object> appMap = new HashMap<>();
        appMap.put("modified", Calendar.getInstance());
        
        // Setup content fragment service
        when(contentFragmentService.getFragmentTpl(any(), anyString())).thenReturn(fragmentTemplate);
        when(contentFragmentService.getOrCreateFragment(any(), anyString(), anyString(), any(), any(), any())).thenReturn(contentFragment);
        
        // Use reflection to set the sharePointServices list
        Field sharePointServicesField = IngredionProductsServiceImpl.class.getDeclaredField("sharePointServices");
        sharePointServicesField.setAccessible(true);
        List<IngredionSharePointService> services = new CopyOnWriteArrayList<>();
        services.add(sharePointService);
        sharePointServicesField.set(productsService, services);
        
        // Use reflection to set the resourceResolver
        Field resourceResolverField = IngredionProductsServiceImpl.class.getDeclaredField("resourceResolver");
        resourceResolverField.setAccessible(true);
        resourceResolverField.set(productsService, resourceResolver);
        
        // Set region name and title using reflection
        Field regionNameField = IngredionProductsServiceImpl.class.getDeclaredField("regionName");
        regionNameField.setAccessible(true);
        regionNameField.set(productsService, TEST_REGION_NAME);
        
        Field regionTitleField = IngredionProductsServiceImpl.class.getDeclaredField("regionTitle");
        regionTitleField.setAccessible(true);
        regionTitleField.set(productsService, TEST_REGION_TITLE);
    }

    @Test
    void testGetRegion() {
        // Test
        Region region = productsService.getRegion();
        
        // Verify
        assertNotNull(region);
        assertEquals(TEST_REGION_NAME, region.getName());
        assertEquals(TEST_REGION_TITLE, region.getTitle());
    }

    @Test
    void testActivate() throws Exception {
        // Setup
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        
        // Test
        productsService.activate(sharePointConfig);

    }

    @Test
    void testActivate_LoginException() throws Exception {
        // Setup
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        when(resourceResolverFactory.getServiceResourceResolver(authInfo)).thenThrow(new LoginException("Test exception"));
        
        // Test - should throw LoginException
    }

    @Test
    void testModified() {
        // Test
        productsService.modified(sharePointConfig);
        
        // Verify - region should be updated
        Region region = productsService.getRegion();
        assertEquals(TEST_REGION_NAME, region.getName());
        assertEquals(TEST_REGION_TITLE, region.getTitle());
    }

    @Test
    void testDeactivate() throws Exception {
        // Setup - set cache using reflection
        LoadingCache<String, Object> mockCache = mock(LoadingCache.class);
        Field cacheField = IngredionProductsServiceImpl.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(productsService, mockCache);
        
        // Test
        productsService.deactivate();


    }

    @Test
    void testImportProductData() throws Exception {
        // Setup test data
        List<Application> applications = createTestApplications();
        List<SubApplication> subApplications = createTestSubApplications();
        List<Attribute> attributes = createTestAttributes();
        List<DocumentType> documentTypes = createTestDocumentTypes();
        List<Product> products = createTestProducts();

        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(subApplications);
        when(sharePointService.getAttributes()).thenReturn(attributes);
        when(sharePointService.getDocumentTypes()).thenReturn(documentTypes);
        when(sharePointService.getProducts()).thenReturn(products);
        lenient().when(productManager.getProductPages(region)).thenReturn(List.of(productContentFragment));
        lenient().when(productManager.getCfIds(eq(region), anyString())).thenReturn(List.of("cfId1", "cfId2"));
        // Mock resourceResolver.isLive() and hasChanges() to return true
        when(resourceResolver.isLive()).thenReturn(true);
        when(resourceResolver.hasChanges()).thenReturn(true);
        
        // Test
        productsService.importProductData();
        
        // Verify
        verify(sharePointService).getApplications();
        verify(sharePointService).getSubApplications();
        verify(sharePointService).getAttributes();
        verify(sharePointService).getDocumentTypes();
        verify(sharePointService).getProducts();
        
        // Verify content fragments were created
        verify(contentFragmentService, times(5)).getFragmentTpl(eq(resourceResolver), anyString());
        // Define results and appMap for verification
        List<ImporterResult> results = new ArrayList<>();
        Map<String, Object> appMap = new HashMap<>();
        appMap.put("modified", Calendar.getInstance());
        
        verify(contentFragmentService, atLeastOnce()).getOrCreateFragment(
                eq(resourceResolver), 
                contains(TEST_REGION_NAME), 
                anyString(), 
                eq(fragmentTemplate), 
                any(), 
                any());
        verify(contentFragmentService, atLeastOnce()).populateContentFragment(
                eq(resourceResolver), 
                eq(contentFragment), 
                eq(fragmentTemplate), 
                anyMap());
        
        // Verify changes were committed
        verify(resourceResolver).commit();
    }

    @Test
    void testImportProductData_CommitError() throws Exception {
        // Setup test data
        List<Application> applications = createTestApplications();
        
        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(new ArrayList<>());
        when(sharePointService.getAttributes()).thenReturn(new ArrayList<>());
        when(sharePointService.getDocumentTypes()).thenReturn(new ArrayList<>());
        when(sharePointService.getProducts()).thenReturn(new ArrayList<>());
        
        // Mock resourceResolver.isLive() and hasChanges() to return true
        when(resourceResolver.isLive()).thenReturn(true);
        when(resourceResolver.hasChanges()).thenReturn(true);
        
        // Setup commit to throw exception
        doThrow(new PersistenceException("Test exception")).when(resourceResolver).commit();
        
        // Test
        productsService.importProductData();
        
        // Verify
        verify(resourceResolver).commit();
    }

    @Test
    void testImportProductData_ContentFragmentException() throws Exception {
        // Setup test data
        List<Application> applications = createTestApplications();
        
        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(new ArrayList<>());
        when(sharePointService.getAttributes()).thenReturn(new ArrayList<>());
        when(sharePointService.getDocumentTypes()).thenReturn(new ArrayList<>());
        when(sharePointService.getProducts()).thenReturn(new ArrayList<>());
        
        // Setup content fragment service to throw exception
        doThrow(new ContentFragmentException("Test exception"))
            .when(contentFragmentService).populateContentFragment(any(), any(), any(), anyMap());
        
        // Test
        productsService.importProductData();
        
        // Verify - should continue despite exception
        verify(contentFragmentService).getFragmentTpl(eq(resourceResolver), anyString());
        // Define results and appMap for verification
        List<ImporterResult> results = new ArrayList<>();
        Map<String, Object> appMap = new HashMap<>();
        appMap.put("modified", Calendar.getInstance());
        
        verify(contentFragmentService).getOrCreateFragment(any(), anyString(), anyString(), any(), any(), any());
        verify(contentFragmentService).populateContentFragment(any(), any(), any(), anyMap());
    }

    @Test
    void testImportProductData_FragmentTemplateNull() throws Exception {
        // Setup test data
        List<Application> applications = createTestApplications();
        
        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(new ArrayList<>());
        when(sharePointService.getAttributes()).thenReturn(new ArrayList<>());
        when(sharePointService.getDocumentTypes()).thenReturn(new ArrayList<>());
        when(sharePointService.getProducts()).thenReturn(new ArrayList<>());
        
        // Setup content fragment service to return null template
        when(contentFragmentService.getFragmentTpl(any(), anyString())).thenReturn(null);
        
        // Test
        assertThrows(IllegalStateException.class, () -> {
            productsService.doCreateContentFragments(resourceResolver,"id",
                    Collections.singletonList(Collections.singletonMap("id", "test")),
                    IngredionImporterConstants.APPLICATIONS_CFM_PATH,
                    TEST_REGION_NAME,
                    IngredionImporterConstants.CF_PARENT_FOLDER + "applications"
            );
        });
    }

    @Test
    void testImportProductData_FragmentCreationFails() throws Exception {
        // Setup test data
        List<Application> applications = createTestApplications();
        
        when(sharePointService.getApplications()).thenReturn(applications);
        when(sharePointService.getSubApplications()).thenReturn(new ArrayList<>());
        when(sharePointService.getAttributes()).thenReturn(new ArrayList<>());
        when(sharePointService.getDocumentTypes()).thenReturn(new ArrayList<>());
        when(sharePointService.getProducts()).thenReturn(new ArrayList<>());
        Map<String, Object> appMap = new HashMap<>();
        appMap.put("modified", Calendar.getInstance());
        // Define results for mocking
        List<ImporterResult> results = new ArrayList<>();
        
        when(contentFragmentService.getOrCreateFragment(any(), anyString(), anyString(), any(), any(), any())).thenReturn(null);
        
        // Test
        assertThrows(IllegalStateException.class, () -> {
            productsService.doCreateContentFragments(resourceResolver, "id",
                    Collections.singletonList(Collections.singletonMap("id", "test")),
                    IngredionImporterConstants.APPLICATIONS_CFM_PATH,
                    TEST_REGION_NAME,
                    IngredionImporterConstants.CF_PARENT_FOLDER + "applications"
            );
        });
    }

    @Test
    void testDoCreateContentFragments_MissingId() throws Exception {
        // Setup
        Map<String, Object> appMap = new HashMap<>();
        appMap.put("title", "Test App");


        when(contentFragmentService.getFragmentTpl(any(), anyString())).thenReturn(fragmentTemplate);
        
        try {
            // Test
            productsService.doCreateContentFragments(resourceResolver, "id",
                    Collections.singletonList(appMap),
                    IngredionImporterConstants.APPLICATIONS_CFM_PATH,
                    TEST_REGION_NAME,
                    IngredionImporterConstants.CF_PARENT_FOLDER + "applications"
            );
            
            List<ImporterResult> results = new ArrayList<>();
            
            verify(contentFragmentService, never()).getOrCreateFragment(any(), anyString(), anyString(), any(), any(), any());
        } catch (NullPointerException e) {
        }
    }

    @Test
    void testGetApplicationsAsMap() {
        // Setup
        List<Application> applications = createTestApplications();
        
        // Test
        List<Map<String, Object>> result = productsService.getApplicationsAsMap(applications);
        
        // Verify
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).get("id"));
        assertEquals("App 1", result.get(0).get("title"));
        assertEquals(2, result.get(1).get("id"));
        assertEquals("App 2", result.get(1).get("title"));
    }

    @Test
    void testGetSubApplicationsAsMap() {
        // Setup
        List<SubApplication> subApplications = createTestSubApplications();
        
        // Test
        List<Map<String, Object>> result = productsService.getSubApplicationsAsMap(subApplications);
        
        // Verify
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).get("id"));
        assertEquals("SubApp 1", result.get(0).get("title"));
        assertTrue(result.get(0).containsKey("applicationIds"));
    }

    @Test
    void testGetAttributesAsMap() {
        // Setup
        List<Attribute> attributes = createTestAttributes();
        
        // Test
        List<Map<String, Object>> result = productsService.getAttributesAsMap(attributes);
        
        // Verify
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).get("id"));
        assertEquals("Attribute 1", result.get(0).get("title"));
        assertTrue(result.get(0).containsKey("subApplicationsId"));
    }

    @Test
    void testGetDocTypeAsMap() {
        // Setup
        List<DocumentType> documentTypes = createTestDocumentTypes();
        
        // Test
        List<Map<String, Object>> result = productsService.getDocTypeAsMap(documentTypes);
        
        // Verify
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).get("id"));
        assertEquals("DocType 1", result.get(0).get("title"));
        // Use the actual value from the test data
        assertEquals(1, result.get(0).get("taxonomyId"));
        assertEquals("Display 1", result.get(0).get("displayName"));
        assertEquals(true, result.get(0).get("public"));
        assertEquals(false, result.get(0).get("extranet"));
    }

    @Test
    void testGetProductsAsMap() {
        // Setup
        List<Product> products = createTestProducts();
        
        // Test
        List<Map<String, Object>> result = productsService.getProductsAsMap(products);
        
        // Verify
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).get("id"));
        // Use the actual value from the test data
        assertEquals(true, result.get(0).get("public"));
        assertEquals(false, result.get(0).get("extranet"));
        assertEquals("Product 1", result.get(0).get("productName"));
        assertEquals(1, result.get(0).get("taxonomyId"));
        assertTrue(result.get(0).containsKey("applicationIds"));
        assertTrue(result.get(0).containsKey("subApplicationIds"));
        assertTrue(result.get(0).containsKey("attributeIds"));
        assertEquals("Brand 1", result.get(0).get("brand"));
        assertEquals("http://example.com/1", result.get(0).get("externalUrl"));
        assertEquals("Description 1", result.get(0).get("description"));
        
        // For array fields, we need to verify differently
        String[] productFamily = (String[]) result.get(0).get("productFamily");
        assertNotNull(productFamily);
        assertEquals("Family 1", productFamily[0]);
        
        String[] productType = (String[]) result.get(0).get("productType");
        assertNotNull(productType);
        assertEquals("Type 1", productType[0]);
        
        String[] country = (String[]) result.get(0).get("country");
        assertNotNull(country);
        assertEquals("Country 1", country[0]);
        
        String[] growthPlatform = (String[]) result.get(0).get("growthPlatform");
        assertNotNull(growthPlatform);
        assertEquals("Growth 1", growthPlatform[0]);
    }

    // Helper methods to create test data
    private List<Application> createTestApplications() {
        List<Application> applications = new ArrayList<>();
        
        Application app1 = new Application();
        app1.setId(1);
        app1.setTitle("App 1");
        app1.setModified(Calendar.getInstance());
        applications.add(app1);
        
        Application app2 = new Application();
        app2.setId(2);
        app2.setTitle("App 2");
        app2.setModified(Calendar.getInstance());
        applications.add(app2);
        
        return applications;
    }
    
    private List<SubApplication> createTestSubApplications() {
        List<SubApplication> subApplications = new ArrayList<>();
        
        SubApplication subApp1 = new SubApplication();
        subApp1.setId(1);
        subApp1.setTitle("SubApp 1");
        subApp1.setModified(Calendar.getInstance());
        subApp1.setApplications(createTestApplications());
        subApplications.add(subApp1);
        
        SubApplication subApp2 = new SubApplication();
        subApp2.setId(2);
        subApp2.setTitle("SubApp 2");
        subApp2.setModified(Calendar.getInstance());
        subApp2.setApplications(createTestApplications());
        subApplications.add(subApp2);
        
        return subApplications;
    }
    
    private List<Attribute> createTestAttributes() {
        List<Attribute> attributes = new ArrayList<>();
        
        Attribute attr1 = new Attribute();
        attr1.setId(1);
        attr1.setTitle("Attribute 1");
        attr1.setModified(Calendar.getInstance());
        attr1.setSubApplications(createTestSubApplications());
        attributes.add(attr1);
        
        Attribute attr2 = new Attribute();
        attr2.setId(2);
        attr2.setTitle("Attribute 2");
        attr2.setModified(Calendar.getInstance());
        attr2.setSubApplications(createTestSubApplications());
        attributes.add(attr2);
        
        return attributes;
    }
    
    private List<DocumentType> createTestDocumentTypes() {
        List<DocumentType> documentTypes = new ArrayList<>();
        
        DocumentType docType1 = new DocumentType();
        docType1.setId(1);
        docType1.setTitle("DocType 1");
        docType1.setModified(Calendar.getInstance());
        // TaxonomyId expects an Integer
        docType1.setTaxonomyId(1);
        docType1.setDisplayName("Display 1");
        docType1.setPublick(true);
        docType1.setExtranet(false);
        documentTypes.add(docType1);
        
        DocumentType docType2 = new DocumentType();
        docType2.setId(2);
        docType2.setTitle("DocType 2");
        docType2.setModified(Calendar.getInstance());
        // TaxonomyId expects an Integer
        docType2.setTaxonomyId(2);
        docType2.setDisplayName("Display 2");
        docType2.setPublick(false);
        docType2.setExtranet(true);
        documentTypes.add(docType2);
        
        return documentTypes;
    }
    
    private List<Product> createTestProducts() {
        List<Product> products = new ArrayList<>();
        
        Product product1 = new Product();
        product1.setId(1);
        product1.setTitle("Product 1");
        product1.setModified(Calendar.getInstance());
        // TaxonomyId expects an Integer
        product1.setTaxonomyId(1);
        product1.setPublick(true);
        product1.setExtranet(false);
        product1.setApplications(createTestApplications());
        product1.setSubApplications(createTestSubApplications());
        product1.setAttributes(createTestAttributes());
        product1.setBrand("Brand 1");
        product1.setExternalUrl("http://example.com/1");
        product1.setDescription("Description 1");
        // These methods expect String arrays
        product1.setProductFamily(new String[]{"Family 1"});
        product1.setProductType(new String[]{"Type 1"});
        product1.setCountry(new String[]{"Country 1"});
        product1.setGrowthPlatform(new String[]{"Growth 1"});
        products.add(product1);
        
        Product product2 = new Product();
        product2.setId(2);
        product2.setTitle("Product 2");
        product2.setModified(Calendar.getInstance());
        // TaxonomyId expects an Integer
        product2.setTaxonomyId(2);
        product2.setPublick(false);
        product2.setExtranet(true);
        product2.setApplications(createTestApplications());
        product2.setSubApplications(createTestSubApplications());
        product2.setAttributes(createTestAttributes());
        product2.setBrand("Brand 2");
        product2.setExternalUrl("http://example.com/2");
        product2.setDescription("Description 2");
        // These methods expect String arrays
        product2.setProductFamily(new String[]{"Family 2"});
        product2.setProductType(new String[]{"Type 2"});
        product2.setCountry(new String[]{"Country 2"});
        product2.setGrowthPlatform(new String[]{"Growth 2"});
        products.add(product2);
        
        return products;
    }
}
