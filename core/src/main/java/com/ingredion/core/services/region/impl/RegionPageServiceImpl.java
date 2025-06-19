package com.ingredion.core.services.region.impl;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.ingredion.core.services.region.RegionPageService;
import com.ingredion.core.util.GlobalUtil;
import com.ingredion.core.util.IngredionConstants;
import com.ingredion.core.services.taxonomy.models.Region;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        immediate = true,
        service = RegionPageService.class
)
@ServiceDescription("Ingredion - Service to get the region.")
public class RegionPageServiceImpl implements RegionPageService {
    private final Logger log = LoggerFactory.getLogger(RegionPageServiceImpl.class);

    public Region getRegion(final SlingHttpServletRequest req) {
        final Resource resource = req.getResource();
        if (log.isTraceEnabled()) {
            log.trace("Getting region for Resource at {}", resource.getPath());
        }
        PageManager pageManager = resource.getResourceResolver().adaptTo(PageManager.class);
        Page currentPage = pageManager.getContainingPage(resource);
        Region region = null;
        if (currentPage.getTemplate().getPath().equalsIgnoreCase(IngredionConstants.TEMPLATE_INGREDIENT_DETAIL)) {
            if (log.isTraceEnabled()) {
                log.trace("Getting region from current ingredient page {}", currentPage.getPath());
            }
            region = Region.fromPage(currentPage.getParent());
        } else {
            if (log.isTraceEnabled()) {
                log.trace("Getting region from request");
            }
            String productCatalogRegionPath = GlobalUtil.getProductCatalogRegionPath(req);
            if (log.isTraceEnabled()) {
                log.trace("Region Path from request is {}", productCatalogRegionPath);
            }
            Page regionPage = pageManager.getPage(productCatalogRegionPath);
            if (null != regionPage) {
                region = Region.fromPage(regionPage);
            }
        }
        if (log.isTraceEnabled()) {
            log.trace("Region from Resource at {} is {}", resource.getPath(), region);
        }
        return region;
    }

}
