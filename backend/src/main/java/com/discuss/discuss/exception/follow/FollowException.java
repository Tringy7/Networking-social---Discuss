package com.discuss.discuss.exception.follow;

public class FollowException extends RuntimeException {

    private final FollowErrorCode error;

    public FollowException(FollowErrorCode error) {
        super(error.getDefaultMessage());
        this.error = error;
    }

    public FollowException(FollowErrorCode error, Throwable cause) {
        super(error.getDefaultMessage(), cause);
        this.error = error;
    }

    public FollowErrorCode getError() {
        return error;
    }
}
