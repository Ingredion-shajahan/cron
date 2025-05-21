package com.ingredion.core.services.sharepoint.impl;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import static com.ingredion.core.services.sharepoint.impl.DefaultIngredionSharePointService.*;

@ObjectClassDefinition(
        name = "SharePoint Integration Configuration",
        description = "Configuration for SharePoint properties."
)
public @interface SharePointConfig {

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
            name = "Applications Title"
    )
    String sharepoint_title_applications() default DEFAULT_APPLICATIONS_TITLE;

    @AttributeDefinition(
            name = "Sub Applications Title"
    )
    String sharepoint_title_subapplications() default DEFAULT_SUBAPPLICATIONS_TITLE;

    @AttributeDefinition(
            name = "Attributes Title"
    )
    String sharepoint_title_attributes() default DEFAULT_ATTRIBUTES_TITLE;

    @AttributeDefinition(
            name = "Products Title"
    )
    String sharepoint_title_products() default DEFAULT_PRODUCTS_TITLE;

    @AttributeDefinition(
            name = "Technical Documents Title"
    )
    String sharepoint_title_technical_documents() default DEFAULT_TECHNICAL_DOCUMENTS_TITLE;

    @AttributeDefinition(
            name = "Document Types Title"
    )
    String sharepoint_title_document_types() default SELECT_FIELDS_DOCUMENT_TYPES;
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
}
