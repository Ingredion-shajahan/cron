package com.ingredion.core.models.basePageProperties.impl;

import com.day.cq.wcm.api.Page;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.ValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductProps {
    private static final Logger log = LoggerFactory.getLogger(ProductProps.class);

    // Analytics Values
    private String application = StringUtils.EMPTY;
    private String subApplication = StringUtils.EMPTY;
    private String productType = StringUtils.EMPTY;

    public ProductProps(Page page) {
        ValueMap vm = page.getContentResource().getValueMap();

        this.application = convertToCSV(vm.get("ingredion:applicationIds", String[].class));
        this.subApplication = convertToCSV(vm.get("ingredion:subApplicationIds", String[].class));
        this.productType = convertToCSV(vm.get("ingredion:productType", String[].class));
    }

    /**
     * Takes a string array and converts it to a comma separated list
     *
     * @param arr
     * @return String
     */
    public String convertToCSV(String[] arr) {
        String str = StringUtils.EMPTY;
        if (arr != null) {
            for (int i = 0; i < arr.length; i++) {
                if (i == arr.length - 1) {
                    str = str + arr[i];
                } else {
                    str = str + arr[i] + ", ";
                }
            }
        }
        return str;
    }

    public String getApplication() {
        return application;
    }

    public String getSubApplication() {
        return subApplication;
    }

    public String getProductType() {
        return productType;
    }
}
