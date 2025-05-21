package com.ingredion.core.services.taxonomy.models;
import com.day.cq.commons.jcr.JcrConstants;
import com.ingredion.core.services.constants.IngredionImporterConstants;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceUtil;
import org.apache.sling.api.resource.ValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.Property;
import java.util.Calendar;

public class TaxonomyItem implements ListItem {

    private static final Logger LOG = LoggerFactory.getLogger(TaxonomyItem.class);

    private final Node node;

    public TaxonomyItem(Node node) {
        this.node = node;
    }

    public ValueMap getProperties(ResourceResolver resourceResolver) {
        try {
            Resource jcrdataResource = resourceResolver.getResource(node.getPath());
            if (jcrdataResource != null) {
                return ResourceUtil.getValueMap(jcrdataResource);
            }
        } catch (Exception e) {
            LOG.error("Error getting properties for node at path {}: {}", safeNodePath(), e.getMessage(), e);
        }
        return null;
    }

    public String getPath() {
        try {
            return node.getPath();
        } catch (Exception e) {
            LOG.error("Error getting path for node: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Integer getId() {
        try {
            return Integer.valueOf(node.getName());
        } catch (Exception e) {
            LOG.error("Error getting ID from node name at path {}: {}", safeNodePath(), e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String getTitle() {
        try {
            if (node.hasProperty(JcrConstants.JCR_TITLE)) {
                Property prop = node.getProperty(JcrConstants.JCR_TITLE);
                return prop.getValue().getString();
            }
        } catch (Exception e) {
            LOG.error("Error getting title property for node at path {}: {}", safeNodePath(), e.getMessage(), e);
        }
        return "";
    }

    @Override
    public Calendar getModified() {
        try {
            if (node.hasProperty(IngredionImporterConstants.PROPERTY_LAST_MODIFIED)) {
                Property prop = node.getProperty(IngredionImporterConstants.PROPERTY_LAST_MODIFIED);
                return prop.getValue().getDate();
            }
        } catch (Exception e) {
            LOG.error("Error getting modified date for node at path {}: {}", safeNodePath(), e.getMessage(), e);
        }
        return null;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() +
                "{path=" + getPath() +
                ", title=" + getTitle() +
                "}";
    }

    private String safeNodePath() {
        try {
            return node.getPath();
        } catch (Exception e) {
            return "[unknown]";
        }
    }
}