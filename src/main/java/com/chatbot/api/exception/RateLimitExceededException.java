package com.chatbot.api.exception;

public class RateLimitExceededException extends RuntimeException {

    private final int requestsPerMinute;

    public RateLimitExceededException(int requestsPerMinute) {
        super("Rate limit exceeded. Maximum " + requestsPerMinute + " requests per minute.");
        this.requestsPerMinute = requestsPerMinute;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }
}
