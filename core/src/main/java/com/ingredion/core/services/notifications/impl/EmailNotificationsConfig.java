package com.ingredion.core.services.notifications.impl;
import static com.ingredion.core.services.notifications.impl.EmailNotificationService.DEFAULT_EMAIL_FROM;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
/**
 * Configuration for the email notification service.
 */
@ObjectClassDefinition(
        name = "Ingredion Importer Email Notification Service",
        description = "Configuration for the Ingredion Importer Email Notification Service"
)
public @interface EmailNotificationsConfig {

    @AttributeDefinition(
            name = "Email Notifications Enabled?",
            description = "Check to enable importer email notifications."
    )
    boolean email_enabled() default false;

    @AttributeDefinition(
            name = "Email From Address",
            description = "Email from address for notifications."
    )
    String email_from() default DEFAULT_EMAIL_FROM;

    @AttributeDefinition(
            name = "Email Recipients",
            description = "Email addresses to receive notifications.",
            cardinality = 25
    )
    String[] email_recipients() default {};
}