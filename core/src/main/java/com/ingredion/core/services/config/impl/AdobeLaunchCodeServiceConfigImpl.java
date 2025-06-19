package com.ingredion.core.services.config.impl;

import com.ingredion.core.services.config.AdobeLaunchCodeServiceConfig;
import org.apache.commons.lang3.StringUtils;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@Component(service = AdobeLaunchCodeServiceConfig.class,
        configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = AdobeLaunchCodeServiceConfigImpl.AdobeLaunchCodeServiceConfig.class)
public class AdobeLaunchCodeServiceConfigImpl implements AdobeLaunchCodeServiceConfig {

    private String adobeLaunchCodeUrl = StringUtils.EMPTY;

    /**
     * Gets the Adobe Launch Code Url
     * @return Adobe Launch Code Url
     */
    @Override
    public String getAdobeLaunchCodeUrl() {
        return this.adobeLaunchCodeUrl;
    }

    /**
     * The method used to activate the service or when modifications occur.
     * The method performs basic setup.
     *
     * @param adobeLaunchCodeConfig the configuration to be used for the setup
     */
    @Activate
    @Modified
    private void activate(final AdobeLaunchCodeServiceConfigImpl.AdobeLaunchCodeServiceConfig adobeLaunchCodeConfig) {
        this.adobeLaunchCodeUrl = adobeLaunchCodeConfig.adobe_launch_code_url();
    }

    /**
     * This method is called when the service is deactivated.
     * Performs cleanup.
     */
    @Deactivate
    private void deactivate() {
        this.adobeLaunchCodeUrl = StringUtils.EMPTY;
    }

    @ObjectClassDefinition(name = "Ingredion - Adobe Launch Code Service - Configuration",
            description = "Configuration for the Ingredion Adobe Launch Code Service.")
    @interface AdobeLaunchCodeServiceConfig {

        @AttributeDefinition(
                name = "Adobe Launch Code URL",
                description = "The URL for the Adobe Launch Code Service")
        String adobe_launch_code_url();
    }
}
