package com.ingredion.core.services.asset.impl;

import com.day.cq.dam.api.Asset;
import com.ingredion.core.services.asset.AssetUploadException;
import com.ingredion.core.services.asset.AssetUploadService;
import com.ingredion.core.services.sds.services.SdsDatabaseService;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
//import com.ingredion.core.services.taxonomy.models.TechnicalDocument;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.fluent.Form;
import org.apache.http.client.fluent.Request;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.JobManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@Component(service = AssetUploadService.class, immediate = true)
@Designate(ocd = AssetUploadJobConfig.class)
public class AssetUploadServiceImpl implements AssetUploadService {

    private static final Logger log = LoggerFactory.getLogger(AssetUploadServiceImpl.class);
    private String mimeType = "application/pdf";
    private String bearerToken;
    private String aemCsHost;
    private InputStream inputStream ;


    @Reference
    private ResourceResolverFactory resourceResolverFactory;
    @Reference
    private IngredionSharePointService sharePointService;
    @Reference
    private SdsDatabaseService databaseService;
    public static final String TOPIC = "com/ingredion/metadata";

    @Reference
    private JobManager jobManager;

    @Activate
    public void activate(AssetUploadJobConfig config) {
        this.bearerToken = config.bearer_token();
        this.aemCsHost = config.aem_cs_host();
    }

    @Deactivate
    public void deactivate() {
        // No ResourceResolver to close
    }

