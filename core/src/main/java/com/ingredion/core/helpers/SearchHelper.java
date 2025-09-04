package com.ingredion.core.helpers;

import com.ingredion.core.bean.CategoryType;
import com.ingredion.core.services.product.ProductManager;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Application;
import com.ingredion.core.services.taxonomy.models.Attribute;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SubApplication;

import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SearchHelper {
    private final Logger log = LoggerFactory.getLogger(SearchHelper.class);

    public String GetCount(int pageSize, int pageNumber, int paginationCount, long totalCount) {
        String count = "";
        if (totalCount < pageSize && pageNumber == 1) {
            count = pageNumber + "-" + totalCount;
        } else if (totalCount >= pageSize && pageNumber == 1) {
            count = pageNumber + "-" + pageSize;
        } else if (totalCount > pageSize && paginationCount != pageNumber && pageNumber > 1) {
            count = (pageNumber - 1) * (pageSize) + 1 + "-" + pageNumber * pageSize;
        } else if (totalCount > pageSize && paginationCount == pageNumber && pageNumber > 1) {
            count = (pageNumber - 1) * (pageSize) + 1 + "-" + totalCount;
        }
        return count;
    }

    public List<CategoryType> getApplications(Region region, ProductManager productPageManager) {
        if (log.isTraceEnabled()) {
            log.trace("Getting Applications from region {}", region.getName());
        }
        List<Application> applications = productPageManager.getApplications(region);
        List<SubApplication> subApplications = productPageManager.getSubApplications(region);
        List<SubApplication> cleanedSubApplications = new ArrayList<>();
        if (null != subApplications) {
            Iterator<SubApplication> itr = subApplications.iterator();
            while (itr.hasNext()) {
                SubApplication item = itr.next();
                if (null != item.getApplications() && item.getApplications().size() > 0) {
                    cleanedSubApplications.add(item);
                }
            }
        }
        List<Attribute> attributes = productPageManager.getAttributes(region);
        List<CategoryType> applicationList = null;
        if (null != applications) {
            applicationList = applications.stream().map(app -> {
                CategoryType type = new CategoryType(app.getId(), app.getTitle());
                List<CategoryType> subApplicationsList = getSubApplications(region, app.getId(), cleanedSubApplications);
                for (CategoryType subApplication : subApplicationsList) {
                    List<CategoryType> productTypes = getAttributes(region, subApplication.getKey(), attributes);
                    subApplication.setChildren(productTypes);
                }
                type.setChildren(subApplicationsList);
                return type;
            }).collect(Collectors.toList());
            applicationList.sort(Comparator.comparing(CategoryType::getValue));
            if (log.isTraceEnabled()) {
                log.trace("Found {} applications for region {}", applicationList.size(), region.getName());
            }
        } else {
            if (log.isTraceEnabled()) {
                log.trace("No applications found for region {}", region.getName());
            }
        }
        return applicationList;
    }

    public List<CategoryType> getSubApplications(Region region, int applicationId, List<SubApplication> cleanedSubApplications) {
        List<CategoryType> subApplicationList = null;
            subApplicationList = cleanedSubApplications.stream()
                    .filter(p -> p.getApplications().get(0).getId().equals(applicationId)).map(subApp -> {
                        CategoryType type = new CategoryType(subApp.getId(), subApp.getTitle());
                        return type;
                    }).collect(Collectors.toList());
            subApplicationList.sort(Comparator.comparing(CategoryType::getValue));
            if (log.isTraceEnabled()) {
                log.trace("Found {} subapplications for region {} and application {}", subApplicationList.size(),
                    region.getName(), applicationId);
            }
        return subApplicationList;
    }

    public List<CategoryType> getAttributes(Region region, int subApplicationID,
                                            List<Attribute> attributes) {
        List<CategoryType> attributeList = null;
        if (null != attributes) {
            attributeList = new ArrayList<>();
            for(Attribute attribute :attributes){
                if (attribute.getSubApplications() != null
                        && attribute.getSubApplications().size() > 0) {
                    List<SubApplication> subApps = attribute.getSubApplications();
                    for(SubApplication subApp :subApps){
                        if (subApp != null && subApp.getId().equals(subApplicationID)) {
                            CategoryType type = new CategoryType(attribute.getId(),
                                    attribute.getTitle());
                            attributeList.add(type);
                        }
                    }
                }
            }
            attributeList.sort(Comparator.comparing(CategoryType::getValue));
            if (log.isTraceEnabled()) {
                log.trace("Found {} attributes for region {} and subapplication {}", attributeList.size(), region.getName(),
                    subApplicationID);
            }
        } else {
            if (log.isTraceEnabled()) {
                log.trace("No attributes found for region {} and subapplication {}", region.getName(), subApplicationID);
            }
        }
        return attributeList;
    }
}
