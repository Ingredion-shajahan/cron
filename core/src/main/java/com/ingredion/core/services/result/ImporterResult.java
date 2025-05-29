package com.ingredion.core.services.result;
import com.day.cq.wcm.api.Page;
import com.ingredion.core.services.enums.ImportStatus;
//import com.ingredion.core.r2.importer.taxonomy.models.TaxonomyItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class ImporterResult {
    private static final Logger LOG = LoggerFactory.getLogger(ImporterResult.class);

    private final String path;
    private final String title;
    private final ImportStatus status;

    public ImporterResult(String path, String title, ImportStatus status) {
        this.path = path;
        this.title = title;
        this.status = status;
    }

    public static ImporterResult fromPage(Page page, ImportStatus status) {
        try {
            String path = (page != null) ? page.getPath() : null;
            String title = (page != null) ? page.getTitle() : null;
            return new ImporterResult(path, title, status);
        } catch (NullPointerException e) {
            LOG.error("Null pointer exception in ImporterResult.fromPage: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (IllegalArgumentException e) {
            LOG.error("Illegal argument exception in ImporterResult.fromPage: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (RuntimeException e) {
            LOG.error("Runtime exception in ImporterResult.fromPage: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (Exception e) {
            LOG.error("Exception in ImporterResult.fromPage: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        }
    }

   /* public static ImporterResult fromTaxonomyItem(TaxonomyItem taxonomyItem, ImportStatus status) {
        try {
            String path = (taxonomyItem != null) ? taxonomyItem.getPath() : null;
            String title = (taxonomyItem != null) ? taxonomyItem.getTitle() : null;
            return new ImporterResult(path, title, status);
        } catch (NullPointerException e) {
            LOG.error("Null pointer exception in ImporterResult.fromTaxonomyItem: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (IllegalArgumentException e) {
            LOG.error("Illegal argument exception in ImporterResult.fromTaxonomyItem: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (RuntimeException e) {
            LOG.error("Runtime exception in ImporterResult.fromTaxonomyItem: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        } catch (Exception e) {
            LOG.error("Exception in ImporterResult.fromTaxonomyItem: {}", e.getMessage(), e);
            return new ImporterResult(null, null, status);
        }
    }*/

    public static ImporterResult fromMap(Map<String, String> map) {
        try {
            String path = map != null ? map.getOrDefault("path", null) : null;
            String title = map != null ? map.getOrDefault("title", null) : null;
            ImportStatus status = null;
            if (map != null && map.containsKey("status")) {
                try {
                    status = ImportStatus.valueOf(map.get("status"));
                } catch (Exception e) {
                    LOG.error("Invalid ImportStatus value [{}] in fromMap: {}", map.get("status"), e.getMessage(), e);
                }
            }
            return new ImporterResult(path, title, status);
        } catch (NullPointerException e) {
            LOG.error("Null pointer exception in ImporterResult.fromMap: {}", e.getMessage(), e);
            return new ImporterResult(null, null, null);
        } catch (IllegalArgumentException e) {
            LOG.error("Illegal argument exception in ImporterResult.fromMap: {}", e.getMessage(), e);
            return new ImporterResult(null, null, null);
        } catch (RuntimeException e) {
            LOG.error("Runtime exception in ImporterResult.fromMap: {}", e.getMessage(), e);
            return new ImporterResult(null, null, null);
        } catch (Exception e) {
            LOG.error("Exception in ImporterResult.fromMap: {}", e.getMessage(), e);
            return new ImporterResult(null, null, null);
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> resultMap = new HashMap<>();
        if (path != null) resultMap.put("path", path);
        if (title != null) resultMap.put("title", title);
        if (status != null) resultMap.put("status", status.name());
        return Collections.unmodifiableMap(resultMap);
    }

    public String getPath() {
        return path;
    }

    public String getTitle() {
        return title;
    }

    public ImportStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "ImporterResult(path=" + path + ", title=" + title + ", status=" + (status != null ? status.name() : "null") + ")";
    }
}
