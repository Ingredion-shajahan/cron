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
        immediate = true,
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
        String fileName = job.getProperty("fileName", String.class);
        String importOption = job.getProperty("importOption", String.class);
        Integer sdsId = job.getProperty("id", Integer.class);
        String url = job.getProperty("url", String.class);
        Map<String, Object> properties = job.getProperty("properties", Map.class);

        if (assetPath == null || fileName == null || url == null) {
            LOG.error("Missing job property for asset upload");
            return JobResult.FAILED;
        }

        try  {
            String uploadedPath = assetUploadService.uploadAssetToCloud(
                    assetPath,
                    fileName,
                    url,
                    sdsId,
                    importOption,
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