package com.discuss.discuss.exception.community;

import org.springframework.http.HttpStatus;

public enum CommunityErrorCode {
    COMMUNITY_LOCKED(HttpStatus.FORBIDDEN, "This community is locked"),
    JOIN_REQUEST_NOT_FOUND(HttpStatus.NOT_FOUND, "Join request not found"),
    JOIN_REQUEST_ALREADY_REVIEWED(HttpStatus.CONFLICT, "Join request is already closed"),
    JOIN_REQUESTS_PRIVATE_ONLY(HttpStatus.FORBIDDEN, "Join requests are not enabled for this community"),

    CATEGORY_ALREADY_EXISTS(HttpStatus.CONFLICT, "Category name or slug already exists"),
    CATEGORY_IN_USE(HttpStatus.CONFLICT, "Category is still used by a community"),

    // =========================
    // 400 - Bad Request
    // =========================

    INVALID_STATUS(
            HttpStatus.BAD_REQUEST,
            "Invalid community status"
    ),

    COMMUNITY_NAME_RESERVED(
            HttpStatus.BAD_REQUEST,
            "This community name is reserved"
    ),

    OWNER_CANNOT_LEAVE(
            HttpStatus.BAD_REQUEST,
            "The owner must transfer ownership before leaving the community"
    ),

    INVALID_ROLE_CHANGE(
            HttpStatus.BAD_REQUEST,
            "This role change is not allowed"
    ),

    // =========================
    // 403 - Forbidden
    // =========================

    COMMUNITY_NOT_ACTIVE(
            HttpStatus.FORBIDDEN,
            "This community is not active"
    ),

    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "You do not have permission to perform this action"
    ),

    ACTIVE_MEMBERSHIP_REQUIRED(
            HttpStatus.FORBIDDEN,
            "You are not an active member"
    ),

    COMMENT_PERMISSION_DENIED(
            HttpStatus.FORBIDDEN,
            "Commenting is not allowed"
    ),

    MODERATOR_OR_OWNER_REQUIRED(
            HttpStatus.FORBIDDEN,
            "Moderator or Owner permission required"
    ),

    OWNER_REQUIRED(
            HttpStatus.FORBIDDEN,
            "Owner permission required"
    ),

    COMMUNITY_PRIVATE(
            HttpStatus.FORBIDDEN,
            "This community is private"
    ),

    MEMBER_BANNED(
            HttpStatus.FORBIDDEN,
            "You are banned from this community"
    ),

    MEMBER_KICKED(
            HttpStatus.FORBIDDEN,
            "You were removed from this community and cannot rejoin"
    ),

    // =========================
    // 404 - Not Found
    // =========================

    COMMUNITY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Community not found"
    ),

    COMMUNITY_INFORMATION_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Community information not found"
    ),

    CATEGORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Category not found"
    ),

    MEMBER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Member not found in this community"
    ),

    // =========================
    // 409 - Conflict
    // =========================

    COMMUNITY_NAME_TAKEN(
            HttpStatus.CONFLICT,
            "Community name already exists"
    ),

    MODERATOR_NOT_FOUND(HttpStatus.CONFLICT,
            "User is not a moderator of this community"),

    ALREADY_MEMBER(
            HttpStatus.CONFLICT,
            "You are already a member of this community"
    ),

    NOT_A_MEMBER(
            HttpStatus.CONFLICT,
            "You are not a member of this community"
    ),

    COMMUNITY_LIMIT_REACHED(
            HttpStatus.CONFLICT,
            "You have reached the maximum number of communities you can create"
    );

    private final HttpStatus status;
    private final String defaultMessage;

    CommunityErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
