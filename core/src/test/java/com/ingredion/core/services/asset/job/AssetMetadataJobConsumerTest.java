package com.ingredion.core.services.asset.job;

import com.day.cq.dam.api.Asset;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer.JobResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AssetMetadataJobConsumerTest {

    @InjectMocks
    private AssetMetadataJobConsumer assetMetadataJobConsumer;

    @Mock
    private ResourceResolverFactory resolverFactory;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Resource assetResource;

    @Mock
    private Asset asset;

    @Mock
    private Node assetNode;

    @Mock
    private Node metadataNode;

    @Mock
    private Job job;

    private String assetPath;
    private Map<String, Object> metadata;

    @BeforeEach
    void setUp() throws Exception {
        // Setup common test data
        assetPath = "/content/dam/test/asset.pdf";
        
        metadata = new HashMap<>();
        metadata.put("dc:title", "Test Title");
        metadata.put("dc:description", "Test Description");
        metadata.put("multiString", new String[]{"value1", "value2"});
        metadata.put("booleanValue", Boolean.TRUE);
        
        Calendar calendar = Calendar.getInstance();
        metadata.put("calendarValue", calendar);
        
        // Setup common mocks
        when(job.getProperty("assetPath")).thenReturn(assetPath);
        when(job.getProperty("metadata")).thenReturn(metadata);
        
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "assetManager");
        when(resolverFactory.getServiceResourceResolver(authInfo)).thenReturn(resourceResolver);
        
        lenient().when(resourceResolver.getResource(assetPath)).thenReturn(assetResource);
        lenient().when(assetResource.adaptTo(Asset.class)).thenReturn(asset);
        lenient().when(asset.adaptTo(Node.class)).thenReturn(assetNode);
        lenient().when(assetNode.hasNode("jcr:content/metadata")).thenReturn(true);
        lenient().when(assetNode.getNode("jcr:content/metadata")).thenReturn(metadataNode);
    }

    @Test
    void testProcess_Success() throws Exception {
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.OK, result);
        
        // Verify metadata properties were set
        verify(metadataNode).setProperty("dc:title", "Test Title");
        verify(metadataNode).setProperty("dc:description", "Test Description");
        verify(metadataNode).setProperty(eq("multiString"), any(String[].class));
        verify(metadataNode).setProperty("booleanValue", Boolean.TRUE);
        verify(metadataNode).setProperty(eq("calendarValue"), any(Calendar.class));
        
        // Verify changes were committed
        verify(resourceResolver).commit();
    }

    @Test
    void testProcess_MissingAssetPath() throws PersistenceException {
        // Setup
        when(job.getProperty("assetPath")).thenReturn(null);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).getResource(anyString());
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_MissingMetadata() throws PersistenceException {
        // Setup
        when(job.getProperty("metadata")).thenReturn(null);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).getResource(anyString());
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_AssetResourceNotFound() throws PersistenceException {
        // Setup
        when(resourceResolver.getResource(assetPath)).thenReturn(null);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_AssetAdaptToNull() throws PersistenceException {
        // Setup
        when(assetResource.adaptTo(Asset.class)).thenReturn(null);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_MetadataNodeNotFound() throws Exception {
        // Setup
        when(assetNode.hasNode("jcr:content/metadata")).thenReturn(false);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_RepositoryException() throws Exception {
        // Setup
        doThrow(new RepositoryException("Test exception")).when(metadataNode).setProperty(eq("dc:title"), anyString());
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(resourceResolver, never()).commit();
    }

    @Test
    void testProcess_NullPropertyValue() throws Exception {
        // Setup
        metadata.put("nullValue", null);
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.OK, result);
        verify(metadataNode, never()).setProperty(eq("nullValue"), anyString());
        verify(resourceResolver).commit();
    }

    @Test
    void testProcess_ResourceResolverException() throws Exception {
        // Setup
        when(resolverFactory.getServiceResourceResolver(any())).thenThrow(new RuntimeException("Test exception"));
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
    }

    @Test
    void testProcess_CommitException() throws Exception {
        // Setup
        doThrow(new RuntimeException("Test exception")).when(resourceResolver).commit();
        
        // Execute
        JobResult result = assetMetadataJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
    }
}
