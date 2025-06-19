package com.ingredion.core.services.config.impl;

import com.ingredion.core.services.config.AdobeLaunchCodeServiceKerrConfig;
import org.apache.commons.lang3.StringUtils;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@Component(service = AdobeLaunchCodeServiceKerrConfig.class,
        configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = AdobeLaunchCodeServiceKerrConfigImpl.AdobeLaunchCodeServiceKerrConfig.class)
public class AdobeLaunchCodeServiceKerrConfigImpl implements AdobeLaunchCodeServiceKerrConfig {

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
    private void activate(final AdobeLaunchCodeServiceKerrConfigImpl.AdobeLaunchCodeServiceKerrConfig adobeLaunchCodeConfig) {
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

    @ObjectClassDefinition(name = "Ingredion - Adobe Launch Code Service - Configuration for kerr",
            description = "Configuration for the Ingredion Adobe Launch Code Service for Kerr")
    @interface AdobeLaunchCodeServiceKerrConfig {

        @AttributeDefinition(
                name = "Adobe Launch Code URL",
                description = "The URL for the Adobe Launch Code Service")
        String adobe_launch_code_url();
    }
}
