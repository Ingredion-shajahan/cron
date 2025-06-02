package com.ingredion.core.services.replication.impl;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.Replicator;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.replication.ImporterReplicationService;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component(
        service = ImporterReplicationService.class,
        configurationPolicy = ConfigurationPolicy.REQUIRE,
        immediate = true
)
@Designate(ocd = ImporterReplicationServiceConfiguration.class)
public class DefaultImporterReplicationService implements ImporterReplicationService {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultImporterReplicationService.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Reference
    private Replicator replicator;

    private String workflowModelId;

    private volatile ResourceResolver resourceResolver;

    @Activate
    @Modified
    protected void activate(ImporterReplicationServiceConfiguration config) throws LoginException {
        this.workflowModelId = config.workflow_model_id();

        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "importerReplicationService");
        this.resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);

        LOG.info("DefaultImporterReplicationService activated with workflow model id: {}", workflowModelId);
    }

    @Deactivate
    protected void deactivate() {
        if (resourceResolver != null && resourceResolver.isLive()) {
            resourceResolver.close();
            LOG.info("ResourceResolver closed on deactivate");
        }
    }

    @Override
    public void replicate(List<ImporterResult> results) {
        if (resourceResolver == null || !resourceResolver.isLive()) {
            LOG.info("ResourceResolver is not available.");
            return;
        }

        LOG.info("Replicating {} importer results", results.size());
        Session session = resourceResolver.adaptTo(Session.class);

        for (ImporterResult result : results) {
            ImportStatus status = result.getStatus();
            String path = result.getPath();

            try {
                if (status == ImportStatus.CREATED || status == ImportStatus.UPDATED) {
                    LOG.info("Sending activate request for path = {}", path);
                    replicator.replicate(session, ReplicationActionType.ACTIVATE, path);
                } else if (status == ImportStatus.DELETED) {
                    LOG.info("Sending delete request for path = {}", path);
                    replicator.replicate(session, ReplicationActionType.DELETE, path);
                } else {
                    LOG.info("Status is ignored, no replication action taken for path = {}", path);
                }
            } catch (Exception e) {
                LOG.error("Replication error for path = {}", path, e);
            }
        }
    }

    @Override
    public void startRequestForActivationWorkflow(String pagePath) {
        if (resourceResolver == null || !resourceResolver.isLive()) {
            LOG.info("ResourceResolver is not available.");
            return;
        }

        WorkflowSession workflowSession = resourceResolver.adaptTo(WorkflowSession.class);

        try {
            WorkflowModel workflowModel = workflowSession.getModel(workflowModelId);
            WorkflowData workflowData = workflowSession.newWorkflowData("JCR_PATH", pagePath);

            Workflow workflow = workflowSession.startWorkflow(workflowModel, workflowData);

            LOG.info("Started workflow ID = {} for page = {}", workflow.getId(), pagePath);
        } catch (Exception e) {
            LOG.error("Error starting workflow for page = {}", pagePath, e);
        }
    }
}
