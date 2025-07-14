package com.ingredion.core.workflow;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.day.cq.dam.api.Asset;
import com.day.cq.dam.api.Rendition;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import javax.jcr.Binary;
import javax.jcr.RepositoryException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BulkAssetActivationTest {

    @Mock
    private WorkItem workItem;

    @Mock
    private WorkflowSession workflowSession;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Resource assetInventoryResource;

    @Mock
    private Asset assetInventory;

    @Mock
    private Rendition rendition;

    @Mock
    private Binary binary;

    @Mock
    private Resource assetResource;

    @Mock
    private Asset asset;

    @Mock
    private ContentDistributionService contentDistributionService;

    @InjectMocks
    private BulkAssetActivation bulkAssetActivation;

    private static final String ASSET_INVENTORY_PATH = "/content/dam/inventory.csv";
    private static final String ASSET_PATH = "/content/dam/test/asset.jpg";
    private static final String PUBLISH_AGENT = "test-publish-agent";
    private static final String CSV_CONTENT = "header1,header2,header3\nvalue1,/content/dam/test/asset1.jpg,value3\nvalue4,/content/dam/test/asset2.jpg,value6";

    @BeforeEach
    void setUp() throws RepositoryException {
        // Setup WorkItem
        lenient().when(workItem.getContentPath()).thenReturn(ASSET_INVENTORY_PATH);

        // Setup WorkflowSession
        lenient().when(workflowSession.adaptTo(ResourceResolver.class)).thenReturn(resourceResolver);

        // Setup ResourceResolver
        lenient().when(resourceResolver.getResource(eq(ASSET_INVENTORY_PATH))).thenReturn(assetInventoryResource);
        lenient().when(resourceResolver.getResource(startsWith("/content/dam/test/asset"))).thenReturn(assetResource);
        lenient().when(resourceResolver.getResource(eq("invalid-path"))).thenReturn(null);

        // Asset Inventory
        lenient().when(assetInventoryResource.adaptTo(Asset.class)).thenReturn(assetInventory);
        lenient().when(assetInventory.getRendition("original")).thenReturn(rendition);
        lenient().when(rendition.getBinary()).thenReturn(binary);

        // Asset Inventory CSV
        InputStream csvStream = new ByteArrayInputStream(CSV_CONTENT.getBytes(StandardCharsets.UTF_8));
        lenient().when(binary.getStream()).thenReturn(csvStream);

        // Asset Resource
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.getPath()).thenReturn(ASSET_PATH);
    }

    @Test
    void testExecuteWithValidCSV() throws Exception {
        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1"); // Column index for asset path in CSV

        bulkAssetActivation.execute(workItem, workflowSession, args);

        // Just assert that any vararg invocation occurs, not as String[]
        verify(contentDistributionService, atLeastOnce()).publishContent(
                eq(resourceResolver), eq(true), eq(PUBLISH_AGENT), any());
    }

    @Test
    void testExecuteWithNullAssetInventoryResource() throws Exception {
        // Asset inventory resource not found
        when(resourceResolver.getResource(ASSET_INVENTORY_PATH)).thenReturn(null);

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        bulkAssetActivation.execute(workItem, workflowSession, args);

        verify(contentDistributionService, never()).publishContent(
                any(ResourceResolver.class), anyBoolean(), anyString(), any());
    }

    @Test
    void testExecuteWithNullAssetInventory() throws Exception {
        when(assetInventoryResource.adaptTo(Asset.class)).thenReturn(null);

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        bulkAssetActivation.execute(workItem, workflowSession, args);

        verify(contentDistributionService, never()).publishContent(
                any(ResourceResolver.class), anyBoolean(), anyString(), any());
    }

    @Test
    void testExecuteWithInvalidAssetPath() throws Exception {
        // CSV will refer to "invalid-path"
        String csvWithInvalidPath = "header1,header2,header3\nvalue1,invalid-path,value3";
        InputStream csvStream = new ByteArrayInputStream(csvWithInvalidPath.getBytes(StandardCharsets.UTF_8));
        when(binary.getStream()).thenReturn(csvStream);

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        bulkAssetActivation.execute(workItem, workflowSession, args);

        verify(contentDistributionService, never()).publishContent(
                any(ResourceResolver.class), anyBoolean(), anyString(), any());
    }

    @Test
    void testExecuteWithNullAsset() throws Exception {
        when(assetResource.adaptTo(Asset.class)).thenReturn(null);

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        bulkAssetActivation.execute(workItem, workflowSession, args);

        verify(contentDistributionService, never()).publishContent(
                any(ResourceResolver.class), anyBoolean(), anyString(), any());
    }

    @Test
    void testExecuteWithRepositoryException() throws Exception {
        // Throw RepositoryException when getStream() is called
        when(binary.getStream()).thenThrow(new RepositoryException("JCR error"));

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        // Should not propagate, only log
        assertDoesNotThrow(() -> bulkAssetActivation.execute(workItem, workflowSession, args));

        verify(contentDistributionService, never()).publishContent(
                any(ResourceResolver.class), anyBoolean(), anyString(), any());
    }

    @Test
    void testExecuteWithLargeNumberOfAssets() throws Exception {
        // Generate a CSV with more than 500 assets to trigger batch publish
        StringBuilder csvBuilder = new StringBuilder("header1,header2,header3\n");
        for (int i = 0; i < 600; i++) {
            csvBuilder.append("val,").append("/content/dam/test/asset").append(i).append(".jpg,foo\n");
        }
        InputStream csvStream = new ByteArrayInputStream(csvBuilder.toString().getBytes(StandardCharsets.UTF_8));
        when(binary.getStream()).thenReturn(csvStream);

        // Make any asset path adaptable
        when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        when(asset.getPath()).thenAnswer(invocation -> {
            // Just use the string used in the resource lookup
            return invocation.getMock().toString();
        });

        Map<String, String> args = new HashMap<>();
        args.put("publishAgent", PUBLISH_AGENT);
        args.put("assetPath", "1");

        bulkAssetActivation.execute(workItem, workflowSession, args);

        // Should call publishContent more than once (600 > batch size 500)
        verify(contentDistributionService, atLeast(2)).publishContent(
                eq(resourceResolver), eq(true), eq(PUBLISH_AGENT), any());
    }
}