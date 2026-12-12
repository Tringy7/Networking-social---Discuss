package com.discuss.discuss.exception.follow;

import org.springframework.http.HttpStatus;

public enum FollowErrorCode {
    INVALID_FOLLOW_TARGET(HttpStatus.BAD_REQUEST, "You cannot follow yourself"),
    FOLLOW_TARGET_NOT_FOUND(HttpStatus.NOT_FOUND, "User to follow was not found or is inactive");

    private final HttpStatus status;
    private final String defaultMessage;

    FollowErrorCode(HttpStatus status, String defaultMessage) {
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