    @Override
    public Integer uploadAssetToCloud(String assetPath, String fileName, String url, Integer sdsId, String importOption, Map<String, Object> properties) throws AssetUploadException {
        try {
            int lastSlashIndex = assetPath.lastIndexOf('/');
            String assetFolderPath = assetPath.substring(0, lastSlashIndex);
            
            // Get the input stream based on the import option
            if ("technicalDocuments".equals(importOption)) {
                log.info("Getting technical document from URL: {}", url);
                inputStream = sharePointService.getTechnicalDocument(url);
                if (inputStream == null) {
                    throw new AssetUploadException("Failed to get technical document from URL: " + url);
                }
            } else if (sdsId != null && sdsId != -1) {
                log.info("Getting SDS document with ID: {}", sdsId);
                inputStream = databaseService.getSdsDocument(sdsId);
                if (inputStream == null) {
                    throw new AssetUploadException("Failed to get SDS document with ID: " + sdsId);
                }
            } else {
                throw new AssetUploadException("Invalid import option or missing required parameters");
            }
            
            String initiateUploadUrl = this.aemCsHost + assetFolderPath + ".initiateUpload.json";

            // Get asset bytes from InputStream
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            IOUtils.copy(inputStream, baos);
            byte[] fileBytes = baos.toByteArray();
            inputStream.close();

            // Initiate upload
            String initiateUploadResponse = initiateUpload(initiateUploadUrl, fileName, fileBytes.length, this.bearerToken);
            JSONObject uploadResponse = new JSONObject(initiateUploadResponse);
            JSONArray filesJSON = uploadResponse.getJSONArray("files");
            JSONObject fileJSON = filesJSON.getJSONObject(0);
            log.info("fileJSON: {}", fileJSON.toString());
            log.info("uploadResponse: {}", uploadResponse.toString());

            // Upload binary
            uploadBinary(fileJSON, fileBytes);

            // Complete upload
            Integer completeResponse = completeUpload(this.aemCsHost, uploadResponse, fileName, mimeType, this.bearerToken);

            log.info("Complete Upload response code is: {} for asset at: {}", completeResponse, assetPath);
            // setMetaDataProperties(properties, assetPath);
            return completeResponse;
        } catch (AssetUploadException e) {
            // Just throw the exception without logging, as it will be logged by the caller
            throw e;
        } catch (IOException e) {
            // Create and throw a new exception without logging
            throw new AssetUploadException("I/O error during asset upload", e);
        } catch (IllegalArgumentException e) {
            throw new AssetUploadException("Invalid argument error uploading asset to cloud", e);
        } catch (SecurityException e) {
            throw new AssetUploadException("Security error uploading asset to cloud", e);
        } catch (RuntimeException e) {
            throw new AssetUploadException("Runtime error uploading asset to cloud", e);
        } catch (Exception e) {
            // Fallback for any other exceptions
            throw new AssetUploadException("Unexpected error uploading asset to cloud", e);
        }
    }
    private void setMetaDataProperties(Map<String, Object> properties, String assetPath) {
        log.info("Setting metadata properties for asset at path: {}", assetPath);
        ResourceResolver resolver = null;
        
        try {
            // Get a new ResourceResolver for this operation
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "ingredionAssetManager");
            resolver = resourceResolverFactory.getServiceResourceResolver(param);
            
            Resource assetResource = resolver.getResource(assetPath);
            if (assetResource == null) {
                log.error("Asset not found at path: {}", assetPath);
                return;
            }
            Node assetNode = assetResource.adaptTo(Node.class);
            if (assetNode == null) {
                log.error("Could not adapt asset to Node: {}", assetPath);
                return;
            }

            if (!assetNode.hasNode("jcr:content/metadata")) {
                log.error("Asset does not have metadata node: {}", assetPath);
                return;
            }
            
            Node metadataNode = assetNode.getNode("jcr:content/metadata");
            
            for (Map.Entry<String, Object> entry : properties.entrySet()) {
                Object value = entry.getValue();
                String key = entry.getKey();
                if (value == null) continue;
                
                try {
                    if (value instanceof String[]) {
                        metadataNode.setProperty(key, (String[]) value);
                        log.debug("Set array property {} to value {}", key, value);
                    } else if (value instanceof Boolean) {
                        metadataNode.setProperty(key, (Boolean) value);
                        log.debug("Set boolean property {} to value {}", key, value);
                    } else if (value instanceof Calendar) {
                        metadataNode.setProperty(key, (Calendar) value);
                        log.debug("Set calendar property {} to value {}", key, value);
                    } else {
                        metadataNode.setProperty(key, value.toString());
                        log.debug("Set string property {} to value {}", key, value);
                    }
                } catch (javax.jcr.RepositoryException re) {
                    log.error("Repository error setting property {}: {}", key, re.getMessage());
                }
            }
            
            try {
                resolver.commit();
                log.info("Successfully updated metadata for asset: {}", assetPath);
            } catch (org.apache.sling.api.resource.PersistenceException pe) {
                log.error("Failed to commit changes to asset metadata: {}", pe.getMessage());
            }
        } catch (LoginException le) {
            log.error("Failed to obtain resource resolver: {}", le.getMessage());
        } catch (javax.jcr.RepositoryException re) {
            log.error("Repository error accessing asset metadata: {}", re.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("Invalid argument error updating asset metadata: {}", e.getMessage());
        } catch (IllegalStateException e) {
            log.error("Illegal state error updating asset metadata: {}", e.getMessage());
        } catch (RuntimeException e) {
            log.error("Runtime error updating asset metadata: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error updating asset metadata: {}", e.getMessage());
        } finally {
            // Always close the ResourceResolver when done
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
    }
    private String initiateUpload(String initiateUploadUrl, String fileName, int fileLength, String bearerToken) throws AssetUploadException {
        try {
            Form form = Form.form()
                    .add("fileName", fileName)
                    .add("fileSize", String.valueOf(fileLength));
            String response = Request.Post(initiateUploadUrl)
                    .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .addHeader("Authorization", "Bearer " + bearerToken)
                    .bodyForm(form.build())
                    .execute().returnContent().asString();
            log.info("Initiate upload response: {}", response);
            return response;
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            throw new AssetUploadException("Failed to initiate upload: " + e.getMessage(), e);
        }
    }

    private void uploadBinary(JSONObject fileJSON, byte[] fileBytes) throws AssetUploadException {
        try {
            String binaryPUTUrl = fileJSON.getJSONArray("uploadURIs").getString(0);
            HttpResponse putResponse = Request.Put(binaryPUTUrl)
                    .bodyByteArray(fileBytes)
                    .execute().returnResponse();
            int statusCode = putResponse.getStatusLine().getStatusCode();
            log.info("Blob store upload response code: {}", statusCode);
            if (statusCode < 200 || statusCode > 210) {
                throw new AssetUploadException("Error uploading the binary: Received HTTP " + statusCode);
            }
            log.info("Binary uploaded successfully to blob storage.");
        } catch (AssetUploadException e) {
            throw e;
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            throw new AssetUploadException("Failed to upload binary: " + e.getMessage(), e);
        }
    }

    private Integer completeUpload(String aemCsHost, JSONObject uploadResponse, String fileName, String mimeType, String bearerToken) throws AssetUploadException {
        try {
            JSONArray filesJSON = uploadResponse.getJSONArray("files");
            JSONObject fileJSON = filesJSON.getJSONObject(0);
            String uploadToken = fileJSON.getString("uploadToken");
            String completeURI = aemCsHost + uploadResponse.getString("completeURI");
            Form form = Form.form()
                    .add("uploadToken", uploadToken)
                    .add("fileName", fileName)
                    .add("mimeType", mimeType);
            Integer response = Request.Post(completeURI)
                    .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .addHeader("Authorization", "Bearer " + bearerToken)
                    .bodyForm(form.build())
                    .execute().returnResponse().getStatusLine().getStatusCode();
            log.info("Complete upload response code: {}", response);
            return response;
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            throw new AssetUploadException("Failed to complete upload: " + e.getMessage(), e);
        }
    }
}
