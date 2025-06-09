package com.ingredion.core.services.taxonomy.models;

import java.util.Calendar;

/**
 * Base class for SharePoint list items.
 */
public abstract class AbstractListItem implements ListItem {
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Calendar getModified() {
        return modified;
    }

    public void setModified(Calendar modified) {
        this.modified = modified;
    }

    private Integer id;
    private String title;
    private Calendar modified;
}
