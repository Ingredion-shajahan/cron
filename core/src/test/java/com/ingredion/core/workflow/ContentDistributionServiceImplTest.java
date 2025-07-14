package com.ingredion.core.workflow;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.distribution.DistributionRequest;
import org.apache.sling.distribution.DistributionRequestType;
import org.apache.sling.distribution.Distributor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ContentDistributionServiceImplTest {

    @Mock
    private Distributor distributor;

    @Mock
    private ResourceResolver resourceResolver;

    @InjectMocks
    private ContentDistributionServiceImpl service;

    @Captor
    private ArgumentCaptor<DistributionRequest> requestCaptor;

    @Test
    void testPublishContent_SinglePath_Deep() {
        // Setup
        String publishAgent = "myAgent";
        String path = "/content/test";
        boolean isDeep = true;

        // Execute
        service.publishContent(resourceResolver, isDeep, publishAgent, path);

        // Verify
        verify(distributor, times(1)).distribute(eq(publishAgent), eq(resourceResolver), requestCaptor.capture());
        DistributionRequest req = requestCaptor.getValue();
        assertEquals(DistributionRequestType.ADD, req.getRequestType());
        assertArrayEquals(new String[]{path}, req.getPaths());
    }

    @Test
    void testPublishContent_MultiplePaths_NotDeep() {
        // Setup
        String publishAgent = "agent1";
        String[] paths = {"/content/one", "/content/two"};
        boolean isDeep = false;

        // Execute
        service.publishContent(resourceResolver, isDeep, publishAgent, paths);

        // Verify
        // Should be called once per path
        verify(distributor, times(2)).distribute(eq(publishAgent), eq(resourceResolver), requestCaptor.capture());
        assertEquals(2, requestCaptor.getAllValues().size());
        
        for (int i = 0; i < paths.length; i++) {
            DistributionRequest req = requestCaptor.getAllValues().get(i);
            assertEquals(DistributionRequestType.ADD, req.getRequestType());
            assertArrayEquals(new String[]{paths[i]}, req.getPaths());
        }
    }

    @Test
    void testUnPublishContent() {
        // Setup
        String publishAgent = "publishAgent";
        String[] paths = {"/foo", "/bar"};

        // Execute
        service.unPublishContent(resourceResolver, publishAgent, paths);

        // Verify
        verify(distributor, times(1)).distribute(eq(publishAgent), eq(resourceResolver), requestCaptor.capture());
        DistributionRequest req = requestCaptor.getValue();
        assertEquals(DistributionRequestType.DELETE, req.getRequestType());
        assertArrayEquals(paths, req.getPaths());
    }
}
