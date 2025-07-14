package com.ingredion.core.workflow;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.distribution.DistributionRequest;
import org.apache.sling.distribution.DistributionRequestType;
import org.apache.sling.distribution.DistributionResponse;
import org.apache.sling.distribution.Distributor;
import org.apache.sling.distribution.SimpleDistributionRequest;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * The implementation of the ContentDistributionService interface, providing methods for publishing and unpublishing content.
 * This service interacts with the Sling Distribution framework to perform distribution requests such as adding content
 * (publishing) or removing content (unpublishing) from the specified publish agent.
 * <p>
 * The implementation uses the {@link Distributor} to distribute content requests to the appropriate agent.
 */
@Component(immediate = true, service = ContentDistributionService.class)
public class ContentDistributionServiceImpl implements ContentDistributionService {

  // Reference to the Distributor service for distributing content
  @Reference
  private Distributor distributor;

  /**
   * {@inheritDoc}
   * <p>
   * This method creates a distribution request to publish content (i.e., add content to the publish agent) by sending
   * the provided asset paths to the specified publish agent.
   * 
   * @param resourceResolver the {@link ResourceResolver} instance used to resolve content from the repository.
   *                         It is used to identify the resources to be published.
   * @param isDeep           a boolean flag that indicates whether the distribution should be deep (i.e., include child
   *                         resources) or shallow (only the specified paths).
   * @param publishAgent     the name of the publish agent that will handle the distribution request. This agent
   *                         represents the target destination (e.g., a brand portal, CDN, etc.).
   * @param payLoadPaths     the paths of the content or assets to be published. These are the resources that will
   *                         be included in the distribution request.
   */
  @Override
  public void publishContent(
      ResourceResolver resourceResolver, boolean isDeep, String publishAgent, String... payLoadPaths) {
    for (String payLoadPath : payLoadPaths) {
      // Create a distribution request for adding content (publishing)
      DistributionRequest distributionRequest = new SimpleDistributionRequest(
          DistributionRequestType.ADD, isDeep, payLoadPath);
      distributor.distribute(publishAgent, resourceResolver, distributionRequest);
    }
    
  }

  /**
   * {@inheritDoc}
   * <p>
   * This method creates a distribution request to unpublish content (i.e., remove content from the publish agent) by
   * sending the provided asset paths to the specified publish agent to delete them.
   * 
   * @param resourceResolver the {@link ResourceResolver} instance used to resolve content from the repository.
   *                         It is used to identify the resources to be unpublished.
   * @param publishAgent     the name of the publish agent that will handle the unpublish request. This agent
   *                         represents the target destination from which the content will be removed.
   * @param payLoadPaths     the paths of the content or assets to be unpublished. These are the resources that will
   *                         be removed from the distribution.
   */
  @Override
  public void unPublishContent(ResourceResolver resourceResolver, String publishAgent, String... payLoadPaths) {
    
    // Create a distribution request for deleting content (unpublishing)
    DistributionRequest distributionRequest = new SimpleDistributionRequest(
        DistributionRequestType.DELETE, false, payLoadPaths);
    
    // Distribute the unpublish request
    distributor.distribute(publishAgent, resourceResolver, distributionRequest);
  }
}
