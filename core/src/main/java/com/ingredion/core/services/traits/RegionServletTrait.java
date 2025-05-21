package com.ingredion.core.services.traits;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;

public interface RegionServletTrait {

    default Region getRegion(SlingHttpServletRequest request) {
        ResourceResolver resolver = request.getResourceResolver();
        PageManager pageManager = resolver.adaptTo(PageManager.class);
        if (pageManager == null) {
            return null;
        }
        String regionPath = request.getParameter("region");
        if (regionPath == null) {
            return null;
        }
        Page regionPage = pageManager.getPage(regionPath);
        if (regionPage == null) {
            return null;
        }
        return Region.fromPage(regionPage);
    }
}