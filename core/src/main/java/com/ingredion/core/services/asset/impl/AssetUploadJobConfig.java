package com.ingredion.core.services.asset.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "Asset Upload Job Configuration",
        description = "Holds configuration for AEM as a Cloud Service host and bearer token"
)
public @interface AssetUploadJobConfig {

    @AttributeDefinition(
            name = "Bearer Token",
            description = "OAuth2 Bearer Token for AEM API calls"
    )
    String bearer_token();

    @AttributeDefinition(
            name = "AEM CS Host",
            description = "AEM as a Cloud Service Host, e.g. https://author-xxxx.adobeaemcloud.com"
    )
    String aem_cs_host();
}