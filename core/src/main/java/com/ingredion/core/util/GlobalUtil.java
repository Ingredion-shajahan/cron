package com.ingredion.core.util;

import com.day.cq.dam.api.Asset;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagManager;
import com.day.cq.wcm.api.Page;
import com.ingredion.core.bean.DDBean;
import com.ingredion.core.models.basePageProperties.impl.Locale;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.scripting.SlingBindings;
import org.apache.sling.api.scripting.SlingScriptHelper;
import org.json.JSONArray;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.ServiceReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GlobalUtil {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalUtil.class);

    /**
     * private constructor to prevent instantiation of class.
     */
    private GlobalUtil() {
    }

    /**
     * Method to transform a resource path to an accessible URL.
     *
     * @param resourceResolver - resource resolver
     * @param path             - current resource path
     * @return formatted/resolved url
     */
    public static String linkify(final String currentPagePath, final ResourceResolver resourceResolver, final String path) {
        String linkifiedPath = path;
        if (StringUtils.isEmpty(linkifiedPath)) {
            return StringUtils.EMPTY;
        }
        if (linkifiedPath.startsWith(IngredionConstants.SLASH) && !linkifiedPath.matches(".*?\\..*")) {
            if (resourceResolver.getResource(linkifiedPath) != null) {
                if (linkifiedPath.startsWith(IngredionConstants.INGREDIENT_PATH)) {
                    linkifiedPath = mapIngredientPath(currentPagePath, resourceResolver, path);
                } else {
                    linkifiedPath = resourceResolver.map(path);
                }
                linkifiedPath += IngredionConstants.HTML_EXTENSION;
            } else {
                linkifiedPath = StringUtils.EMPTY;
            }
        }
        return linkifiedPath;
    }

    /**
     * Method to map ingredient paths for external use.
     *
     * @return String - mapped ingredient path
     */
    public static String mapIngredientPath(final String currentPagePath, final ResourceResolver resourceResolver, final String path) {
        Locale locale = new Locale(currentPagePath, resourceResolver);

        // Example: /content/ingredion-com/ingredients/na/advanta-gel-s-12140800
        String[] pathParts = path.split("/");
        if (null != pathParts[5]) {
            // Example: /content/ingredion-com/na/en-us/ingredient/advanta-gel-s-12140800
            String mappedIngredientPath = locale.getIngredientRegionRoot() + pathParts[5];
            return mappedIngredientPath;
        }
        return StringUtils.EMPTY;
    }

    /**
     * Method to get the product catalog region path from current request.
     *
     * @param request - SlingHttpServletRequest
     * @return String - Product Catalog region path
     */
    public static String getProductCatalogRegionPath(SlingHttpServletRequest request) {
        Locale locale = (Locale) request.getAttribute(Locale.LOCALE_REQUEST_ATTRIBUTE_NAME);
        if (null == locale) {
            String requestPath = request.getPathInfo();
            requestPath = requestPath.substring(0, requestPath.indexOf("."));
            locale = new Locale(requestPath, request.getResourceResolver());
        }
        String productCatalogPath = locale.getProductCatalogRegion();
        if (StringUtils.isNotEmpty(productCatalogPath)) {
            return productCatalogPath;
        }
        return StringUtils.EMPTY;
    }

    /**
     * Method to retrieve the Home Page of a given Page.
     *
     * @param page - Current page
     * @return Home page
     */
    public static Page getHomepage(Page page) {
        Page homePage = null;
        if (null != page) {
            homePage = page.getAbsoluteParent(IngredionConstants.HOMEPAGE_DEPTH);
        }
        return homePage;
    }

    /**
     * Method to retrieve the Home Page of a given Page.
     *
     * @param page - Current page
     * @return Home page path
     */
    public static String getHomepagePath(Page page) {
        Page homePage = getHomepage(page);
        return homePage != null ? homePage.getPath() : StringUtils.EMPTY;
    }

    /**
     * Retrieve an OSGi service
     *
     * @param <T>     - The service type parameter
     * @param request - The SlingHttpServletRequest
     * @param service - The type (interface) of the service
     * @return the OSGi service
     */
    public static <T> T getOsgiService(SlingHttpServletRequest request, Class<T> service) {
        SlingBindings bindings = (SlingBindings) request.getAttribute(SlingBindings.class.getName());
        if (bindings != null) {
            SlingScriptHelper ssh = bindings.getSling();
            return ssh != null ? ssh.getService(service) : null;
        }
        return null;
    }

    /**
     * Method to retrieve image metadata to be used for the img tag alt attribute
     *
     * @param imgPath - the path to the image
     * @return altText - the string to be used as the image's alt attribute
     */
    public static String getAltText(ResourceResolver resourceResolver, String imgPath) {
        if (StringUtils.isNotEmpty(imgPath)) {
            Resource imageResource = resourceResolver.getResource(imgPath);
            if (imageResource != null) {
                Asset asset = imageResource.adaptTo(Asset.class);
                if (asset != null) {
                    String imageDesc = asset.getMetadataValue("dc:description");
                    String imageTitle = asset.getMetadataValue("dc:title");
                    if (StringUtils.isNotEmpty(imageDesc)) {
                        return imageDesc;
                    } else if (StringUtils.isNotEmpty(imageTitle)) {
                        return imageTitle;
                    }
                }
            }
        }
        return StringUtils.EMPTY;
    }

    /**
     * Get OSGi service from Bundle Context
     *
     * @param <T>         - The service type parameter
     * @param serviceType - The type (interface) of the service
     * @return the OSGi service
     */
    public static <T> T getOsgiService(final Class<T> serviceType) {
        final Bundle bndl = FrameworkUtil.getBundle(serviceType);
        final BundleContext bundleContext = bndl.getBundleContext();
        final ServiceReference serviceReference = bundleContext.getServiceReference(serviceType.getName());
        return (T) bundleContext.getService(serviceReference);
    }

    public static String getApplicationIdName(String applicationID, String region, Session session) {
        String applicationName = "";
        try {
            String taxonomyPath = IngredionConstants.INGREDIENT_TAXONOMY_PATH + IngredionConstants.SLASH + region + IngredionConstants.SLASH + IngredionConstants.INGREDIENT_APPLICATIONS;
            if (session != null) {
                if (!applicationID.isEmpty()) {
                    taxonomyPath = taxonomyPath + IngredionConstants.SLASH + applicationID;
                    Node applicationNode = session.getNode(taxonomyPath);
                    if (applicationNode.hasProperty("jcr:title")) {
                        applicationName = applicationNode.getProperty("jcr:title").getString();
                    }
                }
            }
        } catch (RepositoryException e) {
            e.printStackTrace();
        }
        return applicationName;
    }

    public static String getSubApplicationIdName(String subApplicationID, String region, Session session) {
        String subApplicationName = "";
        try {
            String taxonomyPath = IngredionConstants.INGREDIENT_TAXONOMY_PATH + IngredionConstants.SLASH + region + IngredionConstants.SLASH + IngredionConstants.INGREDIENT_SUBAPPLICATIONS;
            if (session != null) {
                if (!subApplicationID.isEmpty()) {
                    taxonomyPath = taxonomyPath + IngredionConstants.SLASH + subApplicationID;
                    Node subApplicationNode = session.getNode(taxonomyPath);
                    if (subApplicationNode.hasProperty("jcr:title")) {
                        subApplicationName = subApplicationNode.getProperty("jcr:title").getString();
                    }
                }
            }
        } catch (RepositoryException e) {
            e.printStackTrace();
        }
        return subApplicationName;
    }

    public static String getAttributeIdName(String attributeID, String region, Session session) {
        String attributeName = "";
        try {
            String taxonomyPath = IngredionConstants.INGREDIENT_TAXONOMY_PATH + IngredionConstants.SLASH + region + IngredionConstants.SLASH + IngredionConstants.INGREDIENT_ATTRIBUTES;
            if (session != null) {
                if (!attributeID.isEmpty()) {
                    taxonomyPath = taxonomyPath + IngredionConstants.SLASH + attributeID;
                    Node attributeNode = session.getNode(taxonomyPath);
                    if (attributeNode.hasProperty("jcr:title")) {
                        attributeName = attributeNode.getProperty("jcr:title").getString();
                    }
                }
            }
        } catch (RepositoryException e) {
            e.printStackTrace();
        }
        return attributeName;
    }

    public static Boolean isExternalLink(final ResourceResolver resourceResolver, final String link) {
        boolean isExternal = false;

        if (StringUtils.isEmpty(link)) {
            return false;
        }

        if(link.startsWith(IngredionConstants.SLASH) && link.contains(IngredionConstants.PDF_EXTENSION))
        {
            isExternal = true;
        }

        if (!link.startsWith(IngredionConstants.SLASH) && link.matches(".*?\\..*")) {
            if (resourceResolver.getResource(link) != null) {
                isExternal = false;
            } else {
                isExternal = true;
            }
        }
        return isExternal;
    }

    /**
     * Get a json array of a list of tags to be used for a drop down list
     *
     * @param parentTag - The tag of the parent group for the list of tags to be used
     * @param tagManager - The tag manager to be used to retrieve the tags
     * @return JSONArray
     */
    public static JSONArray populateDDList(String parentTag, TagManager tagManager) {
        JSONArray array = new JSONArray();

        if (tagManager != null) {
            Tag tag = tagManager.resolve(parentTag);
            if (tag != null) {
                DDBean ddBean = new DDBean(tag);
                if (ddBean.getChildren() != null && ddBean.getChildren().size() > 0) {
                    for (DDBean childDDBean : ddBean.getChildren()) {
                        array.put(childDDBean.toJSON(null));
                    }
                }
            }
        }
        return array;
    }

    /**
     * Get a json array of a the list of prioritized tags
     *
     * @param priorities - The author configured list of tags that should be prioritized in the drop down list
     * @param tagManager - The tag manager to be used to retrieve the tags
     * @param propName - The name of the property to retrieve from the authoring dialog
     * @return JSONArray
     */
    public static JSONArray populatePrioritiesList(List<Resource> priorities, TagManager tagManager, String propName, boolean addDivider) {
        DDBean ddBean;
        JSONArray array = new JSONArray();
        if (priorities != null && priorities.size() > 0) {
            for (int i = 0; i < priorities.size(); i++) {
                Tag priorityTag = tagManager.resolve(priorities.get(i).getValueMap().get(propName).toString());
                if (priorityTag != null) {
                    ddBean = new DDBean(priorityTag);
                    array.put(ddBean.toJSON(null));
                }
            }
            if (addDivider) {
                ddBean = new DDBean("----------", "----------", null);
                array.put(ddBean.toJSON(null));
            }
        }

        return array;
    }

    /**
     * Get a list of DDBeans from a tag group to be used to populate a static drop down element
     *
     * @param tag
     * @return List<DDBean>
     */
    public static List<DDBean> populateStaticDDList(Tag tag) {
        DDBean ddBean;
        List<DDBean> ddList = new ArrayList<>();
        Tag childTag;

        if (tag != null && tag.listChildren() != null) {
            Iterator<Tag> tagIterator = tag.listChildren();
            // Get list items from tag group selected by author.
            while(tagIterator.hasNext()) {
                childTag = tagIterator.next();
                Resource childTagResource = childTag.adaptTo(Resource.class);
                if (null != childTagResource) {
                    ValueMap childTagProps = childTagResource.getValueMap();
                    ddBean = new DDBean(childTag.getName(), childTagProps.get("jcr:title", ""), null);
                } else {
                    ddBean = new DDBean(childTag.getName(), childTag.getTitle(), null);
                }
                ddList.add(ddBean);
            }
        }
        return ddList;
    }

    public static String getPaddingAbove(final String paddingAbove) {
        if (paddingAbove == null || paddingAbove.isEmpty()) {
            return IngredionConstants.PADDING_T;
        }
        if (IngredionConstants.NO_PADDING.equals(paddingAbove)) {
            return StringUtils.EMPTY;
        } else {
            return paddingAbove;
        }
    }

    public static String getPaddingBelow(final String paddingBelow){
        if (paddingBelow == null || paddingBelow.isEmpty()) {
            return IngredionConstants.PADDING_B;
        }
        if (IngredionConstants.NO_PADDING.equals(paddingBelow)) {
            return StringUtils.EMPTY;
        } else {
            return paddingBelow;
        }
    }

    public static String convertSpecialCharacters( String source ) {
        if( StringUtils.isNotEmpty(source) ){
            source = source.replaceAll("®", "<sup>®</sup>")
                    .replaceAll("°", "<sup>°</sup>")
                    .replaceAll("©", "<sup>©</sup>")
                    .replaceAll("™", "<sup>™</sup>")
                    .replaceAll("℠", "<sup class='sm-mark-small'>SM</sup>")
                    .replaceAll("\\(o\\)", "<sup>\u00B0</sup>")
                    .replaceAll("\\(C\\)", "<sup>\u00a9</sup>")
                    .replaceAll("\\(R\\)", "<sup>\u00AE</sup>")
                    .replaceAll("\\(TM\\)", "<sup>\u2122</sup>")
                    .replaceAll("\\(SM\\)", "<sup class='sm-mark-small'>SM</sup>")
                    .replaceAll("&#x2120", "<sup class='sm-mark-small'>SM</sup>");
        }
        return source;
    }

    //Replace only SM symbol
    public static String convertSMCharacters(String statement) {
        if( StringUtils.isNotEmpty(statement)) {
            statement = statement.replaceAll("℠", "<sup class='sm-mark-large'>SM</sup>")
                    .replaceAll("\\(SM\\)", "<sup class='sm-mark-large'>SM</sup>")
                    .replaceAll("&#x2120", "<sup class='sm-mark-large'>SM</sup>");
        }
        return statement;
    }
}
