package com.ingredion.core.services.asset;

import com.day.cq.dam.api.Asset;
import com.ingredion.core.services.taxonomy.models.Product;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SdsAsset;
import com.ingredion.core.services.taxonomy.models.TechnicalDocumentAsset;
import org.apache.sling.api.resource.Resource;

import java.util.List;
import java.util.Map;


public interface IngredionAssetManager {
    public abstract Resource getAssetFolder(String parentPath, String name);

    public abstract Resource getAssetFolder(String parentPath, Region region);

    public abstract List<Resource> findAllAssetFolders(String parentPath);

    public abstract List<Resource> findAllAssets(String parentPath);

    public abstract Asset createOrUpdateAsset(Resource assetFolder, String fileName, String url, Map<String, Object> properties, Integer sdsId, String importOption);

    public abstract List<TechnicalDocumentAsset> getTechnicalDocumentAssets(Region region);

    public abstract List<TechnicalDocumentAsset> getTechnicalDocumentAssets(Region region, Integer productId);
    public abstract Map<Integer, TechnicalDocumentAsset> getTechnicalDocumentAssetsCon(Region region);
    public abstract List<Asset> getTechnicalDocuments(Region region, Integer productId, List<String> assetIds);

    public abstract Long getTechnicalDocuments(Region region, Integer productId);

    public abstract List<SdsAsset> getSdsAssets();

    public abstract Long getSdsAssetList(String productNumber);

    public abstract List<SdsAsset> getSdsAssets(String productNumber);
    public abstract List<Asset> getSdsAssetList(String productNumber, List<String> assetIds);


    public abstract void deleteAsset(Resource assetResource);

    /**
     * Persist all changes.
     */
    public abstract void commit();

    /**
     * Revert all pending changes.
     */
    public abstract void revert();

	boolean deleteAssetPublish(Resource assetResource);
	
}
