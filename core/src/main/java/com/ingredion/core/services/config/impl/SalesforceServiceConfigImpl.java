package com.ingredion.core.services.config.impl;

import com.ingredion.core.services.config.SalesforceServiceConfig;
import org.apache.commons.lang3.StringUtils;
import org.osgi.service.component.annotations.*;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = SalesforceServiceConfig.class,
        configurationPolicy = ConfigurationPolicy.REQUIRE)
@Designate(ocd = SalesforceServiceConfigImpl.SalesforceServiceConfig.class)
public class SalesforceServiceConfigImpl implements SalesforceServiceConfig {
    private static final Logger log = LoggerFactory.getLogger(SalesforceServiceConfigImpl.class);

    private String usCanCheckoutUrl = StringUtils.EMPTY;
    private String mexCheckoutUrl = StringUtils.EMPTY;
    private String oID = StringUtils.EMPTY;

    /**
     * Gets the Checkout Url for US and Canada orders
     * @return US/Canada Checkout URL
     */
    @Override
    public String getUsCanCheckOutUrl() {
        return this.usCanCheckoutUrl;
    }

    /**
     * Gets the Checkout Url for Mexico orders
     * @return Mexico Checkout URL
     */
    @Override
    public String getMexCheckoutUrl() {
        return this.mexCheckoutUrl;
    }

    /**
     * Gets the OID used in Salesforce Forms
     * @return oID
     */
    @Override
    public String getoID() {
    return this.oID;
    }

    /**
     * The method used to activate the service or when modifications occur.
     * The method performs basic setup.
     *
     * @param salesforceServiceConfig the configuration to be used for the setup
     */
    @Activate
    @Modified
    private void activate(final SalesforceServiceConfigImpl.SalesforceServiceConfig salesforceServiceConfig) {
        this.usCanCheckoutUrl = salesforceServiceConfig.us_can_checkout_url();
        this.mexCheckoutUrl = salesforceServiceConfig.mex_checkout_url();
        this.oID = salesforceServiceConfig.oID();
    }

    /**
     * This method is called when the service is deactivated.
     * Performs cleanup.
     */
    @Deactivate
    private void deactivate() {
        this.usCanCheckoutUrl = StringUtils.EMPTY;
        this.mexCheckoutUrl = StringUtils.EMPTY;
        this.oID = StringUtils.EMPTY;
    }

    @ObjectClassDefinition(name = "Ingredion - Salesforce Connector - Configuration",
            description = "Configuration for the Ingredion Salesforce Connector Service.")
    @interface SalesforceServiceConfig {

        @AttributeDefinition(
                name = "US/Canada Checkout URL",
                description = "Pardot Checkout Url for US and Canada sample orders")
        String us_can_checkout_url();

        @AttributeDefinition(
                name = "Mexico Checkout URL",
                description = "Pardot Checkout Url for Mexico sample orders")
        String mex_checkout_url();

        @AttributeDefinition(
                name = "oID",
                description = "This ID is used in the Salesforce forms.  This is used in the WebToLead forms.")
        String oID();
    }


}
