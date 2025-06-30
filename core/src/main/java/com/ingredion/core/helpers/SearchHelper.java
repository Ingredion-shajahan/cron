package com.ingredion.core.helpers;

import com.day.cq.i18n.I18n;
import com.ingredion.core.bean.CategoryType;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.Application;
import com.ingredion.core.services.taxonomy.models.Attribute;
import com.ingredion.core.services.taxonomy.models.Region;
import com.ingredion.core.services.taxonomy.models.SubApplication;
import com.ingredion.core.services.taxonomy.services.TaxonomyManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SearchHelper {
    private final Logger log = LoggerFactory.getLogger(SearchHelper.class);

    public Map<String, String> listingPageDictionary(I18n i18n, String noResultMessage) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("dateSort", i18n.get("Date Sort"));
        dictionary.put("filterOptions", i18n.get("Filter Options"));
        dictionary.put("items", i18n.get("Items"));
        dictionary.put("of", i18n.get("Of"));
        dictionary.put("perPage", i18n.get("per page"));
        dictionary.put("noResultsMessage", noResultMessage);
        dictionary.put("resultsFor", i18n.get("Results for"));
        dictionary.put("noResultsFor", i18n.get("No results for"));
        dictionary.put("relevance", i18n.get("Relevance"));
        dictionary.put("newToOld", i18n.get("Newest To Oldest"));
        dictionary.put("oldToNew", i18n.get("Oldest To Newest"));
        dictionary.put("aToZ", i18n.get("A to Z"));
        dictionary.put("zToA", i18n.get("Z to A"));
        dictionary.put("prev", i18n.get("Prev"));
        dictionary.put("next", i18n.get("Next"));
        dictionary.put("mobileFilterBtnLabel", i18n.get("Filter"));
        dictionary.put("clearSearchLabel", i18n.get("Clear"));
        dictionary.put("searchPlaceholder", i18n.get("Search"));
        dictionary.put("filtersApplied", i18n.get("Filters Applied"));
        dictionary.put("paginationPerPage", i18n.get("paginationPerPage"));
        dictionary.put("paginationShow", i18n.get("paginationShow"));
        dictionary.put("sortBy", i18n.get("Sort By"));
        dictionary.put("showFilterText", i18n.get("Show Filter Text"));
        dictionary.put("ingredientQuickSearch", i18n.get("Or Ingredient Quick Search"));
        dictionary.put("application", i18n.get("Application"));
        dictionary.put("subApplication", i18n.get("Sub Application"));
        dictionary.put("productType", i18n.get("Product Type"));
        dictionary.put("ingredientSearchByCategory", i18n.get("Ingredient Search by Category"));
        dictionary.put("searchCta", i18n.get("Search"));
        dictionary.put("addedToCartSuccessMessage", i18n.get("Product successfully added to cart!"));
        dictionary.put("undoLabel", i18n.get("Undo"));
        dictionary.put("results", i18n.get("Results"));
        dictionary.put("clearAllBtnLabel", i18n.get("Clear All"));
        dictionary.put("documentSize", i18n.get("Document Size"));
        return dictionary;
    }

    public Map<String, String> listingPageDictionary(I18n i18n, String noResultMessage, String searchHeading,
                                                     String quickSearchLabel, String quickSelectPlaceholder,
                                                     String searchCTALabel) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("dateSort", i18n.get("Date Sort"));
        dictionary.put("filterOptions", i18n.get("Filter Options"));
        dictionary.put("items", i18n.get("Items"));
        dictionary.put("of", i18n.get("Of"));
        dictionary.put("perPage", i18n.get("per page"));
        if (noResultMessage != null && !noResultMessage.isEmpty()) {
            dictionary.put("noResultsMessage", noResultMessage);
        } else {
            dictionary.put("noResultsMessage", i18n.get("There are no results for your search"));
        }
        dictionary.put("resultsFor", i18n.get("Results for"));
        dictionary.put("noResultsFor", i18n.get("No results for"));
        dictionary.put("relevance", i18n.get("Relevance"));
        dictionary.put("newToOld", i18n.get("Newest To Oldest"));
        dictionary.put("oldToNew", i18n.get("Oldest To Newest"));
        dictionary.put("aToZ", i18n.get("A to Z"));
        dictionary.put("zToA", i18n.get("Z to A"));
        dictionary.put("prev", i18n.get("Prev"));
        dictionary.put("next", i18n.get("Next"));
        dictionary.put("mobileFilterBtnLabel", i18n.get("Filter"));
        dictionary.put("clearSearchLabel", i18n.get("Clear"));
        if (quickSelectPlaceholder != null && !quickSelectPlaceholder.isEmpty()) {
            dictionary.put("searchPlaceholder", quickSelectPlaceholder);
        } else {
            dictionary.put("searchPlaceholder", i18n.get("Search for Ingredients"));
        }
        dictionary.put("filtersApplied", i18n.get("Filters Applied"));
        dictionary.put("paginationPerPage", i18n.get("paginationPerPage"));
        dictionary.put("paginationShow", i18n.get("paginationShow"));
        dictionary.put("sortBy", i18n.get("Sort By"));
        dictionary.put("showFilterText", i18n.get("Show Filter Text"));
        if (quickSearchLabel != null && !quickSearchLabel.isEmpty()) {
            dictionary.put("ingredientQuickSearch", quickSearchLabel);
        } else {
            dictionary.put("ingredientQuickSearch", i18n.get("Or Ingredient Quick Search"));
        }
        dictionary.put("application", i18n.get("Application"));
        dictionary.put("subApplication", i18n.get("Sub Application"));
        dictionary.put("productType", i18n.get("Product Type"));
        if (searchHeading != null && !searchHeading.isEmpty()) {
            dictionary.put("ingredientSearchByCategory", searchHeading);
        } else {
            dictionary.put("ingredientSearchByCategory", i18n.get("Ingredient Search by Category"));
        }
        if (searchCTALabel != null && !searchCTALabel.isEmpty()) {
            dictionary.put("searchCta", searchCTALabel);
        } else {
            dictionary.put("searchCta", i18n.get("Search"));
        }
        return dictionary;
    }

    public Map<String, String> ingredientCategoryDictionary(I18n i18n) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("application", i18n.get("Application"));
        dictionary.put("subApplication", i18n.get("Sub Application"));
        dictionary.put("productType", i18n.get("Product Type"));
        dictionary.put("ingredientSearchByCategory", i18n.get("Ingredient Search by Category"));
        dictionary.put("searchCta", i18n.get("Search"));
        dictionary.put("headerApplication", i18n.get("Select Application"));
        dictionary.put("headerSubApplication", i18n.get("Select Sub-application"));
        dictionary.put("headerProductType", i18n.get("Select Product Type"));
        dictionary.put("headerIngredientFinderCta", i18n.get("Go to Search results"));
        dictionary.put("ingredientQuickSearch", i18n.get("Or Ingredient Quick Search"));
        return dictionary;
    }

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

    public Map<String, String> getEventListingDictionary(final I18n i18n, final String noResultMessage) {
        Map<String, String> dictionary = new HashMap<>();
        dictionary.put("next", i18n.get("Next"));
        dictionary.put("searchPlaceholder", i18n.get("Search Events"));
        dictionary.put("submit", i18n.get("Submit"));
        dictionary.put("resultsFor", i18n.get("resultsFor"));
        dictionary.put("oldToNew", i18n.get("Oldest To Newest"));
        dictionary.put("prev", i18n.get("Prev"));
        dictionary.put("paginationPerPage", i18n.get("paginationPerPage"));
        dictionary.put("relevance", i18n.get("Relevance"));
        dictionary.put("mobileFilterBtnLabel", i18n.get("Filter"));
        dictionary.put("paginationShow", i18n.get("paginationShow"));
        dictionary.put("perPage", i18n.get("per page"));
        dictionary.put("clearSearchLabel", i18n.get("Clear"));
        dictionary.put("showFilterText", i18n.get("Show Filter Text"));
        dictionary.put("dateSort", i18n.get("Date Sort"));
        dictionary.put("newToOld", i18n.get("Newest To Oldest"));
        dictionary.put("of", i18n.get("Of"));
        dictionary.put("noResultsMessage", noResultMessage);
        dictionary.put("sortBy", i18n.get("Sort By"));
        dictionary.put("filtersApplied", i18n.get("Filters Applied"));
        dictionary.put("noResultsFor", i18n.get("No results for"));
        dictionary.put("noResults", i18n.get("No results"));
        dictionary.put("items", i18n.get("Items"));
        dictionary.put("filterOptions", i18n.get("Filter Options"));
        dictionary.put("aToZ", i18n.get("A to Z"));
        dictionary.put("zToA", i18n.get("Z to A"));
        dictionary.put("viewMore", i18n.get("View More"));
        dictionary.put("viewLess", i18n.get("View Less"));
        return dictionary;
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
