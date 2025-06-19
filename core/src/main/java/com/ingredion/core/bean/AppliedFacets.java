package com.ingredion.core.bean;

public class AppliedFacets {
    String label;
    String value;
    String group;
    long count;

    public AppliedFacets(String label, String value, long count, String group) {
        this.label = label;
        this.value = value;
        this.count = count;
        this.group= group;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

}
