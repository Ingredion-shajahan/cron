package com.ingredion.core.services.asset.impl;

import com.day.cq.dam.api.Asset;
import com.day.cq.dam.commons.util.DamUtil;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.taxonomy.models.*;
import org.apache.sling.api.resource.*;
import org.apache.sling.event.jobs.JobManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.Replicator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.*;

import static com.ingredion.core.services.constants.IngredionImporterConstants.PATH_SDS;
import static com.ingredion.core.services.constants.IngredionImporterConstants.PATH_TECHNICAL_DOCUMENTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Spliterators;
import java.util.stream.StreamSupport;

@ExtendWith(MockitoExtension.class)
class DefaultIngredionAssetManagerTest {
    
    /**
     * Helper method to convert an Iterator to an Iterable
     */
    private <T> Iterable<T> iteratorToIterable(Iterator<T> iterator) {
        return () -> iterator;
    }

    @InjectMocks
    private DefaultIngredionAssetManager assetManager;

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private QueryBuilder queryBuilder;

    @Mock
    private JobManager jobManager;
    @Mock
    private Resource resource;

    @Mock
    private ProductManager productManager;

    @Mock
    private Session session;

    @Mock
    private Query query;

    @Mock
    private SearchResult searchResult;

    @BeforeEach
    void setUp() throws LoginException {
        // Setup ResourceResolverFactory to return our mocked ResourceResolver
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "ingredionAssetManager");
        // Use lenient() to avoid "unnecessary stubbing" errors
        lenient().when(resourceResolverFactory.getServiceResourceResolver(param)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        
        // Manually call activate since @InjectMocks doesn't trigger lifecycle methods
        assetManager.activate();
    }

    @Test
    void testGetAssetFolder_CreatesNewFolder() throws PersistenceException {
        // Setup
        String parentPath = "/content/dam/test";
        String folderName = "testFolder";
        Resource parentResource = mock(Resource.class);
        Resource newFolder = mock(Resource.class);
        
        when(resourceResolver.getResource(parentPath)).thenReturn(parentResource);
        when(parentResource.getChild(folderName)).thenReturn(null); // Folder doesn't exist yet
        when(resourceResolver.create(eq(parentResource), eq(folderName), any(Map.class))).thenReturn(newFolder);
        
        // Execute
        Resource result = assetManager.getAssetFolder(parentPath, folderName);
        
        // Verify
        assertEquals(newFolder, result);
        verify(resourceResolver).create(eq(parentResource), eq(folderName), any(Map.class));
        verify(resourceResolver).commit();
    }

