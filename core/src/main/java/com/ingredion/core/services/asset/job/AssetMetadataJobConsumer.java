package com.ingredion.core.services.asset.job;

import com.day.cq.dam.api.Asset;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.apache.sling.event.jobs.Job;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.Session;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=" + AssetMetadataJobConsumer.TOPIC
        }
)
public class AssetMetadataJobConsumer implements JobConsumer {
    private static final Logger log = LoggerFactory.getLogger(AssetMetadataJobConsumer.class);
    public static final String TOPIC = "com/ingredion/update-metadata";

    @Reference
    private ResourceResolverFactory resolverFactory;
    
    private String spname=null;

    @Override
    public JobResult process(Job job) {
        log.info("AssetMetadataJobConsumer process");
        Map<String, Object> metadata = (Map<String, Object>) job.getProperty("metadata");
        String assetPath = (String) job.getProperty("assetPath");
        spname = (String) job.getProperty("spname");
        log.info("spname in AssetMetadataJobConsumer {}",spname);
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "assetManager");
        log.info("The spname is {} and the assetpath is {}",spname,assetPath);
        if (assetPath == null || metadata == null ) {
            log.error("Missing job property for metadata update");
            return JobResult.FAILED;
        }
        try (ResourceResolver resourceResolver = resolverFactory.getServiceResourceResolver(authInfo)) {
            Resource assetResource = resourceResolver.getResource(assetPath);
            if (assetResource == null) {
                log.error("Asset resource not found at path: {}", assetPath);
                return JobResult.FAILED;
            }
            log.info("AssetMetadataJobConsumer set properties");
            setMetaDataProperties(metadata, assetPath, resourceResolver);
            return JobResult.OK;
        } catch (Exception e) {
            log.error("Error processing asset metadata job", e);
            return JobResult.FAILED;
        }
    }

    private void setMetaDataProperties(Map<String, Object> properties, String assetPath, ResourceResolver resourceResolver) {

        try {
            log.info("setMetaDataProperties -Asset path {}", assetPath, spname);
            Resource assetResource = resourceResolver.getResource(assetPath);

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
                        log.info("property {} set to field {} ", key, value);
                    } else if (value instanceof Boolean) {
                        metadataNode.setProperty(key, (Boolean) value);
                        log.info("property {} set to field {} ", key, value);
                    } else if (value instanceof Calendar) {
                        metadataNode.setProperty(key, (Calendar) value);
                        log.info("property {} set to field {} ", key, value);
                    } else {
                        metadataNode.setProperty(key, value.toString());
                        log.info("property {} set to field {} ", key, value);
                    }
                }
                log.info("AssetMetadataJobConsumer check for sp name {}",spname);
                if (spname != null) {
                	log.info("To set the name of the node ");
	                Session session = assetNode.getSession();
	                String newPath = assetNode.getParent().getPath() + "/"+spname;
	                log.info("To set the name of the node to {} from {} ", assetPath, newPath);
	                session.move(assetPath, newPath);
	                log.info("moved");
	                session.save();
	                log.info("saved");
                }
                
                resourceResolver.commit();
            } else {
                throw new IllegalArgumentException("Metadata node not found for asset: " + assetPath);
            }
        } catch (Exception e) {
            log.error("Failed to update asset metadata", e);
            throw new IllegalArgumentException("Failed to create or update asset", e);
        }
    }
}
