package com.ingredion.core.services.replication.impl;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Session;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultImporterReplicationServiceTest {

    private static final String TEST_WORKFLOW_MODEL_ID = "/var/workflow/models/test_workflow";
    private static final String TEST_PAGE_PATH = "/content/ingredion/test-page";
    private static final String SUBSERVICE_NAME = "importerReplicationService";

    @Mock
    private ResourceResolverFactory resourceResolverFactory;

    @Mock
    private Replicator replicator;

    @Mock
    private ResourceResolver resourceResolver;

    @Mock
    private Session session;

    @Mock
    private WorkflowSession workflowSession;

    @Mock
    private WorkflowModel workflowModel;

    @Mock
    private WorkflowData workflowData;

    @Mock
    private Workflow workflow;

    @InjectMocks
    private DefaultImporterReplicationService replicationService;

    private ImporterReplicationServiceConfiguration config;
    private Map<String, Object> authInfo;

    @BeforeEach
    void setUp() throws LoginException {
        // Create configuration
        config = mock(ImporterReplicationServiceConfiguration.class);
        lenient().when(config.workflow_model_id()).thenReturn(TEST_WORKFLOW_MODEL_ID);

        // Setup auth info map
        authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, SUBSERVICE_NAME);

        // Setup resource resolver with lenient mocks to avoid UnnecessaryStubbingException
        lenient().when(resourceResolverFactory.getServiceResourceResolver(authInfo)).thenReturn(resourceResolver);
        lenient().when(resourceResolver.adaptTo(Session.class)).thenReturn(session);
        lenient().when(resourceResolver.adaptTo(WorkflowSession.class)).thenReturn(workflowSession);
    }

    @Test
    void testActivate() throws Exception {
        // When
        replicationService.activate(config);

        // Then
        assertEquals(TEST_WORKFLOW_MODEL_ID, getPrivateField(replicationService, "workflowModelId"),
                "Workflow model ID should be set from configuration");
    }

    @Test
    void testDeactivate() {
        // When
        replicationService.deactivate();

        // Then - no exception should be thrown
        assertDoesNotThrow(() -> replicationService.toString());
    }

    @Test
    void testReplicate_WithCreatedStatus() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/content/path/created", "Created Item", ImportStatus.CREATED));

        when(resourceResolver.getResource("/content/path/created")).thenReturn(mock(Resource.class));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.ACTIVATE), eq("/content/path/created"));
    }

    @Test
    void testReplicate_WithUpdatedStatus() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/content/path/updated", "Updated Item", ImportStatus.UPDATED));

        when(resourceResolver.getResource("/content/path/updated")).thenReturn(mock(Resource.class));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.ACTIVATE), eq("/content/path/updated"));
    }

    @Test
    void testReplicate_WithDeletedStatus() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/content/path/deleted", "Deleted Item", ImportStatus.DELETED));

        when(resourceResolver.getResource("/content/path/deleted")).thenReturn(mock(Resource.class));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.DELETE), eq("/content/path/deleted"));
    }

    @Test
    void testReplicate_WithIgnoredStatus() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path/ignored", "Ignored Item", ImportStatus.IGNORED));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator, never()).replicate(any(Session.class), any(ReplicationActionType.class), anyString());
    }

    @Test
    void testReplicate_WithFailedStatus() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path/failed", "Failed Item", ImportStatus.FAILED));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator, never()).replicate(any(Session.class), any(ReplicationActionType.class), anyString());
    }

    @Test
    void testReplicate_WithMixedStatuses() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/content/path/created", "Created Item", ImportStatus.CREATED));
        results.add(new ImporterResult("/content/path/updated", "Updated Item", ImportStatus.UPDATED));
        results.add(new ImporterResult("/content/path/deleted", "Deleted Item", ImportStatus.DELETED));
        results.add(new ImporterResult("/path/ignored", "Ignored Item", ImportStatus.IGNORED));
        results.add(new ImporterResult("/path/failed", "Failed Item", ImportStatus.FAILED));

        when(resourceResolver.getResource("/content/path/created")).thenReturn(mock(Resource.class));
        when(resourceResolver.getResource("/content/path/updated")).thenReturn(mock(Resource.class));
        when(resourceResolver.getResource("/content/path/deleted")).thenReturn(mock(Resource.class));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.ACTIVATE), eq("/content/path/created"));
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.ACTIVATE), eq("/content/path/updated"));
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.DELETE), eq("/content/path/deleted"));
        verify(replicator, never()).replicate(eq(session), any(ReplicationActionType.class), eq("/path/ignored"));
        verify(replicator, never()).replicate(eq(session), any(ReplicationActionType.class), eq("/path/failed"));
    }

    @Test
    void testReplicate_WithReplicationException() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/content/path/created", "Created Item", ImportStatus.CREATED));

        when(resourceResolver.getResource("/content/path/created")).thenReturn(mock(Resource.class));

        doThrow(new ReplicationException("Test replication exception"))
            .when(replicator).replicate(any(Session.class), any(ReplicationActionType.class), anyString());

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator).replicate(eq(session), eq(ReplicationActionType.ACTIVATE), eq("/content/path/created"));
        // No exception should be thrown outside the method
    }

    @Test
    void testReplicate_WithLoginException() throws Exception {
        // Given
        List<ImporterResult> results = new ArrayList<>();
        results.add(new ImporterResult("/path/created", "Created Item", ImportStatus.CREATED));
        
        when(resourceResolverFactory.getServiceResourceResolver(authInfo))
            .thenThrow(new LoginException("Test login exception"));

        // When
        replicationService.replicate(results);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(replicator, never()).replicate(any(Session.class), any(ReplicationActionType.class), anyString());
        // No exception should be thrown outside the method
    }

    @Test
    void testStartRequestForActivationWorkflow() throws Exception {
        // Given
        when(workflowSession.getModel(TEST_WORKFLOW_MODEL_ID)).thenReturn(workflowModel);
        when(workflowSession.newWorkflowData("JCR_PATH", TEST_PAGE_PATH)).thenReturn(workflowData);
        when(workflowSession.startWorkflow(workflowModel, workflowData)).thenReturn(workflow);
        when(workflow.getId()).thenReturn("workflow-123");

        // Set workflow model ID
        replicationService.activate(config);

        // When
        replicationService.startRequestForActivationWorkflow(TEST_PAGE_PATH);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(workflowSession).getModel(TEST_WORKFLOW_MODEL_ID);
        verify(workflowSession).newWorkflowData("JCR_PATH", TEST_PAGE_PATH);
        verify(workflowSession).startWorkflow(workflowModel, workflowData);
    }

    @Test
    void testStartRequestForActivationWorkflow_WithLoginException() throws Exception {
        // Given
        when(resourceResolverFactory.getServiceResourceResolver(authInfo))
            .thenThrow(new LoginException("Test login exception"));

        // Set workflow model ID
        replicationService.activate(config);

        // When
        replicationService.startRequestForActivationWorkflow(TEST_PAGE_PATH);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(workflowSession, never()).getModel(anyString());
        // No exception should be thrown outside the method
    }

    @Test
    void testStartRequestForActivationWorkflow_WithWorkflowException() throws Exception {
        // Given
        when(workflowSession.getModel(TEST_WORKFLOW_MODEL_ID))
            .thenThrow(new com.adobe.granite.workflow.WorkflowException("Test workflow exception"));

        // Set workflow model ID
        replicationService.activate(config);

        // When
        replicationService.startRequestForActivationWorkflow(TEST_PAGE_PATH);

        // Then
        verify(resourceResolverFactory).getServiceResourceResolver(authInfo);
        verify(workflowSession).getModel(TEST_WORKFLOW_MODEL_ID);
        verify(workflowSession, never()).startWorkflow(any(WorkflowModel.class), any(WorkflowData.class));
        // No exception should be thrown outside the method
    }

    // Helper method to get private field value using reflection
    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
