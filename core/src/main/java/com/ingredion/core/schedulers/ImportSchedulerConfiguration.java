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
    String import_enabled() default "TRUE";

    @AttributeDefinition(name = "Import Technical Documents")
    String import_technical_documents() default "TRUE";

    @AttributeDefinition(name = "Import SDS")
    String import_sds() default "TRUE";

    @AttributeDefinition(name = "Import Force")
    String import_force() default "FALSE";

    @AttributeDefinition(name = "Replicate")
    String import_replicate() default "TRUE";

    @AttributeDefinition(name = "Product")
    String import_products() default "TRUE";
}