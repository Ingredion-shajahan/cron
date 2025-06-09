package com.ingredion.core.services.replication.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

/**
 * OSGi configuration for the Ingredion Importer Replication Service.
 */
@ObjectClassDefinition(
        name = "Ingredion Importer Replication Service",
        description = "Service to replicate imported taxonomy items and assets"
)
public @interface ImporterReplicationServiceConfiguration {

    @AttributeDefinition(
            name = "Workflow Model ID",
            description = "Model ID for the activation request workflow."
    )
    String workflow_model_id() default "/var/workflow/models/request_for_activation";
}