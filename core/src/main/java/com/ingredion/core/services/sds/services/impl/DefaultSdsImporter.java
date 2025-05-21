package com.ingredion.core.services.sds.services.impl;

import com.day.cq.commons.jcr.JcrConstants;
import com.ingredion.core.schedulers.ImportSchedulerConfiguration;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.asset.impl.AssetUploadJobConfig;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sds.models.Sds;
import com.ingredion.core.services.sds.models.SdsLocale;
import com.ingredion.core.services.sds.services.SdsDatabaseService;
import com.ingredion.core.services.sds.services.SdsImporter;
import org.apache.jackrabbit.commons.JcrUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;

import javax.jcr.Node;
import javax.jcr.Session;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static com.day.cq.dam.api.DamConstants.NT_DAM_ASSET;
import static com.ingredion.core.services.constants.IngredionImporterConstants.*;
import static com.ingredion.core.services.constants.IngredionImporterConstants.LOCALES_PATH;

@Component(
        service = SdsImporter.class,
        immediate = true
)
@Designate(ocd = AssetUploadJobConfig.class)
public class DefaultSdsImporter implements SdsImporter {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(DefaultSdsImporter.class);
    private static final int BATCH_SIZE = 100;

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Reference
    private SdsDatabaseService databaseService;

    @Reference
    private IngredionAssetManager assetManager;

    @Reference
    private JobManager jobManager;

    private ResourceResolver resourceResolver;
    private String bearer_token;
    private String aem_cs_host;

    @Override
    public List<ImporterResult> importSdsDocuments(ImporterOptions options) {
        List<Sds> sdsDocuments = new ArrayList<>();
        try {
            LOG.info(" --- Inside importSdsDocuments method ");
            sdsDocuments = databaseService.getSdsDocuments();
        } catch (Exception e) {
            LOG.error("Failed to retrieve SDS documents: {}", e.getMessage(), e);
            return Collections.emptyList();
        }

        List<ImporterResult> results = new ArrayList<>();

        for (int i = 0; i < sdsDocuments.size(); i++) {
            Sds sds = sdsDocuments.get(i);
            try {
                if (options.getAssetLimit() == -1 || i < options.getAssetLimit()) {
                    if (i % BATCH_SIZE == 0) {
                        try {
                            assetManager.commit();
                        } catch (Exception batchCommitException) {
                            LOG.error("Error committing asset manager batch: {}", batchCommitException.getMessage(), batchCommitException);
                        }
                    }
                    results.add(importSdsDocument(sds, options.isForce()));
                }
            } catch (Exception e) {
                LOG.error("Failed to import SDS (ID={}): {}", sds.getId(), e.getMessage(), e);
            }
        }

        try {
            results.addAll(deleteSdsDocuments(sdsDocuments));
        } catch (Exception e) {
            LOG.error("Failed to delete obsolete SDS documents: {}", e.getMessage(), e);
        }

        try {
            assetManager.commit();
        } catch (Exception e) {
            LOG.error("Final asset manager commit failed: {}", e.getMessage(), e);
        }

        return logResults(results);
    }

    @Override
    public List<ImporterResult> importSdsLocales() {
        List<SdsLocale> sdsLocales;
        try {
            sdsLocales = databaseService.getSdsLocales();
        } catch (Exception e) {
            LOG.error("Failed to retrieve SDS locales: {}", e.getMessage(), e);
            return Collections.emptyList();
        }

        List<ImporterResult> results = new ArrayList<>();
        try {
            Node localesNode = getLocalesNode();
            for (SdsLocale locale : sdsLocales) {
                results.add(getOrAddLocaleNode(localesNode, locale));
            }

            // remove locales that no longer exist in DB
            Set<String> localeCodes = sdsLocales.stream().map(SdsLocale::getLanguageCode).collect(Collectors.toSet());
            var nodeIter = localesNode.getNodes();
            while (nodeIter.hasNext()) {
                Node localeNode = nodeIter.nextNode();
                if (!localeCodes.contains(localeNode.getName())) {
                    results.add(new ImporterResult(localeNode.getPath(), localeNode.getName(), ImportStatus.DELETED));
                    localeNode.remove();
                }
            }
            localesNode.getSession().save();
        } catch (Exception e) {
            LOG.error("Failed to import SDS locales: {}", e.getMessage(), e);
        }
        return logResults(results);
    }

