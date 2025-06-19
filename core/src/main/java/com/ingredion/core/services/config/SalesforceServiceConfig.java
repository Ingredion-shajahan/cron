package com.ingredion.core.services.config;

public interface SalesforceServiceConfig {

    /**
     * Gets the Checkout Url for US and Canada orders
     * @return US/Canada Checkout URL
     */
    public String getUsCanCheckOutUrl();

    /**
     * Gets the Checkout Url for Mexico orders
     * @return Mexico Checkout URL
     */
    public String getMexCheckoutUrl();

    /**
     * Gets the oID used in Salesforce Forms
     * @return oID
     */
    public String getoID();
}
