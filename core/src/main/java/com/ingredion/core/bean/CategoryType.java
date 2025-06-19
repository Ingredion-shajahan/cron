package com.ingredion.core.bean;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CategoryType {

    public CategoryType(int key, String label) {
        this.key = key;
        this.label = label;
        this.value = label;
        try {
            this.value = URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            // Do nothing; not required.
        }
    }

    public CategoryType(int key, String label, List<CategoryType> children) {
        this.key = key;
        this.label = label;
        this.value = label;
        try {
            this.value = URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            // Do nothing; not required.
        }
        this.children = children;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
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

    public List<CategoryType> getChildren() {
        return children;
    }

    public void setChildren(List<CategoryType> children) {
        this.children = children;
    }

    int key;
    String label;
    String value;
    List<CategoryType> children;
}
