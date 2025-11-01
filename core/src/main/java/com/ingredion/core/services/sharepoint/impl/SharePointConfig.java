package com.ingredion.core.services.sharepoint.impl;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import static com.ingredion.core.services.constants.IngredionImporterConstants.DEFAULT_REGION_TITLE;
import static com.ingredion.core.services.constants.IngredionImporterConstants.DEFAULT_REGION_NAME;
import static com.ingredion.core.services.sharepoint.impl.DefaultIngredionSharePointService.*;
@ObjectClassDefinition(
        name = "SharePoint Integration Configuration",
        description = "Configuration for SharePoint properties."
)
public @interface SharePointConfig {

    @AttributeDefinition(
            name = "Region Title",
            description = "The region name."
    )
    String region_title() default DEFAULT_REGION_TITLE;
    @AttributeDefinition(
            name = "Region name",
            description = "The region name."
    )
    String region_name() default DEFAULT_REGION_NAME;


    @AttributeDefinition(
            name = "SharePoint URL",
            description = "The base URL for the SharePoint instance."
    )
    String sharepoint_url() default DEFAULT_SHAREPOINT_URL;

    @AttributeDefinition(
            name = "Max Results",
            description = "Maximum number of results to return from SharePoint."
    )
    int sharepoint_max_results() default DEFAULT_SHAREPOINT_MAX_RESULTS;

    @AttributeDefinition(
            name = "Applications Title",
            description = "The title to display for Applications within SharePoint results."
    )
    String sharepoint_title_applications() default DEFAULT_APPLICATIONS_TITLE;

    @AttributeDefinition(
            name = "Sub Applications Title",
            description = "The title to display for Sub Applications within SharePoint results."
    )
    String sharepoint_title_subapplications() default DEFAULT_SUBAPPLICATIONS_TITLE;

    @AttributeDefinition(
            name = "Attributes Title",
            description = "The title to display for Attributes within SharePoint results."
    )
    String sharepoint_title_attributes() default DEFAULT_ATTRIBUTES_TITLE;

    @AttributeDefinition(
            name = "Products Title",
            description = "The title to display for Products within SharePoint results."
    )
    String sharepoint_title_products() default DEFAULT_PRODUCTS_TITLE;

    @AttributeDefinition(
            name = "Technical Documents Title",
            description = "The title to display for Technical Documents within SharePoint results."
    )
    String sharepoint_title_technical_documents() default DEFAULT_TECHNICAL_DOCUMENTS_TITLE;

    @AttributeDefinition(
            name = "Document Types Title",
            description = "The title to display for Document Types within SharePoint results."
    )
    String sharepoint_title_document_types() default DEFAULT_DOCUMENT_TYPES_TITLE;

    @AttributeDefinition(
            name = "Connect Timeout",
            description = "The timeout value (in milliseconds) for establishing a connection."
    )
    int connectTimeout() default DEFAULT_TIMEOUT;

    @AttributeDefinition(
            name = "Socket Timeout",
            description = "The timeout value (in milliseconds) for waiting for data."
    )
    int socketTimeout() default DEFAULT_TIMEOUT;

    @AttributeDefinition(
            name = "SharePoint Domain",
            description = "The SharePoint domain."
    )
    String domain() default DEFAULT_SHAREPOINT_DOMAIN;

    @AttributeDefinition(
            name = "SharePoint Username",
            description = "The username used for SharePoint authentication."
    )
    String username() default DEFAULT_SHAREPOINT_USERNAME;

    @AttributeDefinition(
            name = "SharePoint Password",
            description = "The password used for SharePoint authentication."
    )
    String password() default DEFAULT_SHAREPOINT_PASSWORD;
    
    
    @AttributeDefinition(
            name = "SharePoint ClientID",
            description = "The clientID used for SharePoint authentication."
    )
    String clientID() default "";
    
    @AttributeDefinition(
            name = "SharePoint secretkey",
            description = "The Secret key used for SharePoint authentication."
    )
    String secretKey() default "";
    
    @AttributeDefinition(
            name = "SharePoint endpoint",
            description = "The endpoint used for SharePoint authentication."
    )
    String endPoint() default "";
    
    @AttributeDefinition(
            name = "SharePoint resource",
            description = "The Resource used for SharePoint authentication."
    )
    String resource() default "";
    
}