package com.ingredion.core.services.taxonomy.models;

import java.util.Calendar;

/**
 * Common properties for SharePoint list items.
 */
public interface ListItem  {
    public abstract Integer getId();

    public abstract String getTitle();

    public abstract Calendar getModified();
}