    @Activate
    public void activate(AssetUploadJobConfig config) {
        this.bearer_token= config.bearer_token();
        this.aem_cs_host= config.aem_cs_host();

        try {
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "sdsImporter");
            this.resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
            createSdsAssetFolder();
        } catch (Exception e) {
            LOG.error("Error activating DefaultSdsImporter: {}", e.getMessage(), e);
        }
    }

    @Deactivate
    public void deactivate() {
        try {
            if (resourceResolver != null) {
                resourceResolver.close();
            }
        } catch (Exception e) {
            LOG.error("Error deactivating DefaultSdsImporter: {}", e.getMessage(), e);
        }
    }

    private ImporterResult importSdsDocument(Sds sds, boolean force) {
        try {
            Resource assetFolder = assetManager.getAssetFolder(PATH_SDS, sds.getLanguageCode());
            Resource assetResource = assetFolder.getChild(sds.getFileName());

            ImportStatus status;
            Calendar assetLastModified = null;
            if (assetResource != null) {
                try {
                    Resource meta = assetResource.getChild(PATH_METADATA);
                    if (meta != null) {
                        assetLastModified = meta.getValueMap().get(PROPERTY_LAST_MODIFIED, Calendar.class);
                    }
                } catch (Exception ignored) {
                }
                if (force) {
                    status = ImportStatus.UPDATED;
                    LOG.debug("force updating existing SDS = {}", assetResource.getPath());
                } else {
                    status = sds.getLastModified().after(assetLastModified) ? ImportStatus.UPDATED : ImportStatus.IGNORED;
                    if (status == ImportStatus.UPDATED) {
                        LOG.debug("updating existing SDS = {}", assetResource.getPath());
                    } else {
                        LOG.trace("ignoring existing SDS = {}", assetResource.getPath());
                    }
                }
            } else {
                status = ImportStatus.CREATED;
                LOG.debug("creating asset for SDS = {}", sds);
            }

            if (status != ImportStatus.IGNORED) {
                // get stream for asset ID
                InputStream inputStream = databaseService.getSdsDocument(sds.getId());
                Map<String, Object> properties = new HashMap<>();
                properties.put(PROPERTY_ID, sds.getId());
                properties.put(PROPERTY_PRODUCT_NAME, sds.getProductName());
                properties.put(PROPERTY_PRODUCT_NUMBER, sds.getProductNumber());
                properties.put(PROPERTY_LAST_MODIFIED, sds.getLastModified());
                properties.put(PROPERTY_LANGUAGE_CODE, sds.getLanguageCode());
                properties.put(PROPERTY_DOC_CATEGORY, "sds");

                assetManager.createOrUpdateAsset(assetFolder, sds.getFileName(), inputStream, properties, this.bearer_token, this.bearer_token);


            }
            return new ImporterResult(assetFolder.getPath() + "/" + sds.getFileName(), sds.getFileName(), status);
        } catch (Exception e) {
            LOG.error("Error importing SDS document {}: {}", sds, e.getMessage(), e);
            return new ImporterResult(null, sds != null ? sds.getFileName() : null, ImportStatus.FAILED);
        }
    }

    private List<ImporterResult> deleteSdsDocuments(List<Sds> sdsList) {
        List<ImporterResult> results = new ArrayList<>();
        try {
            Set<String> sdsIds = sdsList.stream()
                    .map(sds -> sds.getLanguageCode() + "/" + sds.getFileName())
                    .collect(Collectors.toSet());
            Session session = resourceResolver.adaptTo(Session.class);

            for (Resource assetResource : assetManager.findAllAssets(PATH_SDS)) {
                String id = assetResource.getPath().substring((PATH_SDS + "/").length());
                try {
                    boolean endsWithPdf = false;
                    try {
                        endsWithPdf = session.getNode(assetResource.getPath() + "/jcr:content/metadata")
                                .getProperty("ingredion:productName")
                                .getValue()
                                .getString()
                                .endsWith(".pdf");
                    } catch (Exception ignored) {}
                    if (!sdsIds.contains(id) && !endsWithPdf) {
                        LOG.info("deleting SDS document from path = {}", assetResource.getPath());
                        results.add(new ImporterResult(assetResource.getPath(), assetResource.getName(), ImportStatus.DELETED));
                        assetManager.deleteAsset(assetResource);
                    }
                } catch (Exception e) {
                    LOG.error("Error deleting SDS asset {}: {}", assetResource.getPath(), e.getMessage(), e);
                }
            }

            for (Resource folder : assetManager.findAllAssetFolders(PATH_SDS)) {
                boolean hasAssets = false;
                for (Resource child : folder.getChildren()) {
                    if (NT_DAM_ASSET.equals(child.getResourceType())) {
                        hasAssets = true;
                        break;
                    }
                }
                if (!hasAssets) {
                    LOG.info("removing empty asset folder = {}", folder.getPath());
                    assetManager.deleteAsset(folder);
                }
            }
        } catch (Exception e) {
            LOG.error("Error deleting SDS documents/folders: {}", e.getMessage(), e);
        }
        return results;
    }

    private void createSdsAssetFolder() {
        try {
            Session session = resourceResolver.adaptTo(Session.class);
            JcrUtils.getOrCreateByPath(PATH_SDS, JcrResourceConstants.NT_SLING_ORDERED_FOLDER, session);
            session.save();
            LOG.info("created asset folder at {}",PATH_SDS);
        } catch (Exception e) {
            LOG.error("Error creating SDS asset folder: {}", e.getMessage(), e);
        }
    }

    private ImporterResult getOrAddLocaleNode(Node localesNode, SdsLocale sdsLocale) {
        try {
            Node localeNode;
            ImportStatus status;
            if (localesNode.hasNode(sdsLocale.getLanguageCode())) {
                localeNode = localesNode.getNode(sdsLocale.getLanguageCode());
                status = SdsLocale.fromNode(localeNode).equals(sdsLocale) ? ImportStatus.IGNORED : ImportStatus.UPDATED;
            } else {
                localeNode = localesNode.addNode(sdsLocale.getLanguageCode(), JcrConstants.NT_UNSTRUCTURED);
                status = ImportStatus.CREATED;
            }

            if (status != ImportStatus.IGNORED) {
                localeNode.setProperty("region", sdsLocale.getRegion());
                localeNode.setProperty("language", sdsLocale.getLanguage());
            }
            return new ImporterResult(localeNode.getPath(), sdsLocale.getLanguageCode(), status);
        } catch (Exception e) {
            LOG.error("Error creating or updating locale node for {}: {}", sdsLocale, e.getMessage(), e);
            return new ImporterResult(null, sdsLocale != null ? sdsLocale.getLanguageCode() : null, ImportStatus.FAILED);
        }
    }

    private Node getLocalesNode() throws Exception {
        Session session = resourceResolver.adaptTo(Session.class);
        return session.getNode(LOCALES_PATH);
    }

    // logResults should be implemented in your ImporterLoggingTrait or here
    private List<ImporterResult> logResults(List<ImporterResult> results) {
        LOG.info("Imported SDS documents/locales, results count: {}", results.size());
        return results;
    }
}