    @Test
    void testGetAssetFolder_ReturnsExistingFolder() throws PersistenceException {
        // Setup
        String parentPath = "/content/dam/test";
        String folderName = "testFolder";
        Resource parentResource = mock(Resource.class);
        Resource existingFolder = mock(Resource.class);
        
        when(resourceResolver.getResource(parentPath)).thenReturn(parentResource);
        when(parentResource.getChild(folderName)).thenReturn(existingFolder); // Folder already exists
        
        // Execute
        Resource result = assetManager.getAssetFolder(parentPath, folderName);
        
        // Verify
        assertEquals(existingFolder, result);
        verify(resourceResolver, never()).create(any(Resource.class), anyString(), any(Map.class));
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testGetAssetFolder_WithRegion_CreatesNewFolder() throws PersistenceException {
        // Setup
        String parentPath = "/content/dam/test";
        Region region = new Region("/content/regions/na", "na", "North America");
        Resource parentResource = mock(Resource.class);
        Resource newFolder = mock(Resource.class);
        
        when(resourceResolver.getResource(parentPath)).thenReturn(parentResource);
        when(parentResource.getChild(region.getName())).thenReturn(null); // Folder doesn't exist yet
        when(resourceResolver.create(eq(parentResource), eq(region.getName()), any(Map.class))).thenReturn(newFolder);
        
        // Execute
        Resource result = assetManager.getAssetFolder(parentPath, region);
        
        // Verify
        assertEquals(newFolder, result);
        
        // Capture and verify the properties map
        ArgumentCaptor<Map<String, Object>> propsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(resourceResolver).create(eq(parentResource), eq(region.getName()), propsCaptor.capture());
        Map<String, Object> props = propsCaptor.getValue();
        assertEquals(region.getTitle(), props.get("jcr:title"));
        
        verify(resourceResolver).commit();
    }

    @Test
    void testGetAssetFolder_WithRegion_ReturnsExistingFolder() throws PersistenceException {
        // Setup
        String parentPath = "/content/dam/test";
        Region region = new Region("/content/regions/na", "na", "North America");
        Resource parentResource = mock(Resource.class);
        Resource existingFolder = mock(Resource.class);
        
        when(resourceResolver.getResource(parentPath)).thenReturn(parentResource);
        when(parentResource.getChild(region.getName())).thenReturn(existingFolder); // Folder already exists
        
        // Execute
        Resource result = assetManager.getAssetFolder(parentPath, region);
        
        // Verify
        assertEquals(existingFolder, result);
        verify(resourceResolver, never()).create(any(Resource.class), anyString(), any(Map.class));
        verify(resourceResolver, never()).commit();
    }


    void testGetAssetFolder_WithRegion_ParentFolderNotFound() throws PersistenceException {
        // Setup
        String parentPath = "/content/dam/test";
        Region region = new Region("/content/regions/na", "na", "North America");
        
        when(resourceResolver.getResource(parentPath)).thenReturn(null); // Parent folder doesn't exist
        // Execute
        Resource result = assetManager.getAssetFolder(parentPath, region);
        
        // Verify
        assertNull(result);
        verify(resourceResolver, never()).create(any(Resource.class), anyString(), any(Map.class));
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testFindAllAssetFolders() {
        // Setup
        String parentPath = "/content/dam/test";
        Resource rootFolder = mock(Resource.class);
        Resource folder1 = mock(Resource.class);
        Resource folder2 = mock(Resource.class);
        Resource folder3 = mock(Resource.class);
        
        when(resourceResolver.getResource(parentPath)).thenReturn(rootFolder);
        
        // Mock the folder structure
        Iterator<Resource> folder1Iterator = Collections.singletonList(folder1).iterator();
        Iterator<Resource> folder2And3Iterator = Arrays.asList(folder2, folder3).iterator();
        Iterator<Resource> emptyIterator = Collections.emptyIterator();
        
        when(rootFolder.getChildren()).thenReturn(iteratorToIterable(folder1Iterator));
        when(folder1.getResourceType()).thenReturn("sling:OrderedFolder");
        when(folder1.getChildren()).thenReturn(iteratorToIterable(folder2And3Iterator));
        when(folder2.getResourceType()).thenReturn("sling:OrderedFolder");
        when(folder2.getChildren()).thenReturn(iteratorToIterable(emptyIterator));
        when(folder3.getResourceType()).thenReturn("sling:OrderedFolder");
        when(folder3.getChildren()).thenReturn(iteratorToIterable(emptyIterator));
        
        // Execute
        List<Resource> result = assetManager.findAllAssetFolders(parentPath);
        
        // Verify
        assertEquals(3, result.size());
        assertTrue(result.contains(folder1));
        assertTrue(result.contains(folder2));
        assertTrue(result.contains(folder3));
    }

    @Test
    void testFindAllAssetFolders_RootNotFound() {
        // Setup
        String parentPath = "/content/dam/test";
        when(resourceResolver.getResource(parentPath)).thenReturn(null);
        
        // Execute
        List<Resource> result = assetManager.findAllAssetFolders(parentPath);
        
        // Verify
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreateOrUpdateAsset() {
        // Setup
        Resource assetFolder = mock(Resource.class);
        String fileName = "test.pdf";
        String url = "https://example.com/test.pdf";
        Integer sdsId = 12345;
        String importOption = "technicalDocuments";
        Map<String, Object> properties = new HashMap<>();
        properties.put("dc:title", "Test Document");
        
        when(assetFolder.getPath()).thenReturn("/content/dam/test/folder");
        
        // Execute
        Asset result = assetManager.createOrUpdateAsset(assetFolder, fileName, url, properties, sdsId, importOption);
        
        // Verify
        assertNull(result); // The method returns null as it schedules a job
        
        // Verify job was created with correct properties
        ArgumentCaptor<Map<String, Object>> jobPropsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(jobManager).addJob(eq(DefaultIngredionAssetManager.JOB_TOPIC), jobPropsCaptor.capture());
        
        Map<String, Object> jobProps = jobPropsCaptor.getValue();
        assertEquals("/content/dam/test/folder/test.pdf", jobProps.get("assetPath"));
        assertEquals(fileName, jobProps.get("fileName"));
        assertEquals(url, jobProps.get("url"));
        assertEquals(sdsId, jobProps.get("id"));
        assertEquals(properties, jobProps.get("properties"));
        assertEquals(importOption, jobProps.get("importOption"));
    }

    @Test
    void testDeleteAsset() throws PersistenceException {
        // Setup
        Resource assetResource = mock(Resource.class);
        lenient().when(assetResource.getPath()).thenReturn("/content/dam/test/asset.pdf");
        
        // Execute
        assetManager.deleteAsset(assetResource);
        
        // Verify
        verify(resourceResolver).delete(assetResource);
        verify(resourceResolver).commit();
    }

    @Test
    void testDeleteAsset_HandlesException() throws PersistenceException {
        // Setup
        Resource assetResource = mock(Resource.class);
        lenient().when(assetResource.getPath()).thenReturn("/content/dam/test/asset.pdf");
        doThrow(new PersistenceException("Test exception")).when(resourceResolver).delete(assetResource);
        
        // Execute - should not throw exception
        assetManager.deleteAsset(assetResource);
        
        // Verify
        verify(resourceResolver).delete(assetResource);
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testCommit() throws PersistenceException {
        // Execute
        assetManager.commit();
        
        // Verify
        verify(resourceResolver).commit();
    }

    @Test
    void testRevert() {
        // Execute
        assetManager.revert();
        
        // Verify
        verify(resourceResolver).revert();
    }

    void testGetTechnicalDocumentAssets() {
        // Setup
        Region region = new Region("/content/regions/na", "na", "North America");
        Resource regionFolder = mock(Resource.class);
        Asset asset1 = mock(Asset.class);
        Asset asset2 = mock(Asset.class);
        
        when(resourceResolver.getResource(PATH_TECHNICAL_DOCUMENTS + "/" + region.getName())).thenReturn(regionFolder);
        
        // Mock DamUtil.getAssets static method using try-with-resources with MockedStatic
        try (MockedStatic<DamUtil> damUtilMock = mockStatic(DamUtil.class)) {
            Iterator<Asset> assetsIterator = Arrays.asList(asset1, asset2).iterator();
            damUtilMock.when(() -> DamUtil.getAssets(regionFolder))
                    .thenReturn(iteratorToIterable(assetsIterator));
            
            // Setup asset metadata
            Resource asset1Resource = mock(Resource.class);
            Resource asset2Resource = mock(Resource.class);
            Resource jcrContent1 = mock(Resource.class);
            Resource jcrContent2 = mock(Resource.class);
            Resource metadata1 = mock(Resource.class);
            Resource metadata2 = mock(Resource.class);
            ValueMap valueMap1 = mock(ValueMap.class);
            ValueMap valueMap2 = mock(ValueMap.class);
            
            when(asset1.adaptTo(Resource.class)).thenReturn(asset1Resource);
            when(asset2.adaptTo(Resource.class)).thenReturn(asset2Resource);
            when(asset1Resource.getChild("jcr:content/metadata")).thenReturn(metadata1);
            when(asset2Resource.getChild("jcr:content/metadata")).thenReturn(metadata2);
            
            // Mock ResourceUtil.getValueMap
            try (MockedStatic<ResourceUtil> resourceUtilMock = mockStatic(ResourceUtil.class)) {
                resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata1)).thenReturn(valueMap1);
                resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata2)).thenReturn(valueMap2);
                
                // Execute
                List<TechnicalDocumentAsset> result = assetManager.getTechnicalDocumentAssets(region);
                
                // Verify
                assertEquals(2, result.size());
                assertEquals(asset1, result.get(0).getAsset());
                assertEquals(asset2, result.get(1).getAsset());
            }
        }
    }

