package com.ingredion.core.services.sds.services.impl;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import static com.ingredion.core.services.sds.services.impl.DefaultSdsDatabaseService.DEFAULT_DATASOURCE_NAME;

@ObjectClassDefinition(name = "SDS Database Service Configuration")

public @interface SdsDatabaseConfiguration {
    @AttributeDefinition(name = "Datasource Name", description = "The name of the JDBC datasource defined in AEM OSGi config")
    String datasource_name() default DEFAULT_DATASOURCE_NAME;
}

