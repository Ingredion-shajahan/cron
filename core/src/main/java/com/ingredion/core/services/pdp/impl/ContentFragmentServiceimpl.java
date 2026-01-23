package com.ingredion.core.services.pdp.impl;

import com.adobe.cq.dam.cfm.*;
import com.ingredion.core.services.enums.ImportStatus;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.pdp.ContentFragmentService;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.resource.*;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;

/**
 * Implementation of ContentFragmentService providing utilities
 * for creating  Content Fragments.
 */
@Component(service = ContentFragmentService.class, immediate = true)
public class ContentFragmentServiceimpl implements ContentFragmentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentFragmentServiceimpl.class);

    @Reference
    private ResourceResolverFactory resolverFactory;

    /**
     * Returns the FragmentTemplate for a given content fragment model path.
     *
     * @param resolver ResourceResolver to access resources
     * @param cfModel Path to the content fragment model
     * @return FragmentTemplate if found, null otherwise
     */
    @Override
    public FragmentTemplate getFragmentTpl(final ResourceResolver resolver, final String cfModel) {
        FragmentTemplate fragmentTpl = null;
        final Resource cfmResource = resolver.getResource(cfModel);
        if (null != cfmResource) {
            fragmentTpl = cfmResource.adaptTo(FragmentTemplate.class);
        }
        return fragmentTpl;
    }

    /**
     * Returns an existing content fragment or creates a new one under the given parent.
     *
     * @param resolver         ResourceResolver to access resources
     * @param fragmentParent   Path to the parent resource where fragment should exist
     * @param fragmentName     Name for the content fragment
     * @param fragmentTemplate Template used to create the fragment if not existing
     * @param results
     * @param appMap
     * @return ContentFragment instance or null if creation/fetch fails
     */

    @Override
    public ContentFragment getOrCreateFragment(final ResourceResolver resolver, final String fragmentParent, final String fragmentName, final FragmentTemplate fragmentTemplate, List<ImporterResult> results, Map<String, Object> appMap, ImporterOptions options) {
        ContentFragment cfResult = null;

        if (!fragmentName.isBlank()) {
            try {
                ImportStatus status = null;
                Resource parentResource = ResourceUtil.getOrCreateResource(resolver, fragmentParent,
                        JcrResourceConstants.NT_SLING_FOLDER, JcrResourceConstants.NT_SLING_FOLDER, false);

                final ContentFragment parentCF = parentResource.adaptTo(ContentFragment.class);
                if (parentCF != null) {
                    parentResource = parentResource.getParent();
                }
                final Resource cfResource = parentResource.getChild(fragmentName);
                Calendar assetLastModified = null;
                if (cfResource != null) {
                    Resource meta = cfResource.getChild("jcr:content/data/master");
                    if (meta != null) {
                        assetLastModified = meta.getValueMap().get("modified", Calendar.class);
                        status = assetLastModified.after(appMap.get("modified")) ? ImportStatus.UPDATED : ImportStatus.IGNORED;

                    }
                }else {
                        status = ImportStatus.CREATED;
                }

                cfResult = (cfResource == null)
                        ? fragmentTemplate.createFragment(parentResource, fragmentName, fragmentName)
                        : cfResource.adaptTo(ContentFragment.class);

                if (cfResult != null && appMap.containsKey("productName")) {
					ContentElement cfoldName = cfResult.getElement("productName");
					if (cfoldName != null) {
						String cfName = cfoldName.getContent();
						String newSpProductName = String.valueOf(appMap.get("productName"));
						if (newSpProductName != null && !newSpProductName.equals(cfName)) {
							cfoldName.setContent(newSpProductName, cfoldName.getContentType());
							LOGGER.info("Product name updated for CF '{}': '{}' -> '{}'", fragmentName, (cfName == null || cfName.isBlank()) ? "<empty>" : cfName,   newSpProductName);
						}
					}
				}

                if(options.isForce() || status != ImportStatus.IGNORED) {
                    this.populateContentFragment(resolver, cfResult, fragmentTemplate, appMap);
                }
                results.add(new ImporterResult(parentResource.getPath()+"/"+ fragmentName, fragmentName, status));


            } catch (PersistenceException | ContentFragmentException e) {
                LOGGER.error("Exception while creating content fragment {}",e.getMessage(), e);
            }
        }

        return cfResult;
    }

    /**
     * Sets the content of a ContentFragment element based on the value type.
     *
     * @param contentFragment The target ContentFragment
     * @param fieldName Name of the field/element to set
     * @param value Value to set; supports Calendar, Integer, Boolean, String, String[], List<String>
     */

    @Override
    public void setContent(final ContentFragment contentFragment, final String fieldName, final Object value) {
        if (contentFragment == null) {
            LOGGER.error("ContentFragment is null.");
            return;
        }
        if (fieldName == null || fieldName.trim().isEmpty()) {
            LOGGER.error("Field name is  null or empty");
            return;
        }

        final ContentElement contentElement = contentFragment.getElement(fieldName);
        if (contentElement == null) {
            LOGGER.error("ContentElement for field '{}' not found.", fieldName);
            return;
        }
        FragmentData fragmentData = contentElement.getValue();

        try {
            if(value != null) {
                if (value instanceof Calendar) {
                    fragmentData.setValue((Calendar) value);
                    contentElement.setValue(fragmentData);
                } else if (value instanceof Integer) {
                    fragmentData.setValue((Integer) value);
                    contentElement.setValue(fragmentData);
                } else if (value instanceof Boolean) {
                    fragmentData.setValue((Boolean) value);
                    contentElement.setValue(fragmentData);
                } else if (value instanceof String) {
                    contentElement.setContent(value.toString(), contentElement.getContentType());
                } else if (value instanceof String[]) {
                    fragmentData.setValue((String[]) value);
                    contentElement.setValue(fragmentData);
                } else if (value instanceof List<?>) {
                    List<?> list = (List<?>) value;
                    if (!list.isEmpty()) {
                        if (list.get(0) instanceof String) {
                            fragmentData.setValue(list.toArray(new String[0]));
                        } else if (list.get(0) instanceof Integer) {
                            fragmentData.setValue(list.toArray(new Integer[0]));
                        }
                    }
                    contentElement.setValue(fragmentData);
                } else {
                    contentElement.setContent(value.toString(), contentElement.getContentType());
                }
            }

        } catch (ContentFragmentException e) {
            LOGGER.error("Exception while creating content fragment {}", e.getMessage(), e);
        }
    }
    /**
     * Populates a ContentFragment with values for fields defined by the template.
     *
     * @param resolver ResourceResolver to access resources
     * @param contentFragment The target ContentFragment to populate
     * @param cfTemplate Template defining the fragment structure
     * @param fields Map of element names to values for population
     * @throws ContentFragmentException if population fails
     */
    @Override
    public void populateContentFragment(final ResourceResolver resolver, final ContentFragment contentFragment, final FragmentTemplate cfTemplate,
                                        Map<String, Object> fields) throws ContentFragmentException {

        final Iterator<ElementTemplate> elementItr = cfTemplate.getElements();
        while (elementItr.hasNext()) {
            final ElementTemplate element = elementItr.next();
            final String elementName = element.getName();
            if (fields.containsKey(elementName)) {
                ContentElement contentElement = contentFragment.getElement(elementName);
                if (contentElement != null) {
                    setContent(contentFragment, elementName, fields.get(elementName));

                }
            }

        }
    }
}