    @Test
    void testGetTechnicalDocumentAssets_RegionFolderNotFound() {
        // Setup
        Region region = new Region("/content/regions/na", "na", "North America");
        when(resourceResolver.getResource(PATH_TECHNICAL_DOCUMENTS + "/" + region.getName())).thenReturn(null);
        when(productManager.getProducts(region)).thenReturn(new ArrayList<>());
        when(productManager.getDocumentTypes(region)).thenReturn(new ArrayList<>());
        
        // Execute
        List<TechnicalDocumentAsset> result = assetManager.getTechnicalDocumentAssets(region);
        
        // Verify
        assertTrue(result.isEmpty());
    }

    void testGetTechnicalDocumentAssets_WithProduct() throws RepositoryException {
        // Setup
        Region region = new Region("/content/regions/na", "na", "North America");
        ProductSummary product = new ProductSummary();
        product.setId(123);
        
        Resource regionFolder = mock(Resource.class);
        when(resourceResolver.getResource(PATH_TECHNICAL_DOCUMENTS + "/" + region.getName())).thenReturn(regionFolder);
        when(regionFolder.getPath()).thenReturn(PATH_TECHNICAL_DOCUMENTS + "/" + region.getName());
        
        // Mock query setup
        when(queryBuilder.createQuery(any(PredicateGroup.class), eq(session))).thenReturn(query);
        when(query.getResult()).thenReturn(searchResult);
        
        // Mock search results
        Hit hit1 = mock(Hit.class);
        Hit hit2 = mock(Hit.class);
        when(searchResult.getHits()).thenReturn(Arrays.asList(hit1, hit2));
        when(hit1.getPath()).thenReturn("/content/dam/test/doc1.pdf");
        when(hit2.getPath()).thenReturn("/content/dam/test/doc2.pdf");
        
        // Mock resources and assets
        Resource resource1 = mock(Resource.class);
        Resource resource2 = mock(Resource.class);
        Asset asset1 = mock(Asset.class);
        Asset asset2 = mock(Asset.class);
        
        when(resourceResolver.getResource("/content/dam/test/doc1.pdf")).thenReturn(resource1);
        when(resourceResolver.getResource("/content/dam/test/doc2.pdf")).thenReturn(resource2);
        when(resource1.adaptTo(Asset.class)).thenReturn(asset1);
        when(resource2.adaptTo(Asset.class)).thenReturn(asset2);
        
        // Mock metadata
        Resource asset1Resource = mock(Resource.class);
        Resource asset2Resource = mock(Resource.class);
        Resource metadata1 = mock(Resource.class);
        Resource metadata2 = mock(Resource.class);
        ValueMap valueMap1 = mock(ValueMap.class);
        ValueMap valueMap2 = mock(ValueMap.class);
        
        when(asset1.adaptTo(Resource.class)).thenReturn(asset1Resource);
        when(asset2.adaptTo(Resource.class)).thenReturn(asset2Resource);
        when(asset1Resource.getChild("jcr:content/metadata")).thenReturn(metadata1);
        when(asset2Resource.getChild("jcr:content/metadata")).thenReturn(metadata2);
        
        // Mock ResourceUtil.getValueMap
        try (MockedStatic<ResourceUtil> resourceUtilMock = mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata1)).thenReturn(valueMap1);
            resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata2)).thenReturn(valueMap2);
            
            // Execute
            List<TechnicalDocumentAsset> result = assetManager.getTechnicalDocumentAssets(region, 2883);
            
            // Verify
            assertEquals(2, result.size());
            assertEquals(asset1, result.get(0).getAsset());
            assertEquals(asset2, result.get(1).getAsset());
        }
    }


    void testGetSdsAssets() {
        // Setup
        Resource sdsRoot = mock(Resource.class);
        Resource localeFolder1 = mock(Resource.class);
        Resource localeFolder2 = mock(Resource.class);
        Asset asset1 = mock(Asset.class);
        Asset asset2 = mock(Asset.class);
        
        when(resourceResolver.getResource(PATH_SDS)).thenReturn(sdsRoot);
        Iterator<Resource> localeFoldersIterator = Arrays.asList(localeFolder1, localeFolder2).iterator();
        when(sdsRoot.getChildren()).thenReturn(iteratorToIterable(localeFoldersIterator));
        
        // Mock DamUtil.getAssets static method
        try (MockedStatic<DamUtil> damUtilMock = mockStatic(DamUtil.class)) {
            Iterator<Asset> asset1Iterator = Collections.singletonList(asset1).iterator();
            Iterator<Asset> asset2Iterator = Collections.singletonList(asset2).iterator();
            
            damUtilMock.when(() -> DamUtil.getAssets(localeFolder1))
                    .thenReturn(iteratorToIterable(asset1Iterator));
            damUtilMock.when(() -> DamUtil.getAssets(localeFolder2))
                    .thenReturn(iteratorToIterable(asset2Iterator));
            
            // Setup asset metadata
            Resource asset1Resource = mock(Resource.class);
            Resource asset2Resource = mock(Resource.class);
            Resource metadata1 = mock(Resource.class);
            Resource metadata2 = mock(Resource.class);
        ValueMap valueMap1 = mock(ValueMap.class);
            ValueMap valueMap2 = mock(ValueMap.class);
            
            when(asset1.adaptTo(Resource.class)).thenReturn(asset1Resource);
            when(asset2.adaptTo(Resource.class)).thenReturn(asset2Resource);
            when(asset1Resource.getChild("jcr:content/metadata")).thenReturn(metadata1);
            when(asset2Resource.getChild("jcr:content/metadata")).thenReturn(metadata2);
            
            // Mock ResourceUtil.getValueMap
            try (MockedStatic<ResourceUtil> resourceUtilMock = mockStatic(ResourceUtil.class)) {
                resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata1)).thenReturn(valueMap1);
                resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata2)).thenReturn(valueMap2);
                
                // Execute
                List<SdsAsset> result = assetManager.getSdsAssets();
                
                // Verify
                assertEquals(2, result.size());
                assertEquals(asset1, result.get(0).getAsset());
                assertEquals(asset2, result.get(1).getAsset());
            }
        }
    }

    @Test
    void testGetSdsAssets_RootNotFound() {
        // Setup
        when(resourceResolver.getResource(PATH_SDS)).thenReturn(null);
        
        // Execute
        List<SdsAsset> result = assetManager.getSdsAssets();
        
        // Verify
        assertTrue(result.isEmpty());
    }

    void testGetSdsAssets_WithProduct() throws RepositoryException {
        // Setup
        ProductSummary product = new ProductSummary();
        product.setId(123);
        product.setName("Test Product - 12345");
        
        // Mock query setup
        when(queryBuilder.createQuery(any(PredicateGroup.class), eq(session))).thenReturn(query);
        when(query.getResult()).thenReturn(searchResult);
        
        // Mock search results
        Hit hit1 = mock(Hit.class);
        when(searchResult.getHits()).thenReturn(Collections.singletonList(hit1));
        when(hit1.getPath()).thenReturn("/content/dam/test/sds/en/doc1.pdf/jcr:content/metadata");
        
        // Mock resources and assets
        Resource resource1 = mock(Resource.class);
        Asset asset1 = mock(Asset.class);
        
        when(resourceResolver.getResource("/content/dam/test/sds/en/doc1.pdf")).thenReturn(resource1);
        when(resource1.adaptTo(Asset.class)).thenReturn(asset1);
        
        // Mock metadata
        Resource asset1Resource = mock(Resource.class);
        Resource metadata1 = mock(Resource.class);
        ValueMap valueMap1 = mock(ValueMap.class);
        
        when(asset1.adaptTo(Resource.class)).thenReturn(asset1Resource);
        when(asset1Resource.getChild("jcr:content/metadata")).thenReturn(metadata1);
        
        // Mock ResourceUtil.getValueMap
        try (MockedStatic<ResourceUtil> resourceUtilMock = mockStatic(ResourceUtil.class)) {
            resourceUtilMock.when(() -> ResourceUtil.getValueMap(metadata1)).thenReturn(valueMap1);
            
            // Execute
            List<SdsAsset> result = assetManager.getSdsAssets("140");
            
            // Verify
            assertEquals(1, result.size());
            assertEquals(asset1, result.get(0).getAsset());
        }
    }


    void testGetSdsAssets_WithProduct_NoProductNumber() {
        // Setup
        ProductSummary product = new ProductSummary();
        product.setId(123);
        // No product number set
        
        // Execute
        List<SdsAsset> result = assetManager.getSdsAssets("2137705");
        
        // Verify
        assertTrue(result.isEmpty());
        verify(queryBuilder, never()).createQuery(any(), any());
    }

    @Test
    void testDeactivate() {
        // Execute
        assetManager.deactivate();
        
        // Verify
        verify(resourceResolver).close();
    }

    @Test
	void testFindAllAssets() {

		// mock folder
		Resource folder = Mockito.mock(Resource.class);

		Resource asset1 = Mockito.mock(Resource.class);
		Mockito.when(asset1.getResourceType()).thenReturn("dam:Asset");

		Resource asset2 = Mockito.mock(Resource.class);
		Mockito.when(asset2.getResourceType()).thenReturn("cq:Page");

		Resource asset3 = Mockito.mock(Resource.class);
		Mockito.when(asset3.getResourceType()).thenReturn("dam:Asset");

		Mockito.when(folder.getChildren()).thenReturn(Arrays.asList(asset1, asset2, asset3));

		DefaultIngredionAssetManager assetManager = new DefaultIngredionAssetManager() {
			@Override
			public List findAllAssetFolders(String parentPath) {
				return Collections.singletonList(folder);
			}
		};

		// execute
		List result = assetManager.findAllAssets("/content/dam/test");

		// verify
		assertEquals(2, result.size());
	}

	private ValueMap invokeGetMetadataProperties(DefaultIngredionAssetManager sut, Asset asset) throws Exception {
		Method m = sut.getClass().getDeclaredMethod("getMetadataProperties", Asset.class);
		m.setAccessible(true);
		return (ValueMap) m.invoke(sut, asset);
	}

	@Test
	void testNullAssetReturnsEmpty() throws Exception {
		DefaultIngredionAssetManager sut = new DefaultIngredionAssetManager();
		ValueMap result = invokeGetMetadataProperties(sut, null);
		assertSame(ValueMap.EMPTY, result);
	}

	@Test
	void testPathhReturnsValueMap() throws Exception {
		DefaultIngredionAssetManager sut = new DefaultIngredionAssetManager();

		Asset asset = mock(Asset.class);
		Resource assetResource = mock(Resource.class);
		Resource metadataResource = mock(Resource.class);
		ValueMap vm = mock(ValueMap.class);

		when(asset.adaptTo(Resource.class)).thenReturn(assetResource);
		when(assetResource.getChild("jcr:content/metadata")).thenReturn(metadataResource);

		try (var mockedStatic = mockStatic(ResourceUtil.class)) {
			mockedStatic.when(() -> ResourceUtil.getValueMap(metadataResource)).thenReturn(vm);
			ValueMap result = invokeGetMetadataProperties(sut, asset);
			assertSame(vm, result);
		}
	}

	@Test
	void testResourceResolver() {
		assetManager.getResourceResolver();
		assertEquals(resourceResolver, assetManager.getResourceResolver());
	}

	@Test
	void testQueryBuilder() {
		assetManager.getQueryBuilder();
		assertEquals(queryBuilder, assetManager.getQueryBuilder());
	}

	@Test
	void testResource() {
		assetManager.getResource();
		assertEquals(resource, assetManager.getResource());
	}

	@Test
	void testSearchResults() {
		assetManager.getSearchResult();
	}

	@Test
	void testResourceResolverFactory() {
		assetManager.getResourceResolverFactory();
		assertEquals(resourceResolverFactory, assetManager.getResourceResolverFactory());
	}
}
}
