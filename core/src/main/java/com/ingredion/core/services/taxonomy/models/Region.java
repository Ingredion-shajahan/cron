package com.ingredion.core.services.taxonomy.models;

import com.day.cq.wcm.api.Page;

public class Region {
    private String path;
    private String name;
    private String title;

    // Full-args constructor (@TupleConstructor equivalent)
    public Region(String path, String name, String title) {
        this.path = path;
        this.name = name;
        this.title = title;
    }

    // Static factory method
    public static Region fromPage(Page page) {
        if (page == null) return null;
        return new Region(page.getPath(), page.getName(), page.getTitle());
    }

    // Getters and setters
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() {
        return "Region(" +
                "path=" + path + ", " +
                "name=" + name + ", " +
                "title=" + title +
                ")";
    }
}