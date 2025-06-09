package com.ingredion.core.services.asset.job;

import com.ingredion.core.services.asset.AssetUploadException;
import com.ingredion.core.services.asset.AssetUploadService;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.consumer.JobConsumer.JobResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AssetUploadJobConsumerTest {

    @InjectMocks
    private AssetUploadJobConsumer assetUploadJobConsumer;

    @Mock
    private AssetUploadService assetUploadService;

    @Mock
    private JobManager jobManager;

    @Mock
    private Job job;

    @Captor
    private ArgumentCaptor<Map<String, Object>> jobPropsCaptor;

    private String assetPath;
    private String fileName;
    private String importOption;
    private Integer sdsId;
    private String url;
    private Map<String, Object> properties;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        
        // Setup common test data
        assetPath = "/content/dam/test/asset.pdf";
        fileName = "asset.pdf";
        importOption = "technicalDocuments";
        sdsId = 12345;
        url = "https://example.com/asset.pdf";
        
        properties = new HashMap<>();
        properties.put("dc:title", "Test Title");
        properties.put("dc:description", "Test Description");
        
        // Setup common mocks
        when(job.getProperty("assetPath", String.class)).thenReturn(assetPath);
        when(job.getProperty("fileName", String.class)).thenReturn(fileName);
        when(job.getProperty("importOption", String.class)).thenReturn(importOption);
        when(job.getProperty("id", Integer.class)).thenReturn(sdsId);
        when(job.getProperty("url", String.class)).thenReturn(url);
        when(job.getProperty("properties", Map.class)).thenReturn(properties);
    }

    @Test
    void testProcess_Success() throws Exception {
        // Setup
        when(assetUploadService.uploadAssetToCloud(
                eq(assetPath),
                eq(fileName),
                eq(url),
                eq(sdsId),
                eq(importOption),
                eq(properties)
        )).thenReturn(200);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.OK, result);
        verify(assetUploadService).uploadAssetToCloud(
                eq(assetPath),
                eq(fileName),
                eq(url),
                eq(sdsId),
                eq(importOption),
                eq(properties)
        );
        
        // Verify metadata job was added
        verify(jobManager).addJob(eq(AssetUploadJobConsumer.TOPIC), jobPropsCaptor.capture());
        Map<String, Object> capturedProps = jobPropsCaptor.getValue();
        assertEquals(assetPath, capturedProps.get("assetPath"));
        assertEquals(properties, capturedProps.get("metadata"));
    }

    @Test
    void testProcess_UploadFailure() throws Exception {
        // Setup
        when(assetUploadService.uploadAssetToCloud(
                anyString(),
                anyString(),
                anyString(),
                anyInt(),
                anyString(),
                anyMap()
        )).thenReturn(500);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(jobManager, never()).addJob(anyString(), anyMap());
    }

    @Test
    void testProcess_MissingAssetPath() throws AssetUploadException {
        // Setup
        when(job.getProperty("assetPath", String.class)).thenReturn(null);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(assetUploadService, never()).uploadAssetToCloud(
                anyString(),
                anyString(),
                anyString(),
                anyInt(),
                anyString(),
                anyMap()
        );
    }

    @Test
    void testProcess_MissingFileName() throws AssetUploadException {
        // Setup
        when(job.getProperty("fileName", String.class)).thenReturn(null);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(assetUploadService, never()).uploadAssetToCloud(
                anyString(),
                anyString(),
                anyString(),
                anyInt(),
                anyString(),
                anyMap()
        );
    }

    @Test
    void testProcess_MissingUrl() throws AssetUploadException {
        // Setup
        when(job.getProperty("url", String.class)).thenReturn(null);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(assetUploadService, never()).uploadAssetToCloud(
                anyString(),
                anyString(),
                anyString(),
                anyInt(),
                anyString(),
                anyMap()
        );
    }

    @Test
    void testProcess_ExceptionDuringUpload() throws Exception {
        // Setup
        when(assetUploadService.uploadAssetToCloud(
                anyString(),
                anyString(),
                anyString(),
                anyInt(),
                anyString(),
                anyMap()
        )).thenThrow(new AssetUploadException("Test exception"));
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.FAILED, result);
        verify(jobManager, never()).addJob(anyString(), anyMap());
    }

    @Test
    void testProcess_OptionalParametersNull() throws Exception {
        // Setup
        when(job.getProperty("importOption", String.class)).thenReturn(null);
        when(job.getProperty("id", Integer.class)).thenReturn(null);
        when(job.getProperty("properties", Map.class)).thenReturn(null);
        
        when(assetUploadService.uploadAssetToCloud(
                eq(assetPath),
                eq(fileName),
                eq(url),
                eq(null),
                eq(null),
                eq(null)
        )).thenReturn(200);
        
        // Execute
        JobResult result = assetUploadJobConsumer.process(job);
        
        // Verify
        assertEquals(JobResult.OK, result);
        verify(assetUploadService).uploadAssetToCloud(
                eq(assetPath),
                eq(fileName),
                eq(url),
                eq(null),
                eq(null),
                eq(null)
        );
        
        // Verify metadata job was added with null metadata
        verify(jobManager).addJob(eq(AssetUploadJobConsumer.TOPIC), jobPropsCaptor.capture());
        Map<String, Object> capturedProps = jobPropsCaptor.getValue();
        assertEquals(assetPath, capturedProps.get("assetPath"));
        assertEquals(null, capturedProps.get("metadata"));
    }
}
