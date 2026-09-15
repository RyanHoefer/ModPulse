package com.modpulse.modpulse.service;

public final class RequestValidation {
    private RequestValidation() {}

    public static void validate(String query, int page, int size) {
        if (query != null && query.length() > 200) {
            throw new IllegalArgumentException("query must be at most 200 characters");
        }
        if (page < 0 || page > 10000 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be 0-10000 and size must be 1-100");
        }
    }
}
