package com.ingredion.core.services.pdp;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import com.ingredion.core.services.options.ImporterOptions;
import com.ingredion.core.services.result.ImporterResult;
import org.apache.sling.api.resource.ResourceResolver;

import java.util.List;
import java.util.Map;

public interface ContentFragmentService {
    FragmentTemplate getFragmentTpl(ResourceResolver resolver, String cfModel);
    ContentFragment getOrCreateFragment(
            ResourceResolver resolver,
            String fragmentParent,
            String fragmentName,
            FragmentTemplate fragmentTemplate, List<ImporterResult> results, Map<String, Object> appMap, ImporterOptions options);
    void setContent(ContentFragment fragment, String fieldName, Object fieldValue);
    void populateContentFragment(ResourceResolver resolver, ContentFragment contentFragment, FragmentTemplate cfTemplate, Map<String, Object> fields) throws ContentFragmentException;

}
