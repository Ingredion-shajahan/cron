package com.ingredion.core.bean;

import com.ingredion.core.services.sds.models.SdsLocale;

public class SdsDocumentView {

    SdsLocale locale;
    String size;
    String path;
    String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SdsLocale getLocale() {
        return locale;
    }
    public void setLocale(SdsLocale locale) {
        this.locale = locale;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getPath() {
        return path;
    }
    public void setPath(String path) {
        this.path = path;
    }




}
