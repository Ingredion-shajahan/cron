package com.ingredion.core.services.asset.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "Asset Upload Job Configuration",
        description = "Holds configuration for AEM as a Cloud Service host and bearer token"
)
public @interface AssetUploadJobConfig {

    @AttributeDefinition(
            name = "IMS Endpoint",
            description = "IMS Endpoint"
    )
    String ims_endpoint();

    @AttributeDefinition(
            name = "Tech Account ID",
            description = "Tech Account ID"
    )
    String tech_account_id();

    @AttributeDefinition(
            name = "metascopes",
            description = "metascopes"
    )
    String metascopes();

    @AttributeDefinition(
            name = "IMS org ID",
            description = "IMS org ID"
    )
    String org_id();

    @AttributeDefinition(
            name = "client Secret",
            description = "client Secret"
    )
    String client_secret();

    @AttributeDefinition(
            name = "client Id",
            description = "client Id"
    )
    String client_id();

    @AttributeDefinition(
            name = "private Key",
            description = "private Key"
    )
    String private_key();

    @AttributeDefinition(
            name = "AEM CS Host",
            description = "AEM as a Cloud Service Host, e.g. https://author-xxxx.adobeaemcloud.com"
    )
    String aem_cs_host();

    @AttributeDefinition(
            name = "JWT Token Expiration in hours",
            description = "JWT Token Expiration in hours"
    )
    int expiration_hrs();
}