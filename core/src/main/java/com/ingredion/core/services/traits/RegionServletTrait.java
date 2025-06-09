package com.ingredion.core.services.traits;

import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;

public interface RegionServletTrait {
     default Region getRegion(SlingHttpServletRequest request) {
         Region region;
        ResourceResolver resolver = request.getResourceResolver();

        String regionName = request.getParameter("regionName");
        if (regionName == null) {
            return null;
        }
         String regionTitle = request.getParameter("regionTitle");
         if (regionTitle == null) {
             return null;
         }
         region = new Region(regionName, regionName, regionTitle);
         return region;
    }
}