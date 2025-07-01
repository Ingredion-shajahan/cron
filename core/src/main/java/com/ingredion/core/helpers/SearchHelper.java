package com.ingredion.core.helpers;

import com.ingredion.core.bean.CategoryType;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Application;
import com.ingredion.core.services.taxonomy.models.Attribute;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SubApplication;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SearchHelper {
    private final Logger log = LoggerFactory.getLogger(SearchHelper.class);

    public Long getFrom(int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.DAY_OF_YEAR, 1);
        return calendar.getTimeInMillis();
    }

    public Long getCurrent() {
        Calendar calendar = Calendar.getInstance();
        return calendar.getTimeInMillis();
    }

    public Long getTo(int year) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, 11);
        calendar.set(Calendar.DAY_OF_MONTH, 31);
        return calendar.getTimeInMillis();
    }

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

    public List<CategoryType> getApplications(Region region, IngredionSharePointService sharepointService) {
        if (log.isTraceEnabled()) {
            log.trace("Getting Applications from region {}", region.getName());
        }
        List<Application> applications = sharepointService.getApplications();
        List<CategoryType> applicationList = null;
        if (null != applications) {
            applicationList = applications.stream().map(app -> {
                CategoryType type = new CategoryType(app.getId(), app.getTitle());
                return type;
            }).collect(Collectors.toList());
            for (CategoryType application : applicationList) {
                List<CategoryType> subApplications = getSubApplications(region, application.getKey(), sharepointService);
                for (CategoryType subApplication : subApplications) {
                    List<CategoryType> productTypes = getAttributes(region, subApplication.getKey(), sharepointService);
                    subApplication.setChildren(productTypes);
                }
                application.setChildren(subApplications);
            }
            Collections.sort(applicationList, (p1, p2) -> p1.getValue().compareTo(p2.getValue()));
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

    public List<CategoryType> getSubApplications(Region region, int applicationId, IngredionSharePointService sharepointService) {
        if (log.isTraceEnabled()) {
            log.trace("Getting SubApplications from region {} and application {}.", region.getName(), applicationId);
        }
        List<SubApplication> subApplications = sharepointService.getSubApplications();
        List<SubApplication> cleanedSubApplications = new ArrayList<SubApplication>();
        List<CategoryType> subApplicationList = null;
        if (null != subApplications) {
            if (log.isTraceEnabled()) {
                log.trace("TaxonomyManager found {} subapplications for region {}", subApplications.size(),
                    region.getName());
            }
            Iterator<SubApplication> itr = subApplications.iterator();
            while (itr.hasNext()) {
                SubApplication item = itr.next();
                if (null != item.getApplications() && item.getApplications().size() > 0) {
                    cleanedSubApplications.add(item);
                } else {
                    if (log.isInfoEnabled()) {
                        log.info("Subapplication {} for region {} does not have Application data", item, region.getName());
                    }
                }
            }
            if (log.isTraceEnabled()) {
                log.trace("After clearing subapplications without applications {} subapplications remain for region {}",
                    cleanedSubApplications.size(), region.getName());
            }
            subApplicationList = cleanedSubApplications.stream()
                    .filter(p -> p.getApplications().get(0).getId().equals(applicationId)).map(subApp -> {
                        CategoryType type = new CategoryType(subApp.getId(), subApp.getTitle());
                        return type;
                    }).collect(Collectors.toList());
            Collections.sort(subApplicationList, (p1, p2) -> p1.getValue().compareTo(p2.getValue()));
            if (log.isTraceEnabled()) {
                log.trace("Found {} subapplications for region {} and application {}", subApplicationList.size(),
                    region.getName(), applicationId);
            }
        } else {
            if (log.isTraceEnabled()) {
                 log.trace("No subapplications found for region {} and application {}", region.getName(), applicationId);
            }
        }
        return subApplicationList;
    }

    public List<CategoryType> getAttributes(Region region, int subApplicationID,
                                            IngredionSharePointService taxonomyManager) {
        if (log.isTraceEnabled()) {
            log.trace("Getting Attributes from region {} and subapplication {}.", region.getName(), subApplicationID);
        }
        List<Attribute> attributes = taxonomyManager.getAttributes();
        List<CategoryType> attributeList = null;
        if (null != attributes) {
            attributeList = new ArrayList<>();
            for (int i = 0; i < attributes.size(); i++) {
                if (attributes.get(i).getSubApplications() != null
                        && attributes.get(i).getSubApplications().size() > 0) {
                    List<SubApplication> subApps = attributes.get(i).getSubApplications();
                    for (int x = 0; x < subApps.size(); x++) {
                        if (subApps.get(x) != null && subApps.get(x).getId().equals(subApplicationID)) {
                            CategoryType type = new CategoryType(attributes.get(i).getId(),
                                    attributes.get(i).getTitle());
                            attributeList.add(type);
                        }
                    }
                }
            }
            Collections.sort(attributeList, (p1, p2) -> p1.getValue().compareTo(p2.getValue()));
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
