package com.ingredion.core.services.asset.job;

import com.ingredion.core.services.asset.AssetUploadException;
import com.ingredion.core.services.asset.AssetUploadService;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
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
    public static final String TOPIC = "com/ingredion/update-metadata";

    @Reference
    private JobManager jobManager;

    @Override
    public JobResult process(Job job) {
        LOG.info(" Asset UploadJobConsumer process ");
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
            Integer uploadStatus = assetUploadService.uploadAssetToCloud(
                    assetPath,
                    fileName,
                    url,
                    sdsId,
                    importOption,
                    properties
            );
            LOG.info("Asset upload status: {}", uploadStatus);
            if (uploadStatus != 200) {
                LOG.error("Asset upload failed with status: {}", uploadStatus);
                return JobResult.FAILED;
            }else{
                Map<String, Object> jobProps = new HashMap<>();
                jobProps.put("assetPath", assetPath);
                jobProps.put("metadata", properties);
                
                int lastSlashIndex = url.lastIndexOf("/");
                String spname = url.substring(lastSlashIndex + 1);
                if (!spname.equals(fileName)) {
                	LOG.info("spname is : {}",spname);
                	jobProps.put("spname", spname);
				}else {
					LOG.info("spname is null");
					jobProps.put("spname", null);
				}
                LOG.error("Adding update metadata to queue");

                jobManager.addJob(TOPIC, jobProps);
            }
            return JobResult.OK;
        } catch (AssetUploadException e) {
            LOG.error("Asset upload exception from job", e);
            return JobResult.FAILED;
        } catch (IllegalArgumentException e) {
            LOG.error("Invalid argument error uploading asset from job", e);
            return JobResult.FAILED;
        } catch (RuntimeException e) {
            LOG.error("Runtime error uploading asset from job", e);
            return JobResult.FAILED;
        } catch (Exception e) {
            LOG.error("Unexpected error uploading asset from job", e);
            return JobResult.FAILED;
        }
    }
}
