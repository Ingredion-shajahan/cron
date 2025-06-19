package com.ingredion.core.models.basePageProperties.impl;

import com.day.cq.i18n.I18n;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.ingredion.core.util.IngredionConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.ResourceResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class PageProps {
    private static final Logger log = LoggerFactory.getLogger(PageProps.class);

    //Final values
    private static final String TITLE = "title";
    private Locale locale;

    // Analytics Values
    private String pageLevel1 = StringUtils.EMPTY;
    private String pageLevel2 = StringUtils.EMPTY;
    private String pageLevel3 = StringUtils.EMPTY;
    private String pageType = StringUtils.EMPTY;
    private String pageName = StringUtils.EMPTY;
    private String pageRegion = StringUtils.EMPTY;
    private String pageLanguage = StringUtils.EMPTY;
    private String pageHierarchy = StringUtils.EMPTY;
    private java.util.Locale pageLocale;

    public PageProps(Page page, SlingHttpServletRequest request, ResourceResolver resourceResolver) {
        if (null != request) {
            String requestPath = request.getPathInfo();
            requestPath = requestPath.substring(0, requestPath.lastIndexOf(IngredionConstants.HTML_EXTENSION));
            locale = new Locale(requestPath, resourceResolver);

            pageLocale = page.getLanguage();
            if (null != page.getTemplate()
                    && page.getTemplate().getPath().equals(IngredionConstants.TEMPLATE_INGREDIENT_DETAIL)) {
                // For Ingredient pages, pull language information from homepage of request.
                PageManager pageManager = resourceResolver.adaptTo(PageManager.class);
                if (null != pageManager && null != locale) {
                    Page homepage = pageManager.getPage(locale.getSiteRoot());
                    if (null != homepage) {
                        pageLocale = homepage.getLanguage();
                    } else {
                        // Default to en_US
                        pageLocale = new java.util.Locale("en", "US");
                    }
                }
            }

            ResourceBundle rb = request.getResourceBundle(pageLocale);
            I18n i18n = new I18n(rb);
            request.setAttribute("i18nObj", i18n);
            request.setAttribute("pageLocaleString", pageLocale.toString());
            request.setAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME, locale);

            List<Map<String, Object>> pageStructure = setPageStructureInfo(page);
            this.pageHierarchy = setPageHierarchy(pageStructure);
            if (!pageStructure.isEmpty()) {
                pageLevel1 = pageStructure.get(0).get(TITLE).toString();
                if (pageStructure.size() > 1) {
                    pageLevel2 = pageStructure.get(1).get(TITLE).toString();
                    if (pageStructure.size() > 2) {
                        pageLevel3 = pageStructure.get(2).get(TITLE).toString();
                    }
                }
                pageName = setPageName(pageStructure);
                pageType = pageStructure.get(pageStructure.size() - 1).get("templateType").toString();
                if (IngredionConstants.TEMPLATE_ERROR_PAGE.contains(pageType)) {
                    pageType = "errorPage";
                }
                pageRegion = pageStructure.get(0).get(TITLE).toString();
                pageLanguage = pageLocale.getLanguage();
            }
        }
    }


    /**
     * Creates a List of map objects with relevant properties of the current page as well as it's parent pages.
     * Note: The site's root page is not included in the object.
     *
     * @param childPage
     * @return List<Map < String, Object>>
     */
    private List<Map<String, Object>> setPageStructureInfo(Page childPage) {
        List<Map<String, Object>> pageStruct = new ArrayList<>();
        // get all parent pages with the exception of the site's root page
        while (childPage.getParent() != null && !childPage.getName().contains(IngredionConstants.ROOT_PAGE_NAME)) {
            pageStruct.add(setPageProps(childPage));
            childPage = childPage.getParent();
        }
        // add the last (current) page's info
        if (!childPage.getName().contains(IngredionConstants.ROOT_PAGE_NAME)) {
            pageStruct.add(setPageProps(childPage));
        }

        // Since we insert all these page titles iterating from the child pages to the parent pages,
        // reverse the list.
        Collections.reverse(pageStruct);

        return pageStruct;
    }

    /**
     * Creates a map object containing a list of relevant properties for the page that was passed in as a param
     *
     * @param childPage
     * @return Map<String, Object>
     */

    private Map<String, Object> setPageProps(Page childPage) {
        Map<String, Object> pageProps = new LinkedHashMap<>();
        String templateType;
        Integer startIndex;

        //page.getTemplate() does not work on publisher, so we need to do some string manipulation on the cq:template property
        if (childPage.getProperties().get("cq:template") != null) {
            templateType = childPage.getProperties().get("cq:template").toString();
            startIndex = templateType.lastIndexOf('/');
            templateType = templateType.substring(startIndex + 1);
        } else {
            templateType = "";
        }

        pageProps.put("templateType", templateType);
        pageProps.put(TITLE, childPage.getTitle());
        pageProps.put("name", childPage.getName());

        return pageProps;
    }

    /**
     * Creates a formatted string indicating the path to the current page to be used for Adobe Launch analytics
     *
     * @param structure
     * @return String
     */
    private String setPageHierarchy(List<Map<String, Object>> structure) {
        StringBuilder hierarchy = new StringBuilder();
        boolean firstPage = true;
        for (int i = 0; i < structure.size(); i++) {
            if (firstPage) {
                hierarchy.append(structure.get(i).get(TITLE).toString());
            } else {
                hierarchy.append("/" + structure.get(i).get(TITLE).toString());
            }
            firstPage = false;
        }

        return hierarchy.toString();
    }

    /**
     * Creates a formatted string indicating the name of the current page to be used for Adobe Launch analytics
     *
     * @param structure
     * @return String
     */
    private String setPageName(List<Map<String, Object>> structure) {
        StringBuilder name = new StringBuilder();
        boolean firstPage = true;

        for (int i = 0; i < structure.size(); i++) {
            if (firstPage) {
                name.append(structure.get(i).get(TITLE).toString());
            } else {
                name.append("|" + structure.get(i).get(TITLE).toString());
            }
            firstPage = false;
        }
        return name.toString();
    }

    public String getPageHierarchy() {
        return this.pageHierarchy;
    }

    public String getPageLevel1() {
        return pageLevel1;
    }

    public String getPageLevel2() {
        return pageLevel2;
    }

    public String getPageLevel3() {
        return pageLevel3;
    }

    public String getPageType() {
        return pageType;
    }

    public String getPageName() {
        return pageName;
    }

    public String getPageRegion() {
        return pageRegion;
    }

    public String getPageLanguage() {
        return pageLanguage;
    }

    public Locale getLocale() {
        return locale;
    }
}
