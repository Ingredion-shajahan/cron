package com.ingredion.core.services.taxonomy.services.impl;

import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.cq.dam.cfm.ContentFragmentException;
import com.adobe.cq.dam.cfm.FragmentTemplate;
import com.day.cq.commons.jcr.JcrUtil;
import com.ingredion.core.services.enums.TaxonomyItemType;
import com.ingredion.core.services.sharepoint.IngredionSharePointService;
import com.ingredion.core.services.taxonomy.models.*;
import com.ingredion.core.services.taxonomy.services.TaxonomyManager;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.jcr.resource.api.JcrResourceConstants;
import org.osgi.service.component.annotations.*;

import javax.jcr.Node;
import javax.jcr.Session;
import javax.jcr.RepositoryException;
import javax.jcr.NamespaceRegistry;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.ingredion.core.services.constants.IngredionImporterConstants.*;

@Component(
        service = TaxonomyManager.class,
        immediate = true,
        property = {
                "label=Ingredion TaxonomyManager Service"
        }
)
public class DefaultTaxonomyManager implements TaxonomyManager {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultTaxonomyManager.class);

    @Reference
    private ResourceResolverFactory resourceResolverFactory;


    private final List<IngredionSharePointService> sharePointServices = new CopyOnWriteArrayList<>();
    private ResourceResolver resourceResolver;

    @Activate
    protected void activate() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "taxonomyManager");
        resourceResolver = resourceResolverFactory.getServiceResourceResolver(param);
       // checkNamespace();
    }

    @Deactivate
    protected void deactivate() {
        if (resourceResolver != null) {
            resourceResolver.close();
        }
    }

    @Reference(
            cardinality = ReferenceCardinality.MULTIPLE,
            policy = ReferencePolicy.DYNAMIC,
            service = IngredionSharePointService.class,
            bind = "bindIngredionSharePointService",
            unbind = "unbindIngredionSharePointService"
    )
    protected void bindIngredionSharePointService(IngredionSharePointService service) {
        synchronized (sharePointServices) {
            sharePointServices.add(service);
        }
    }

    protected void unbindIngredionSharePointService(IngredionSharePointService service) {
        synchronized (sharePointServices) {
            sharePointServices.remove(service);
        }
    }

   /* @Override
    public void doCreateContentFragment() throws ContentFragmentException, PersistenceException {
        String cfModelPath = "/conf/ingredion/pdp/settings/dam/cfm/models/pdp";

        FragmentTemplate fragmentTemplate = contentFragmentService.getFragmentTpl(resourceResolver, cfModelPath);
        if (fragmentTemplate == null) {
            throw new IllegalStateException("CF Model not found at " + cfModelPath);
        }

        String parentFolderPath = "/content/dam/content-fragments/pdp";
        String fragmentName = "cf-"+ System.currentTimeMillis();
        ContentFragment fragment = contentFragmentService.getOrCreateFragment(
                resourceResolver, parentFolderPath, fragmentName, fragmentTemplate);
        if (fragment == null) {
            throw new IllegalStateException("Failed to create CF");
        }

        Map<String, Object> fields = Map.of(
                "title", "This is CF title",
                "description", "This is a description."
        );
     //   contentFragmentService.populateContentFragment(resourceResolver, fragment, fragmentTemplate, fields);

        // Save changes if not handled inside your service
        resourceResolver.commit();

        LOG.info("fragment created  {}",fragment.getName());
    }*/
    @Override
    public List<Region> getRegions() {
        // Equivalent to `sharePointServices*.region` in Groovy
        return sharePointServices.stream()
                .map(IngredionSharePointService::getRegion)
                .collect(Collectors.toList());
    }

    @Override
    public List<Application> getApplications(Region region) {
        return getTaxonomyItems(region, TaxonomyItemType.APPLICATIONS).stream()
                .map(taxonomyItem -> new Application(
                        taxonomyItem.getId(),
                        taxonomyItem.getTitle(),
                        taxonomyItem.getModified()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<SubApplication> getSubApplications(Region region) {
        List<Application> applications = getApplications(region);
        return getTaxonomyItems(region, TaxonomyItemType.SUBAPPLICATIONS).stream()
                .map(taxonomyItem -> {
                    List<Application> appsForSubApp = findListItems(taxonomyItem, applications, PROPERTY_APPLICATION_IDS);
                    return new SubApplication(
                            taxonomyItem.getId(),
                            taxonomyItem.getTitle(),
                            taxonomyItem.getModified(),
                            appsForSubApp
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Attribute> getAttributes(Region region) {
        List<SubApplication> subApplications = getSubApplications(region);
        return getTaxonomyItems(region, TaxonomyItemType.ATTRIBUTES).stream()
                .map(taxonomyItem -> {
                    List<SubApplication> subAppsForAttr = findListItems(taxonomyItem, subApplications, PROPERTY_SUBAPPLICATION_IDS);
                    return new Attribute(
                            taxonomyItem.getId(),
                            taxonomyItem.getTitle(),
                            taxonomyItem.getModified(),
                            subAppsForAttr
                    );
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<DocumentType> getDocumentTypes(Region region) {
        return getTaxonomyItems(region, TaxonomyItemType.DOCUMENT_TYPES).stream()
                .map(taxonomyItem -> {
                    Map<String, Object> properties = taxonomyItem.getProperties(resourceResolver);
                    String displayName = (String) properties.getOrDefault(PROPERTY_DISPLAY_NAME, "");
                    boolean isPublic = Boolean.TRUE.equals(properties.get(PROPERTY_PUBLIC));
                    boolean isExtranet = Boolean.TRUE.equals(properties.get(PROPERTY_EXTRANET));
                    return new DocumentType(
                            taxonomyItem.getId(),
                            taxonomyItem.getTitle(),
                            taxonomyItem.getModified(),
                            null, // Placeholder for missing param
                            displayName,
                            isPublic,
                            isExtranet
                    );
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<TaxonomyItem> getTaxonomyItems(Region region, TaxonomyItemType type) {
        Node parent = getTaxonomyItemParentNode(region, type);
        List<TaxonomyItem> items = new ArrayList<>();
        try {
            for (Iterator<Node> it = parent.getNodes(); it.hasNext(); ) {
                Node node = it.next();
                items.add(new TaxonomyItem(node));
            }
        } catch (RepositoryException e) {
            LOG.error("Error getting taxonomy items", e);
        }
        return items;
    }

    @Override
    public TaxonomyItem getTaxonomyItem(Region region, TaxonomyItemType type, Integer id) {
        Node parent = getTaxonomyItemParentNode(region, type);
        try {
            if (parent.hasNode(id.toString())) {
                Node node = parent.getNode(id.toString());
                return new TaxonomyItem(node);
            }
        } catch (RepositoryException e) {
            LOG.error("Error getting taxonomy item", e);
        }
        return null;
    }

    @Override
    public DocumentType getDocumentType(Region region, String docType) {
        return getDocumentTypes(region).stream()
                .filter(documentType -> docType.equals(documentType.getDisplayName()))
                .findFirst()
                .orElse(null);
    }



    @Override
    public void commit() {
        LOG.info("Committing...");
        try {
            if (resourceResolver != null) {
                resourceResolver.commit();
            }
        } catch (org.apache.sling.api.resource.PersistenceException e) {
            LOG.error("Error committing to JCR", e);
        }
    }

    @Override
    public void revert() {
        if (resourceResolver != null) {
            resourceResolver.revert();
        }
    }

    @Override
    public void doCreateContentFragment() throws ContentFragmentException, PersistenceException {

    }

    // ----- Helper Methods -----

    private Node getTaxonomyItemParentNode(Region region, TaxonomyItemType type) {
        try {
            return JcrUtil.createPath(
                    PATH_TAXONOMY + "/" + region.getName() + "/" + type.name(),
                    JcrResourceConstants.NT_SLING_FOLDER,
                    getSession()
            );
        } catch (RepositoryException e) {
            LOG.error("Error creating/finding taxonomy item parent node", e);
            throw new RuntimeException(e);
        }
    }

    private Session getSession() {
        return resourceResolver.adaptTo(Session.class);
    }

  /*  @SuppressWarnings("unchecked")
    private void checkNamespace() throws RepositoryException {
        Session session = resourceResolver.adaptTo(Session.class);
        NamespaceRegistry registry = session.getWorkspace().getNamespaceRegistry();
        boolean hasPrefix = Arrays.asList(registry.getPrefixes()).contains(NAMESPACE_PREFIX);
        if (!hasPrefix) {
            registry.registerNamespace(NAMESPACE_PREFIX, NAMESPACE_URI);
            session.save();
        }
    }*/

    // Used for filtering associated list items by IDs read from taxonomy item property
    private <T extends ListItem> List<T> findListItems(TaxonomyItem taxonomyItem, List<T> items, String propertyName) {
        Map<String, Object> properties = taxonomyItem.getProperties(resourceResolver);
        Integer[] ids = (Integer[]) properties.get(propertyName); // May need casting, depends on your getProperties impl
        if (ids == null) {
            return Collections.emptyList();
        }
        Set<Integer> idSet = new HashSet<>(Arrays.asList(ids));
        return items.stream()
                .filter(item -> idSet.contains(item.getId()))
                .collect(Collectors.toList());
    }
}