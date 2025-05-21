package com.ingredion.core.services.asset.job;

import com.ingredion.core.services.asset.AssetUploadService;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=com/ingredion/aem/asset-upload"
        }
)
public class AssetUploadJobConsumer implements JobConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(AssetUploadJobConsumer.class);

    @Reference
    private AssetUploadService assetUploadService;

    @Override
    public JobResult process(Job job) {
        LOG.info(" *********** AssetUploadJobConsumer process ");
        String assetPath = job.getProperty("assetPath", String.class);
        String mimeType = job.getProperty("mimeType", String.class);
        String bearerToken = job.getProperty("bearerToken", String.class);
        String aemCsHost = job.getProperty("aemCsHost", String.class);
        InputStream inputStream = job.getProperty("inputStream", InputStream.class);
        Map<String, Object> properties = job.getProperty("properties", Map.class);

        if (assetPath == null || mimeType == null || inputStream == null || bearerToken == null || aemCsHost == null) {
            LOG.error("Missing job property for asset upload");
            return JobResult.FAILED;
        }

        try  {
            String uploadedPath = assetUploadService.uploadAssetToCloud(
                    assetPath,
                    mimeType,
                    inputStream,
                    bearerToken,
                    aemCsHost,
                    properties
            );
            LOG.info(" %%%%%%%%%%% Asset uploaded to: {}", uploadedPath);
            return JobResult.OK;
        } catch (Exception e) {
            LOG.error("Error uploading asset from job", e);
            return JobResult.FAILED;
        }
    }
}