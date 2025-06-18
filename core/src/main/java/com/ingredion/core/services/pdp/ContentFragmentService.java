package com.ingredion.core.services.pdp;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import org.apache.sling.api.resource.ResourceResolver;

import java.util.Map;

public interface ContentFragmentService {
    FragmentTemplate getFragmentTpl(ResourceResolver resolver, String cfModel);
    ContentFragment getOrCreateFragment(
            ResourceResolver resolver,
            String fragmentParent,
            String fragmentName,
            FragmentTemplate fragmentTemplate);
    void setContent(ContentFragment fragment, String fieldName, Object fieldValue);
    void populateContentFragment(ResourceResolver resolver, ContentFragment contentFragment, FragmentTemplate cfTemplate, Map<String, Object> fields) throws ContentFragmentException;

}
