package com.ingredion.core.services.audit.impl;

import com.day.cq.commons.jcr.JcrConstants;
import com.day.cq.commons.jcr.JcrUtil;
import com.ingredion.core.services.audit.ImporterAuditRecord;
import com.ingredion.core.services.audit.ImporterAuditService;
import com.ingredion.core.services.result.ImporterExecutionResult;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.PathNotFoundException;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import static com.day.cq.commons.jcr.JcrConstants.JCR_CONTENT;
import static com.day.cq.commons.jcr.JcrConstants.MIX_CREATED;

import static com.ingredion.core.services.constants.IngredionImporterConstants.*;

/**
 * Default implementation of the ImporterAuditService.
 */
@Component(service = ImporterAuditService.class)
public class DefaultImporterAuditService implements ImporterAuditService {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultImporterAuditService.class);

    protected static final String DATE_FORMAT = "yyyy/MM/dd";

    protected static final String NAME_AUDIT = "audit";

    protected static final String NAME_PREFIX_RECORD = "record";

    private static final String PATH_AUDIT = PATH_IMPORTER + "/" + JCR_CONTENT + "/" + NAME_AUDIT;

    private static final String DATE_FORMAT_YEAR = "yyyy";

    private static final String DATE_FORMAT_MONTH = "MM";

    private static final String DATE_FORMAT_DAY = "dd";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    private ResourceResolver resourceResolver;

    @Override
    public void createAuditRecord(ImporterExecutionResult result) {
        try {
            Resource auditRecordRes = createAuditRecordResource(this.resourceResolver);
            ModifiableValueMap props = auditRecordRes.adaptTo(ModifiableValueMap.class);
            LOG.info("results in default importer audit service (count={}): {}",
                    result.getResults().size(), 
                    result.getResults());
           
			/*
			 * String[] resultStrings = result.getResults().stream() .map(r ->
			 * MAP_JOINER.join((Iterable<?>) r.toList())) .toArray(String[]::new);
			 */
            
            
			String[] resultStrings = result.getResults().stream()
					.map(r -> r.toList().stream().map(String::valueOf).collect(Collectors.joining("|")))
					.toArray(String[]::new);
            
            LOG.info("resultsStrings: {}",Arrays.toString(resultStrings));   
            props.put(PROPERTY_RESULTS, resultStrings);
            props.put(PROPERTY_DURATION, result.getDuration());

            this.resourceResolver.commit();

            LOG.info("created audit record = {}", auditRecordRes.getPath());
        } catch (LoginException | PersistenceException e) {
            LOG.error("error creating audit record", e);
        }
    }

    @Override
    public void createAuditRecord(Throwable throwable) {
        try {
            Resource auditRecordResource = createAuditRecordResource(this.resourceResolver);
            ModifiableValueMap props = auditRecordResource.adaptTo(ModifiableValueMap.class);
            if (props != null) {
                props.put(PROPERTY_EXCEPTION_STACK_TRACE, ExceptionUtils.getStackTrace(throwable));
                this.resourceResolver.commit();
                LOG.info("Created audit record at  {}", auditRecordResource.getPath());
            } else {
                LOG.error("Cannot adapt resource to ModifiableValueMap at {}", auditRecordResource.getPath());
            }
        } catch (PersistenceException | LoginException e) {
            LOG.error("error creating audit record", e);
        }
    }

    @Override
    public ImporterAuditRecord getAuditRecord(String path) {
        try {
            return ImporterAuditRecord.fromNode(getSession().getNode(path), true);
        } catch (RepositoryException e) {
            LOG.error("error getting audit record", e);
            return null;
        }
    }

    @Override
    public List<ImporterAuditRecord> getAuditRecords() {
        try {
            return findAuditRecordNodes(getSession().getNode(PATH_AUDIT));
        } catch (RepositoryException e) {
            LOG.error("error getting audit records", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<ImporterAuditRecord> getAuditRecords(Calendar startDate, Calendar endDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
        
        /*
        checkArgument(!startDate.after(endDate), "start date %s must not be after end date %s",
                dateFormat.format(startDate.getTime()), dateFormat.format(endDate.getTime())); */
        
        if (startDate.after(endDate)) {
            throw new IllegalArgumentException(String.format(
                "start date %s must not be after end date %s",
                dateFormat.format(startDate.getTime()),
                dateFormat.format(endDate.getTime())
            ));
        }

        List<ImporterAuditRecord> auditRecords = new ArrayList<>();
        try {
            Node auditNode = getSession().getNode(PATH_AUDIT);
            Calendar currentDate = (Calendar) startDate.clone();
            while (!currentDate.after(endDate)) {
                String currentDateRelativePath = dateFormat.format(currentDate.getTime());
                if (auditNode.hasNode(currentDateRelativePath)) {
                    Node currentDateNode = auditNode.getNode(currentDateRelativePath+PATH_AUDIT_RECORD);
                    NodeIterator nodeIterator = currentDateNode.getNodes();
                    while (nodeIterator.hasNext()) {
                        Node node = nodeIterator.nextNode();
                        auditRecords.add(ImporterAuditRecord.fromNode(node));
                    }
                    currentDate.add(Calendar.DAY_OF_MONTH, 1);
                }
            }
        } catch (RepositoryException e) {
            LOG.error("error getting audit records", e);
        }
        return auditRecords;
    }

        @Activate
    protected void activate() {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "importerAuditService");
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
            createAuditNode();
        } catch (Exception e) {
            LOG.error("error activating service", e);
        }
    }

    @Deactivate
    protected void deactivate() {
        if (resourceResolver != null && resourceResolver.isLive()) {
            resourceResolver.close();
        }
    }

    private void createAuditNode() {
        try {
            JcrUtil.createPath(PATH_AUDIT, JcrConstants.NT_UNSTRUCTURED, getSession());
            getSession().save();
        } catch (PathNotFoundException exception) {
            LOG.error("Path NotFound Exception audit record", exception);
        } catch (RepositoryException e) {
            LOG.error("error creating audit node", e);
        }
    }
    private Resource createAuditRecordResource(ResourceResolver resolver) throws LoginException, PersistenceException {
        Resource auditResource = null;
        try  {

            Calendar date = Calendar.getInstance();

            StringBuilder builder = new StringBuilder(PATH_AUDIT);

            builder.append("/");
            builder.append(new SimpleDateFormat(DATE_FORMAT_YEAR).format(date.getTime()));
            builder.append("/");
            builder.append(new SimpleDateFormat(DATE_FORMAT_MONTH).format(date.getTime()));
            builder.append("/");
            builder.append(new SimpleDateFormat(DATE_FORMAT_DAY).format(date.getTime()));
            builder.append("/");
            builder.append(NAME_PREFIX_RECORD);

            String auditRecordPath = builder.toString();
            Resource parent = ResourceUtil.getOrCreateResource(resolver, auditRecordPath, JcrConstants.NT_UNSTRUCTURED, JcrConstants.NT_UNSTRUCTURED, false);

            // Generate a unique node name under the computed path
            String name = NAME_PREFIX_RECORD + UUID.randomUUID();
            Map<String, Object> props = new HashMap<>();
            props.put(JcrConstants.JCR_PRIMARYTYPE, JcrConstants.NT_UNSTRUCTURED);

            auditResource = resolver.create(parent, name, props);
            Node node = auditResource.adaptTo(Node.class);
            if (node != null) {
                node.addMixin(MIX_CREATED);
            }

            resolver.commit();
            return auditResource;
        } catch (PersistenceException | RepositoryException e) {
            LOG.error("error creating audit resource", e);
        }
        return auditResource;
    }
    private Node createAuditRecordNode() throws RepositoryException {
        Calendar date = Calendar.getInstance();

        StringBuilder builder = new StringBuilder(PATH_AUDIT);

        builder.append("/");
        builder.append(new SimpleDateFormat(DATE_FORMAT_YEAR).format(date.getTime()));
        builder.append("/");
        builder.append(new SimpleDateFormat(DATE_FORMAT_MONTH).format(date.getTime()));
        builder.append("/");
        builder.append(new SimpleDateFormat(DATE_FORMAT_DAY).format(date.getTime()));
        builder.append("/");
        builder.append(NAME_PREFIX_RECORD);

        String auditRecordPath = builder.toString();
        Node auditRecordNode = JcrUtil.createUniquePath(auditRecordPath, JcrConstants.NT_UNSTRUCTURED, getSession());

        auditRecordNode.addMixin(MIX_CREATED);

        return auditRecordNode;
    }

    private List<ImporterAuditRecord> findAuditRecordNodes(Node rootNode) throws RepositoryException {
        List<ImporterAuditRecord> auditRecords = new ArrayList<>();

        NodeIterator nodeIterator = rootNode.getNodes();
        while (nodeIterator.hasNext()) {
            Node node = nodeIterator.nextNode();
            if (node.getName().startsWith(NAME_PREFIX_RECORD)) {
                auditRecords.add(ImporterAuditRecord.fromNode(node));
            }

            auditRecords.addAll(findAuditRecordNodes(node));
        }

        return auditRecords;
    }

    private Session getSession() {
        return resourceResolver.adaptTo(Session.class);
    }
}
