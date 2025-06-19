package com.ingredion.core.services.config.impl;

import com.ingredion.core.services.config.MapsAPIKeyConfig;
import org.apache.commons.lang3.StringUtils;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@Component(service = MapsAPIKeyConfig.class,
        configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = MapsAPIKeyConfigImpl.MapsAPIKeyConfig.class)
public class MapsAPIKeyConfigImpl implements MapsAPIKeyConfig {

    private String mapsApiKey = StringUtils.EMPTY;

    /**
     * Gets the Google Maps API Key.
     * @return Maps API key
     */
    @Override
    public String getMapsApiKey() {
        return this.mapsApiKey;
    }

    /**
     * The method used to activate the service or when modifications occur.
     * The method performs basic setup.
     *
     * @param mapsAPIKeyConfig the configuration to be used for the setup
     */
    @Activate
    @Modified
    private void activate(final MapsAPIKeyConfigImpl.MapsAPIKeyConfig mapsAPIKeyConfig) {
        this.mapsApiKey = mapsAPIKeyConfig.maps_api_key();
    }

    /**
     * This method is called when the service is deactivated.
     * Performs cleanup.
     */
    @Deactivate
    private void deactivate() {
        this.mapsApiKey = StringUtils.EMPTY;
    }

    @ObjectClassDefinition(name = "Ingredion - Google Maps API Key - Configuration",
            description = "Configuration for the Ingredion Google Maps API Key.")
    @interface MapsAPIKeyConfig {

        @AttributeDefinition(
                name = "Google Maps API Key",
                description = "Ingredion Google Maps API Key")
        String maps_api_key();
    }
}
