package com.ingredion.core.schedulers;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "ImportSchedulerConfiguration OCD",
        description = "ImportSchedulerConfiguration OCD "
)

public @interface ImportSchedulerConfiguration {

    @AttributeDefinition(name = "Cron-job expression")
    String scheduler_expression() default "0 00 00 * * ?";

    @AttributeDefinition(name = "Import Enabled", description = "Enable import")
    String import_enabled() default "FALSE";

    @AttributeDefinition(name = "Import Technical Documents")
    boolean import_technical_documents() default false;

    @AttributeDefinition(name = "Import SDS")
    boolean import_sds() default false;

    @AttributeDefinition(name = "Import Force")
    boolean import_force() default false;

    @AttributeDefinition(name = "Replicate")
    boolean import_replicate() default false;
}