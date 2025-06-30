package com.ingredion.core.services.region;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;

public interface RegionPageService {
    Region getRegion(final SlingHttpServletRequest request);
}