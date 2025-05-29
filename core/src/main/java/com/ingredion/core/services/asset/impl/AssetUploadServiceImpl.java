package com.ingredion.core.services.asset.impl;

import com.day.cq.dam.api.Asset;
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
import java.io.ByteArrayOutputStream;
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
    private ResourceResolver resourceResolver;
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
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "ingredionAssetManager");
        try {
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
        } catch (LoginException e) {
            log.error("Failed to obtain a service resource resolver for ingredionAssetManager", e);
        }
    }

    @Deactivate
    public void deactivate() {
        resourceResolver.close();
    }

    @Override
    public Integer uploadAssetToCloud(String assetPath, String fileName, String url, Integer sdsId, String importOption, Map<String, Object> properties) throws Exception {
        try {
            int lastSlashIndex = assetPath.lastIndexOf('/');
            String assetFolderPath = assetPath.substring(0, lastSlashIndex);
            if ("technicalDocuments".equals(importOption)) {
                log.info("technicalDocuments ");
                inputStream = sharePointService.getTechnicalDocument(url);
            } else if (sdsId != -1 || sdsId != null) {

                log.info("sds ");
                inputStream = sharePointService.getTechnicalDocument(url);

            } else {
                inputStream = databaseService.getSdsDocument(sdsId);
            }
            String initiateUploadUrl = this.aemCsHost + assetFolderPath + ".initiateUpload.json";

            // 2. Get asset bytes from InputStream
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            IOUtils.copy(inputStream, baos);
            byte[] fileBytes = baos.toByteArray();
            inputStream.close();

            // 3. Initiate upload
            String initiateUploadResponse = initiateUpload(initiateUploadUrl, fileName, fileBytes.length, this.bearerToken);
            JSONObject uploadResponse = new JSONObject(initiateUploadResponse);
            JSONArray filesJSON = uploadResponse.getJSONArray("files");
            JSONObject fileJSON = filesJSON.getJSONObject(0);
            log.info("fileJSON {}",fileJSON.toString());
            log.info("uploadResponse {}",uploadResponse.toString());

            // 4. Upload binary
            uploadBinary(fileJSON, fileBytes);

            // 5. Complete upload
            Integer completeResponse = completeUpload(this.aemCsHost, uploadResponse, fileName, mimeType, this.bearerToken);

            log.info("Complete Upload response code is : {} asset uploaded at {} ", completeResponse, assetPath);
           // setMetaDataProperties(properties,assetPath);
            return completeResponse;
        } catch (Exception e) {
            log.error("Error uploading asset to cloud", e);
            throw e;
        }
    }
    private void setMetaDataProperties(Map<String, Object> properties, String assetPath) {
        log.info("inside setMetaDataProperties");

        try {
            log.info("setMetaDataProperties -Asset path {}",assetPath);
            Resource assetResource = resourceResolver.getResource(assetPath);
            if (assetResource == null) {
                throw new IllegalArgumentException("Asset not found at path: " + assetPath + " after retrying");
            }

            if (assetResource == null) {
                throw new IllegalArgumentException("Asset not found at path: " + assetPath);
            }

            Asset asset = assetResource.adaptTo(Asset.class);
            if (asset == null) {
                throw new IllegalArgumentException("Resource at path is not a valid asset: " + assetPath);
            }

            Node metadataNode = null;
            Node assetNode = asset.adaptTo(Node.class);
            if (assetNode != null && assetNode.hasNode("jcr:content/metadata")) {
                metadataNode = assetNode.getNode("jcr:content/metadata");


                for (Map.Entry<String, Object> entry : properties.entrySet()) {
                    Object value = entry.getValue();
                    String key = entry.getKey();
                    if (value == null) continue;
                    if (value instanceof String[]) {
                        metadataNode.setProperty(key, (String[]) value);
                        log.info("property {} set to field {} ", key,value);
                    } else if (value instanceof Boolean) {
                        metadataNode.setProperty(key, (Boolean) value);
                        log.info("property {} set to field {} ", key,value);

                    } else if (value instanceof Calendar) {
                        metadataNode.setProperty(key, (Calendar) value);
                        log.info("property {} set to field {} ", key,value);

                    } else {
                        metadataNode.setProperty(key, value.toString());
                        log.info("property {} set to field {} ", key,value);

                    }
                }
                resourceResolver.commit();
            }

        } catch (Exception e) {
            log.error("Failed to create or update asset", e);
        }
    }
    private String initiateUpload(String initiateUploadUrl, String fileName, int fileLength, String bearerToken) throws Exception {
        Form form = Form.form()
                .add("fileName", fileName)
                .add("fileSize", String.valueOf(fileLength));
        String response = Request.Post(initiateUploadUrl)
                .addHeader("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .addHeader("Authorization", "Bearer " + bearerToken)
                .bodyForm(form.build())
                .execute().returnContent().asString();
        log.info(" Initiate upload response: {}", response);
        return response;
    }

    private void uploadBinary(JSONObject fileJSON, byte[] fileBytes) throws Exception {
        String binaryPUTUrl = fileJSON.getJSONArray("uploadURIs").getString(0);
        HttpResponse putResponse = Request.Put(binaryPUTUrl)
                .bodyByteArray(fileBytes)
                .execute().returnResponse();
        int statusCode = putResponse.getStatusLine().getStatusCode();
        log.info("Blob store upload response code: {}", statusCode);
        if (statusCode < 200 || statusCode > 210) {
            throw new Exception("Error uploading the binary: Received HTTP " + statusCode);
        }
        log.info("Binary uploaded successfully to blob storage.");
    }

    private Integer completeUpload(String aemCsHost, JSONObject uploadResponse, String fileName, String mimeType, String bearerToken) throws Exception {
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
        log.info("Complete upload response code is : {}", response);
        return response;
    }
}