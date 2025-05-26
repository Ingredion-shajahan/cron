package com.ingredion.core.services.asset;

import java.io.InputStream;
import java.util.Map;

public interface AssetUploadService {
    /**
     * Upload an asset to AEM as a Cloud Service.
     *
     * @param assetPath   full asset path in DAM (e.g. /content/dam/myfolder/myfile.pdf)
     * @param fileName    the MIME type of the asset
     * @param inputStream input stream of the asset binary (will be closed by method)
     * @param properties
     * @return actual AEM path of the uploaded asset (may include complete response)
     * @throws Exception on upload failure
     */
    String uploadAssetToCloud(String assetPath, String fileName, String  url,Integer sdsId,String ImportOption, Map<String, Object> properties) throws Exception;
}
