package com.ingredion.core.services.pdp.impl;
import com.adobe.cq.dam.cfm.*;
import com.ingredion.core.services.pdp.ContentFragmentService;
import org.apache.sling.api.resource.*;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Component(service = ContentFragmentService.class, immediate = true)
public class ContentFragmentServiceimpl implements ContentFragmentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentFragmentServiceimpl.class);


    @Reference
    private ResourceResolverFactory resolverFactory;

    @Reference
    private ContentFragmentManager fragmentManager;

    @Override
    public FragmentTemplate getFragmentTpl(final ResourceResolver resolver, final String cfModel) {
        LOGGER.info("inside getFragmentTpl");

        FragmentTemplate fragmentTpl = null;
        final Resource cfmResource = resolver.getResource(cfModel);
        if (null != cfmResource) {
            fragmentTpl = cfmResource.adaptTo(FragmentTemplate.class);
        }
        return fragmentTpl;
    }

    @Override
    public ContentFragment getOrCreateFragment(final ResourceResolver resolver, final String fragmentParent, final String fragmentName, final FragmentTemplate fragmentTemplate) {
        ContentFragment cfResult = null;
        LOGGER.info("inside getOrCreateFragment");

        if (!fragmentName.isBlank()) {
            try {
                Resource parentResource = ResourceUtil.getOrCreateResource(resolver, fragmentParent,
                        JcrResourceConstants.NT_SLING_FOLDER, JcrResourceConstants.NT_SLING_FOLDER, false);

                final ContentFragment parentCF = parentResource.adaptTo(ContentFragment.class);
                if (parentCF != null) {
                    parentResource = parentResource.getParent();
                }
                final Resource cfResource = parentResource.getChild(fragmentName);
                cfResult = (cfResource == null)
                        ? fragmentTemplate.createFragment(parentResource, fragmentName, fragmentName)
                        : cfResource.adaptTo(ContentFragment.class);
            } catch (PersistenceException | ContentFragmentException e) {
                LOGGER.error("Exception while creating content fragment {}",e.getMessage(), e);
            }
        }
        LOGGER.info("cf created {}",cfResult.getName());

        return cfResult;
    }


    @Override
    public void setContent(final ContentFragment contentFragment, final String fieldName, final Object value) {

        final ContentElement contentElement = contentFragment.getElement(fieldName);
        FragmentData fragmentData = contentFragment.getElement(fieldName).getValue();
try {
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
    }  else if (value instanceof String[]) {
        fragmentData.setValue(Arrays.asList((String[]) value));
        contentElement.setValue(fragmentData);
    } else if (value instanceof List<?> && !((List<?>) value).isEmpty() && ((List<?>) value).get(0) instanceof String) {
        fragmentData.setValue((List<String>) value);
        contentElement.setValue(fragmentData);
    } else if (value != null) {
        contentElement.setContent(value.toString(), contentElement.getContentType());
    }

}catch ( ContentFragmentException e) {
    LOGGER.error("Exception while creating content fragment {}",e.getMessage(), e);
}
    }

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