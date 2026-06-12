package com.github.houbb.nlp.hanzi.similar.api.ratelimit;

public class RateLimitException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RateLimitException(String message) {
        super(message);
    }

}
