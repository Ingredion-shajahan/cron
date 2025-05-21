package com.ingredion.core.services.technicaldocuments.impl;

import com.ingredion.core.services.asset.IngredionAssetManager;
import com.ingredion.core.services.asset.impl.AssetUploadJobConfig;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.TechnicalDocument;
import com.ingredion.core.services.technicaldocuments.TechnicalDocumentsImporter;
import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@Component(
        service = TechnicalDocumentsImporter.class,
        immediate = true
)
@Designate(ocd = AssetUploadJobConfig.class)
public class DefaultTechnicalDocumentsImporter implements TechnicalDocumentsImporter {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultTechnicalDocumentsImporter.class);
    private static final int BATCH_SIZE = 100;

    @Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();

    @Reference
    private IngredionAssetManager assetManager;
    private String bearer_token;
    private String aem_cs_host;

    @Activate
    public void activate(AssetUploadJobConfig config) {
        this.bearer_token = config.bearer_token();
        this.aem_cs_host = config.aem_cs_host();
    }
    @Override
    public List<ImporterResult> importTechnicalDocuments(ImporterOptions options) {
        List<ImporterResult> results = new ArrayList<>();
        int count = 0;

        for (IngredionSharePointService sharePointService : sharePointServices) {
            try {
                List<TechnicalDocument> technicalDocuments = sharePointService.getTechnicalDocuments();
                Region region = sharePointService.getRegion();

                for (TechnicalDocument technicalDocument : technicalDocuments) {
                    try {
                        if (options.getAssetLimit() == -1 || count < options.getAssetLimit()) {
                            if (count % BATCH_SIZE == 0) {
                                try {
                                    assetManager.commit();
                                } catch (Exception e) {
                                    LOG.error("Error committing asset manager batch: {}", e.getMessage(), e);
                                }
                            }
                            results.add(importTechnicalDocument(sharePointService, region, technicalDocument, options.isForce()));
                            count++;
                        }
                    } catch (Exception e) {
                        LOG.error("Error importing technical document (id={}): {}", technicalDocument.getId(), e.getMessage(), e);
                    }
                }

                try {
                    results.addAll(deleteTechnicalDocuments(region, technicalDocuments));
                } catch (Exception e) {
                    LOG.error("Error deleting technical documents: {}", e.getMessage(), e);
                }
            } catch (Exception e) {
                LOG.error("Error processing sharePointService {}: {}", sharePointService != null ? sharePointService.getRegion() : "unknown", e.getMessage(), e);
            }
        }

        try {
            assetManager.commit();
        } catch (Exception e) {
            LOG.error("Error committing asset manager: {}", e.getMessage(), e);
        }

        return logResults(results);
    }

    public synchronized void bindIngredionSharePointService(IngredionSharePointService sharePointService) {
        LOG.info("Adding sharepoint service for region = {}", sharePointService.getRegion().getTitle());
        sharePointServices.add(sharePointService);
    }

    public synchronized void unbindIngredionSharePointService(IngredionSharePointService sharePointService) {
        LOG.info("Removing sharepoint service for region = {}", sharePointService.getRegion().getTitle());
        sharePointServices.remove(sharePointService);
    }

    private ImporterResult importTechnicalDocument(IngredionSharePointService sharePointService, Region region,
                                                   TechnicalDocument technicalDocument, boolean force) {
        try {
            Resource regionFolder = assetManager.getAssetFolder("/content/dam/technical-documents", region);
            String name = technicalDocument.getTitle().replaceAll("[^\\w\\s-]", " ");
            Resource assetResource = regionFolder.getChild(name);
            String docType = String.valueOf(technicalDocument.getDocumentType());
            LOG.debug("------------------docName printing-{}, docType printing - {}", name.toUpperCase(), docType);

            ImportStatus status;
            if (docType != null && (docType.contains("SDS") || docType.contains("MSDS"))) {
                // Handle SDS case
                Resource assetFolder = assetManager.getAssetFolder("/content/dam/sds", technicalDocument.getLanguageCode());
                assetResource = assetFolder.getChild(name);
                Calendar assetLastModified = getAssetLastModified(assetResource);

                if (force) {
                    status = ImportStatus.UPDATED;
                    LOG.debug("force updating existing SDS fetched from share point = {}", assetResource.getPath());
                } else {
                    status = technicalDocument.getModified().after(assetLastModified) ? ImportStatus.UPDATED : ImportStatus.IGNORED;
                    if (status == ImportStatus.UPDATED) {
                        LOG.debug("updating existing SDS fetched from share point = {}", assetResource.getPath());
                    } else {
                        LOG.trace("ignoring existing SDS fetched from share point = {}", assetResource.getPath());
                    }
                }

                if (status != ImportStatus.IGNORED && Boolean.TRUE.equals(technicalDocument.isPublick())) {
                    InputStream inputStream = sharePointService.getTechnicalDocument(technicalDocument.getUrl());
                    String[] productNumbers = new String[]{technicalDocument.getProductNumber()};

                    Map<String, Object> properties = new HashMap<>();
                    properties.put("ingredion:id", technicalDocument.getId());
                    properties.put("ingredion:productName", technicalDocument.getTitle());
                    properties.put("ingredion:productNumber", productNumbers);
                    properties.put("ingredion:lastModified", technicalDocument.getModified());
                    properties.put("ingredion:languageCode", technicalDocument.getLanguageCode());
                    properties.put("ingredion:docCategory", "sds");
                    properties.put("ingredion:public", technicalDocument.isPublick());
                    properties.put("ingredion:extranet", technicalDocument.isExtranet());

                    if (inputStream != null) {
                        assetManager.createOrUpdateAsset(assetFolder, name, inputStream, properties,this.bearer_token,this.aem_cs_host);
                    } else {
                        LOG.info("docname flagged- {}, inputStream- {}, status-{}---regionFolder- {}",
                                name.toUpperCase(), inputStream, status, regionFolder);
                    }
                }
                return new ImporterResult(assetFolder.getPath() + "/" + name, name, status);

            } else {
                // Handle regular technical document
                Calendar lastModified = getAssetLastModified(assetResource);

                if (force) {
                    status = ImportStatus.UPDATED;
                    LOG.debug("forcing update of existing technical document = {}", assetResource.getPath());
                } else {
                    status = technicalDocument.getModified().after(lastModified) ? ImportStatus.UPDATED : ImportStatus.IGNORED;
                    if (status == ImportStatus.UPDATED) {
                        LOG.debug("updating existing technical document = {}", assetResource.getPath());
                    } else {
                        LOG.trace("ignoring existing technical document = {}", assetResource.getPath());
                    }
                }

                if (status != ImportStatus.IGNORED && Boolean.TRUE.equals(technicalDocument.isPublick())) {
                    InputStream inputStream = sharePointService.getTechnicalDocument(technicalDocument.getUrl());
                    LOG.debug("import status-{} and docName is-{}", status, name.toUpperCase());

                    Map<String, Object> properties = new HashMap<>();
                    properties.put("ingredion:id", technicalDocument.getId());
                    properties.put("ingredion:documentTypeId", technicalDocument.getDocumentType());
                    properties.put("ingredion:productIds", technicalDocument.getProducts().stream()
                            .map(p -> p.getId().toString()).toArray(String[]::new));
                    properties.put("ingredion:lastModified", technicalDocument.getModified());
                    properties.put("ingredion:docCategory", "technical");
                    properties.put("ingredion:public", technicalDocument.isPublick());
                    properties.put("ingredion:extranet", technicalDocument.isExtranet());

                    if (inputStream != null) {
                        assetManager.createOrUpdateAsset(regionFolder, name, inputStream, properties,this.bearer_token,this.aem_cs_host);
                    } else {
                        LOG.info("docname flagged- {}, inputStream- {}, status-{}---regionFolder- {}",
                                name.toUpperCase(), inputStream, status, regionFolder);
                    }
                }
                return new ImporterResult(regionFolder.getPath() + "/" + name, name, status);
            }
        } catch (Exception e) {
            LOG.error("Exception importing technical document {}: {}", technicalDocument != null ? technicalDocument.getId() : "null", e.getMessage(), e);
            return new ImporterResult(null, technicalDocument != null ? technicalDocument.getTitle() : null, ImportStatus.FAILED);
        }
    }

    private List<ImporterResult> deleteTechnicalDocuments(Region region, List<TechnicalDocument> technicalDocuments) {
        List<ImporterResult> results = new ArrayList<>();
        try {
            Set<String> names = technicalDocuments.stream()
                    .map(td -> td.getTitle().replaceAll("[^\\w\\s-]", " "))
                    .collect(Collectors.toSet());

            Set<String> allDocIds = sharePointServices.stream()
                    .flatMap(sps -> sps.getTechnicalDocuments().stream())
                    .map(techDoc -> techDoc.getId().toString())
                    .collect(Collectors.toSet());

            assetManager.getSdsAssets().forEach(sds -> {
                try {
                    String productName = sds.getMetadataValue("ingredion:productName");
                    if (productName != null && productName.endsWith(".pdf")) {
                        if (!names.contains(sds.getName()) &&
                                !allDocIds.contains(sds.getMetadataValue("ingredion:id"))) {
                            LOG.info("deleting SDS Document = {}", sds.getPath());
                            results.add(new ImporterResult(sds.getPath(), sds.getName(), ImportStatus.DELETED));
                            assetManager.deleteAsset(sds.adaptTo(Resource.class));
                        }
                    }
                } catch (Exception e) {
                    LOG.error("Error deleting SDS asset: {}", e.getMessage(), e);
                }
            });

            assetManager.getTechnicalDocumentAssets(region).forEach(asset -> {
                try {
                    if (!names.contains(asset.getName())) {
                        LOG.info("deleting technical document = {}", asset.getPath());
                        results.add(new ImporterResult(asset.getPath(), asset.getName(), ImportStatus.DELETED));
                        assetManager.deleteAsset(asset.adaptTo(Resource.class));
                    } else {
                        String assetName = asset.getName();
                        if (assetName != null && (assetName.toUpperCase().contains("SDS") || assetName.toUpperCase().contains("MSDS"))) {
                            LOG.info("************** deleting the sds documents under technical folder imported from share point **************** ");
                            LOG.info("deleting technical document = {}", asset.getPath());
                            results.add(new ImporterResult(asset.getPath(), asset.getName(), ImportStatus.DELETED));
                            assetManager.deleteAsset(asset.adaptTo(Resource.class));
                        }
                    }
                } catch (Exception e) {
                    LOG.error("Error deleting technical document asset: {}", e.getMessage(), e);
                }
            });
        } catch (Exception e) {
            LOG.error("Error in deleteTechnicalDocuments: {}", e.getMessage(), e);
        }
        return results;
    }

    private Calendar getAssetLastModified(Resource assetResource) {
        try {
            Resource meta = assetResource != null ? assetResource.getChild("/jcr:content/metadata") : null;
            return meta != null
                    ? meta.getValueMap().get("ingredion:lastModified", Calendar.class)
                    : null;
        } catch (Exception e) {
            LOG.warn("Error getting last modified date for resource: {}", e.getMessage(), e);
            return null;
        }
    }

    // Your logResults implementation, or use default logging.
    private List<ImporterResult> logResults(List<ImporterResult> results) {
        LOG.info("ImportCompleted: {} results", results.size());
        return results;
    }
}
