package com.ingredion.core.services.sds.services.impl;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import com.ingredion.core.services.sds.services.SdsLocaleService;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import com.ingredion.core.services.sds.models.SdsLocale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.Session;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ingredion.core.services.constants.IngredionImporterConstants.LOCALES_PATH;
@Component(service = SdsLocaleService.class)
public class DefaultSdsLocaleService implements SdsLocaleService {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultSdsLocaleService.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    private ResourceResolver resourceResolver;

    @Override
    public List<SdsLocale> getSdsLocales() {
        List<SdsLocale> sdsLocales = new ArrayList<>();
        try {
            Session session = resourceResolver.adaptTo(Session.class);
            Node parentNode = session.getNode(LOCALES_PATH);
            NodeIterator nodeIterator = parentNode.getNodes();
            while (nodeIterator.hasNext()) {
                Node node = nodeIterator.nextNode();
                SdsLocale locale = SdsLocale.fromNode(node);
                sdsLocales.add(locale);
            }
        } catch (Exception e) {
            // log exception or handle as needed
            e.printStackTrace();
        }
        return sdsLocales;
    }

    @Activate
    public void activate() {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "sdsLocaleService");
            resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
        } catch (LoginException  e) {
            LOG.error("Failed to obtain a service resource resolver for SDS Locale Service", e);
        }
    }

    @Deactivate
    public void deactivate() {
        if (resourceResolver != null) {
            resourceResolver.close();
        }
    }

    public ResourceResolverFactory getResourceResolverFactory() {
        return resourceResolverFactory;
    }

    public void setResourceResolverFactory(ResourceResolverFactory resourceResolverFactory) {
        this.resourceResolverFactory = resourceResolverFactory;
    }

    public ResourceResolver getResourceResolver() {
        return resourceResolver;
    }

    public void setResourceResolver(ResourceResolver resourceResolver) {
        this.resourceResolver = resourceResolver;
    }
}