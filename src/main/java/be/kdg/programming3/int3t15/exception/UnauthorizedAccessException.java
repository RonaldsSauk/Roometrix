package be.kdg.programming3.int3t15.exception;

/**
 * Exception thrown when user doesn't have permission to access a resource.
 * Used for authorization failures (not authentication).
 *
 */
public class UnauthorizedAccessException extends RuntimeException {

    private final Long userId;
    private final String resourceType;
    private final Object resourceId;

    public UnauthorizedAccessException(Long userId, String resourceType, Object resourceId) {
        super(String.format("User %d is not authorized to access %s with id: %s", userId, resourceType, resourceId));
        this.userId = userId;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public UnauthorizedAccessException(String message) {
        super(message);
        this.userId = null;
        this.resourceType = null;
        this.resourceId = null;
    }

    public Long getUserId() {
        return userId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public Object getResourceId() {
        return resourceId;
    }
}

