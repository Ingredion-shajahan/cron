package com.ingredion.core.workflow;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.distribution.DistributionResponse;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.day.cq.dam.api.Asset;
import com.day.text.csv.Csv;

/**
 * Workflow process that handles the bulk activation of assets to a brand
 * portal.
 * This process reads a CSV file containing asset paths and publishes them to
 * the specified brand portal.
 * The assets are published in batches for efficiency.
 */
@Component(service = WorkflowProcess.class, property = {
        "process.label=Bulk Activation of Assets to Publish" })
public class BulkAssetActivation extends BaseArgumentsProcess {

    private static final Logger logger = LoggerFactory.getLogger(BulkAssetActivation.class);

    private static final String PUBLISH_AGENT = "publishAgent";
    private static final String CSV_COLUMN_ASSET_PATH = "assetPath";
    private static final String ASSET_RENDITION = "original";
    private static final String ENCODING = "UTF-8";
    private static final int BATCH_SIZE = 500;

    @Reference
    private ContentDistributionService contentDistributionService;

    /**
     * Executes the BrandPortal activation process. This method reads a CSV file
     * containing asset paths,
     * and then activates (publishes) the assets in batches to the brand portal.
     * 
     * @param item            The WorkItem representing the workflow instance.
     * @param workflowSession The session associated with the workflow.
     * @param args            Arguments passed to the workflow process.
     */
    @Override
    protected void execute(WorkItem item, WorkflowSession workflowSession, Map<String, String> args) {
    	logger.info("Inside execute method of process step");
        String assetInventoryPath = item.getContentPath();
        logger.info("Asset Inventory path: {}", assetInventoryPath);
        String publishAgent = args.get(PUBLISH_AGENT);
        logger.info("PUBLISH AGENT: {}",publishAgent);
        ResourceResolver resolver = workflowSession.adaptTo(ResourceResolver.class);
        Asset assetInventoryResource = getAssetInventoryResource(assetInventoryPath, resolver);
        logger.info("Asset Inventory after converting to DamAsset: {}",assetInventoryResource);
        if (assetInventoryResource == null) {
            return;
        }

        try (InputStream inputStream = assetInventoryResource.getRendition(ASSET_RENDITION).getBinary().getStream()) {
            logger.info("Inside try block of Rendion to get the Original");
        	List<String> assetList = new LinkedList<>();
            Iterator<String[]> rowIterator = new Csv().read(inputStream, ENCODING);
            
            while (rowIterator.hasNext()) {
                String[] row = rowIterator.next();
                if (row.length > 0) {
                    String assetPath = row[Integer.parseInt(args.get(CSV_COLUMN_ASSET_PATH))];
                    logger.info("Iterating each row of CSV for path",assetPath);
                    addAssetToList(assetPath, resolver, assetList);
                }

                if (assetList.size() >= BATCH_SIZE) {
                    distributeAssets(resolver, publishAgent, assetList);
                    assetList.clear();
                }
            }
            // Publish any remaining assets
            if (!assetList.isEmpty()) {
            	logger.info("Going Inside to Publish any remaining assets");
                distributeAssets(resolver, publishAgent, assetList);
            }
        } catch (IOException | RepositoryException e) {
            logger.error("Exception occurred during BrandPortal activation process", e);
        }
    }

    /**
     * Retrieves the asset inventory resource for the given asset inventory path.
     * 
     * @param assetInventoryPath The path to the asset inventory.
     * @param resolver           The resource resolver to access the repository.
     * @return The asset associated with the provided asset inventory path, or null
     *         if not found.
     */
    private Asset getAssetInventoryResource(String assetInventoryPath, ResourceResolver resolver) {
    	logger.info("Inside Asset Inventory Method");
        Resource assetInventoryResource = resolver.getResource(assetInventoryPath);
        if (assetInventoryResource == null) {
            logger.error("Asset Inventory Resource is null for path: {}", assetInventoryPath);
            return null;
        }
        return assetInventoryResource.adaptTo(Asset.class);
    }

    /**
     * Adds an asset path to the asset list if the asset is valid.
     * 
     * @param assetPath The asset path to be added.
     * @param resolver  The resource resolver to access the repository.
     * @param assetList The list to which the asset path will be added.
     */
    private void addAssetToList(String assetPath, ResourceResolver resolver, List<String> assetList) {
        if (StringUtils.isNotBlank(assetPath)) {
            Resource assetResource = resolver.getResource(assetPath);
            if (assetResource != null) {
                Asset asset = assetResource.adaptTo(Asset.class);
                if (asset != null) {
                    assetList.add(asset.getPath());
                } else {
                    logger.error("Asset is null for path: {}", assetPath);
                }
            } else {
                logger.error("Asset Resource is null for path: {}", assetPath);
            }
        }
    }

    /**
     * Publishes the assets in the list to the brand portal using the specified
     * publish agent.
     * 
     * @param resolver     The resource resolver to access the repository.
     * @param publishAgent The publish agent used to distribute the assets.
     * @param assetList    The list of asset paths to be published.
     */
    private void distributeAssets(ResourceResolver resolver, String publishAgent, List<String> assetList) {
       contentDistributionService.publishContent(
                resolver, true, publishAgent, assetList.toArray(new String[0]));

    }
}
