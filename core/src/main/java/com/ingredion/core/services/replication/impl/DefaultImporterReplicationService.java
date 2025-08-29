package com.ingredion.core.services.replication.impl;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.Workflow;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import com.ingredion.core.services.asset.IngredionAssetManager;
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
import java.util.Objects;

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

    @Reference
    private IngredionAssetManager assetManager;

    private ResourceResolver resourceResolver;

    private String workflowModelId;


    @Activate
    @Modified
    protected void activate(ImporterReplicationServiceConfiguration config) throws LoginException {
        this.workflowModelId = config.workflow_model_id();
        LOG.info("DefaultImporterReplicationService activated with workflow model id: {}", workflowModelId);

        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "ingredionAssetManager");
        try {
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
        } catch (LoginException e) {
            LOG.error("Failed to obtain a service resource resolver for ingredionAssetManager", e);
        }
    }

    @Deactivate
    protected void deactivate() {
        LOG.info("ResourceResolver closed on deactivate");
    }

    @Override
    public void replicate(List<ImporterResult> results) {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "importerReplicationService");
        try(ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(param)){
            LOG.info("Replicating {} importer results", results.size());
            Session session = resourceResolver.adaptTo(Session.class);

            for (ImporterResult result : results) {
                ImportStatus status = result.getStatus();
                String path = result.getPath();
                if (status == ImportStatus.CREATED || status == ImportStatus.UPDATED) {
                    LOG.info("Sending activate request for path = {}", path);
                    replicator.replicate(session, ReplicationActionType.ACTIVATE, path);
                } else if (status == ImportStatus.DELETED) {
                    LOG.info("Sending delete request for path = {}", path);
                    replicator.replicate(session, ReplicationActionType.DELETE, path);

                    if(Objects.nonNull(resourceResolver.getResource(path))){
                        assetManager.deleteAsset(resourceResolver.getResource(path));
                    }
                } else {
                    LOG.info("Status is ignored, no replication action taken for path = {}", path);
                }
            }
        } catch (LoginException | ReplicationException e) {
            LOG.error("Replication error for path = {}", e);
        }
    }

    @Override
    public void startRequestForActivationWorkflow(String pagePath) {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "importerReplicationService");
        try(ResourceResolver resourceResolver = resourceResolverFactory.getServiceResourceResolver(param)) {
            WorkflowSession workflowSession = resourceResolver.adaptTo(WorkflowSession.class);
            WorkflowModel workflowModel = workflowSession.getModel(workflowModelId);
            WorkflowData workflowData = workflowSession.newWorkflowData("JCR_PATH", pagePath);
            Workflow workflow = workflowSession.startWorkflow(workflowModel, workflowData);
            LOG.info("Started workflow ID = {} for page = {}", workflow.getId(), pagePath);
        } catch (LoginException | WorkflowException e) {
            LOG.error("Error starting workflow for page = {}", pagePath, e);
        }
    }
}
