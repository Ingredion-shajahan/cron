package com.ingredion.core.workflow;

import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.distribution.DistributionResponse;

/**
 * The interface for the Content Distribution Service, which handles the publishing and unpublishing of content.
 * This service provides methods for distributing content to the specified publish agent and unpublishing content
 * when necessary. It allows the system to manage content distribution efficiently.
 */
public interface ContentDistributionService {

    /**
     * Publishes content to a specified publish agent.
     * This method is typically used for pushing content to remote systems or for triggering workflows
     * that make content available on other platforms (e.g., brand portal, CDN, etc.).
     *
     * @param resourceResolver the {@link ResourceResolver} instance, used for accessing resources in the repository
     *                         and interacting with the Sling API. This is necessary for resolving the paths of assets
     *                         or content that needs to be published.
     * @param isDeep           a boolean flag that determines whether the distribution should be deep (i.e., include
     *                         child resources). If set to true, the content at the provided paths will be recursively
     *                         distributed, otherwise only the specified resources will be distributed.
     * @param publishAgent     the name of the publish agent responsible for the distribution. This identifies the
     *                         target system or service to which the content is to be pushed (e.g., a brand portal,
     *                         CDN, or other remote systems).
     * @param payLoadPath      the paths to the content or assets that need to be published. These can represent
     *                         one or more content paths, which will be distributed based on the `isDeep` flag.
     *                         The paths must be valid in the repository.
     * @return a {@link DistributionResponse} object containing the result of the publishing operation. This response
     *         will contain details such as the state of the distribution and any error messages if applicable.
     */
    void publishContent(
        ResourceResolver resourceResolver, boolean isDeep, String publishAgent, String... payLoadPath);

    /**
     * Unpublishes content from a specified publish agent.
     * This method is used to remove previously distributed content from remote systems or platforms,
     * ensuring that content is no longer accessible or visible to external services or users.
     *
     * @param resourceResolver the {@link ResourceResolver} instance, which is used to access the repository and
     *                         interact with the Sling API to resolve the paths of the content or assets to be
     *                         unpublished.
     * @param publishAgent     the name of the publish agent that manages the unpublishing of content. This identifies
     *                         the target system from which the content will be removed.
     * @param payLoadPath      the paths to the content or assets that need to be unpublished. These can represent
     *                         one or more content paths, which will be removed from the specified publish agent.
     *                         The paths must be valid in the repository.
     */
    void unPublishContent(ResourceResolver resourceResolver, String publishAgent, String... payLoadPath);
}
