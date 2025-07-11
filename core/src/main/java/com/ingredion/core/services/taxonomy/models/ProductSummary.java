package com.ingredion.core.services.taxonomy.models;

import org.apache.commons.lang3.StringUtils;

public class ProductSummary {
    private Integer id;
    private String name;
    private String cfName;
    private String cfPath;

    public ProductSummary() {
        super();
    }

    public ProductSummary(Integer id, String name, String cfName, String cfPath) {
        super();
        this.id = id;
        this.name = name;
        this.cfName = cfName;
        this.cfPath = cfPath;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCfName() { return cfName; }
    public void setCfName(String cfName) { this.cfName = cfName; }
    public String getCfPath() { return cfPath; }
    public void setCfPath(String cfPath) { this.cfPath = cfPath; }

    public String getProductNumber() {
        return StringUtils.substringAfter(getName(), " - ");
    }

    @Override
    public String toString() {
        return "ProductSummary{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", cfName='" + cfName + '\'' +
                ", cfPath='" + cfPath + '\'' +
                '}';
    }
}