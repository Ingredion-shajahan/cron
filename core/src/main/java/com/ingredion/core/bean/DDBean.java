/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ingredion.core.bean;

import com.day.cq.tagging.Tag;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Sarah
 */
public class DDBean {
    private final Logger log = LoggerFactory.getLogger(DDBean.class);

    private String id;
    private String title;
    private List<DDBean> children;


    public DDBean(String id, String title, List<DDBean> children) {
        this.id = id;
        this.title = title;
        this.children = children;
    }

    public DDBean(Tag tag) {
        this.id = tag.getName();
        this.title = tag.getTitle();
        this.children = new ArrayList<>();
        Iterator<Tag> childTags = tag.listChildren();
        while(childTags.hasNext()) {
            Tag child = childTags.next();
            if (child != null) {
                DDBean newChild = new DDBean(child);
                this.children.add(newChild);
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<DDBean> getChildren() {
        return children;
    }

    public JSONObject toJSON(String childArrayName) {
        if (childArrayName == null) {
            childArrayName = "children";
        }

        JSONObject tagObj = new JSONObject();
        try {
            String tagTitle = title.replace("   ", " / ");
            tagObj.putOpt("id", id);
            tagObj.putOpt("name", tagTitle);

            JSONArray childArray = new JSONArray();
            if (this.children != null && this.children.size() > 0) {
                for (DDBean child: this.children) {
                    childArray.put(child.toJSON(childArrayName));
                }
                if (childArray.length() > 0) {
                    tagObj.putOpt(childArrayName, childArray);
                }
            }
        } catch (JSONException ex) {
            log.warn(ex.getMessage());
        }
        return tagObj;
    }
}