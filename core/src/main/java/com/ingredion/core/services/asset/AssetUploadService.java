package com.ingredion.core.services.asset;

import java.util.Map;

public interface AssetUploadService {
    /**
     * Upload an asset to AEM as a Cloud Service.
     *
     * @param assetPath    full asset path in DAM (e.g. /content/dam/myfolder/myfile.pdf)
     * @param fileName     the name of the file to be uploaded
     * @param url          the URL from which to download the asset
     * @param sdsId        the SDS ID if applicable, can be null
     * @param importOption the import option (e.g. "technicalDocuments", "sds")
     * @param properties   additional properties to set on the asset
     * @return HTTP status code indicating success (200) or failure
     * @throws AssetUploadException if there is an error during the upload process
     */
    Integer uploadAssetToCloud(String assetPath, String fileName, String url, Integer sdsId, String importOption, Map<String, Object> properties) throws AssetUploadException;
}
