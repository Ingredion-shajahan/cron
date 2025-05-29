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
import javax.jcr.RepositoryException;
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

    @Override
    public List<SdsLocale> getSdsLocales() {
        List<SdsLocale> sdsLocales = new ArrayList<>();
        ResourceResolver resolver = null;
        
        try {
            // Get a new ResourceResolver for this operation
            Map<String, Object> param = new HashMap<>();
            param.put(ResourceResolverFactory.SUBSERVICE, "sdsLocaleService");
            resolver = resourceResolverFactory.getServiceResourceResolver(param);
            
            Session session = resolver.adaptTo(Session.class);
            if (session == null) {
                LOG.error("Failed to obtain JCR session");
                return sdsLocales;
            }
            
            Node parentNode = session.getNode(LOCALES_PATH);
            if (parentNode == null) {
                LOG.error("Node not found at path: {}", LOCALES_PATH);
                return sdsLocales;
            }
            
            NodeIterator nodeIterator = parentNode.getNodes();
            while (nodeIterator.hasNext()) {
                Node node = nodeIterator.nextNode();
                SdsLocale locale = SdsLocale.fromNode(node);
                sdsLocales.add(locale);
            }
        } catch (LoginException le) {
            LOG.error("Failed to obtain resource resolver", le);
        } catch (RepositoryException re) {
            LOG.error("Repository error while retrieving SDS locales", re);
        } catch (NullPointerException e) {
            LOG.error("Null pointer error retrieving SDS locales", e);
        } catch (IllegalArgumentException e) {
            LOG.error("Illegal argument error retrieving SDS locales", e);
        } catch (IllegalStateException e) {
            LOG.error("Illegal state error retrieving SDS locales", e);
        } catch (RuntimeException e) {
            LOG.error("Runtime error retrieving SDS locales", e);
        } catch (Exception e) {
            LOG.error("Unexpected error retrieving SDS locales", e);
        } finally {
            // Always close the ResourceResolver when done
            if (resolver != null && resolver.isLive()) {
                resolver.close();
            }
        }
        return sdsLocales;
    }

    @Activate
    public void activate() {
        // No ResourceResolver initialization needed
    }

    @Deactivate
    public void deactivate() {
        // No ResourceResolver to close
    }

    public ResourceResolverFactory getResourceResolverFactory() {
        return resourceResolverFactory;
    }

    public void setResourceResolverFactory(ResourceResolverFactory resourceResolverFactory) {
        this.resourceResolverFactory = resourceResolverFactory;
    }
}
