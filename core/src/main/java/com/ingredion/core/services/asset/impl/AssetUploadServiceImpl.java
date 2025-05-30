package com.ingredion.core.services.asset.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ingredion.core.services.asset.AssetUploadException;
import com.ingredion.core.services.asset.AssetUploadService;
import com.ingredion.core.services.sds.services.SdsDatabaseService;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.fluent.Form;
import org.apache.http.client.fluent.Request;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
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
        // Validate required parameters first
        if (assetPath == null || assetPath.isEmpty()) {
            throw new AssetUploadException("Asset path is required");
        }
        
        if (fileName == null || fileName.isEmpty()) {
            throw new AssetUploadException("File name is required");
        }
        
        if (properties == null || properties.isEmpty()) {
            throw new AssetUploadException("Asset properties are required");
        }
        
        try {
            int lastSlashIndex = assetPath.lastIndexOf('/');
            String assetFolderPath = assetPath.substring(0, lastSlashIndex);
            
            // Get the input stream based on the import option
            if ("technicalDocuments".equals(importOption)) {
                if (url == null || url.isEmpty()) {
                    throw new AssetUploadException("URL is required for technical documents");
                }
                log.info("Getting technical document from URL: {}", url);
                inputStream = sharePointService.getTechnicalDocument(url);
                if (inputStream == null) {
                    throw new AssetUploadException("Failed to get technical document from URL: " + url);
                }
            } else if (sdsId != null && sdsId != -1) {
                if (url == null || url.isEmpty()) {
                    throw new AssetUploadException("URL is required even when using SDS ID");
                }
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
            ObjectMapper mapper = new ObjectMapper();
            JsonNode uploadResponse = mapper.readTree(initiateUploadResponse);
            JsonNode filesJSON = uploadResponse.get("files");
            JsonNode fileJSON = filesJSON.get(0);
            log.info("fileJSON: {}", fileJSON.toString());
            log.info("uploadResponse: {}", uploadResponse.toString());

            // Upload binary
            uploadBinary(fileJSON, fileBytes);

            // Complete upload
            Integer completeResponse = completeUpload(this.aemCsHost, uploadResponse, fileName, mimeType, this.bearerToken);

            log.info("Complete Upload response code is: {} for asset at: {}", completeResponse, assetPath);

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

    private void uploadBinary(JsonNode fileJSON, byte[] fileBytes) throws AssetUploadException {
        try {
            String binaryPUTUrl = fileJSON.get("uploadURIs").get(0).asText();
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

    private Integer completeUpload(String aemCsHost, JsonNode uploadResponse, String fileName, String mimeType, String bearerToken) throws AssetUploadException {
        try {
            JsonNode filesJSON = uploadResponse.get("files");
            JsonNode fileJSON = filesJSON.get(0);
            String uploadToken = fileJSON.get("uploadToken").asText();
            String completeURI = aemCsHost + uploadResponse.get("completeURI").asText();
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
