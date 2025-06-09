package com.ingredion.core.services.taxonomy.models;

import java.util.Calendar;

public class Application extends AbstractListItem {
    private String title;

    public Application() {
    }
    public Application(Integer id, String title, Calendar modified) {
        setId(id);
        setTitle(title);
        setModified(modified);
    }
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "Application{" +
                "title='" + title + '\'' +
                '}';
    }
}
