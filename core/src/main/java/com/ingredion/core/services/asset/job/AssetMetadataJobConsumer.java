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

    @Override
    public JobResult process(Job job) {
        log.info("AssetMetadataJobConsumer process");
        Map<String, Object> metadata = (Map<String, Object>) job.getProperty("metadata");
        String assetPath = (String) job.getProperty("assetPath");
        String spname = (String) job.getProperty("spname");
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
            setMetaDataProperties(metadata, assetPath, resourceResolver, spname);
            return JobResult.OK;
        } catch (Exception e) {
            log.error("Error processing asset metadata job", e);
            return JobResult.FAILED;
        }
    }

    private void setMetaDataProperties(Map<String, Object> properties, String assetPath, ResourceResolver resourceResolver, String spname) {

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
<<<<<<< HEAD
                    log.info("Renaming asset to {}", spname);
                    try {
                        // Commit properties first
                        resourceResolver.commit();
                        
                        // Refresh resource reference after commit
                        resourceResolver.refresh();
                        Resource refreshedAssetResource = resourceResolver.getResource(assetPath);
                        
                        if (refreshedAssetResource != null) {
                            String newPath = refreshedAssetResource.getParent().getPath() + "/" + spname;
                            log.info("Moving from {} to {}", assetPath, newPath);
                            resourceResolver.move(assetPath, newPath);
                            resourceResolver.commit();
                            log.info("Asset renamed successfully");
                        } else {
                            log.error("Could not find asset after refresh at path: {}", assetPath);
                        }
                    } catch (Exception renameException) {
                        log.error("Failed to rename asset from {} ", assetPath, renameException);
                        throw renameException;
                    }
                } else {
                    // Commit properties if no rename
                    resourceResolver.commit();
=======
                	log.info("To set the name of the node ");
	                Session session = assetNode.getSession();
	                String newPath = assetNode.getParent().getPath() + "/"+spname;
	                log.info("To set the name of the node to {} from {} ", assetPath, newPath);
	                session.move(assetPath, newPath);
	                log.info("moved");
	                session.save();
	                log.info("saved");
>>>>>>> parent of 9fe9ade (renaming using the resource resolver)
                }
            } else {
                throw new IllegalArgumentException("Metadata node not found for asset: " + assetPath);
            }
        } catch (Exception e) {
            log.error("Failed to update asset metadata", e);
            throw new IllegalArgumentException("Failed to create or update asset", e);
        }
    }
}
