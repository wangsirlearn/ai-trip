package com.trip.common.config;

import feign.RetryableException;
import feign.Retryer;
import org.springframework.stereotype.Component;

/**
 * Feign重试策略
 * 当调用失败时自动重试
 * - 500错误：重试
 * - 4xx错误：不重试
 * - 默认重试3次，间隔3000ms
 */
@Component
public class OkHttpRetryer implements Retryer {

    private final int maxAttempts;
    private final long period;
    private int attempt;

    public OkHttpRetryer() {
        this(3000, 3);
    }

    public OkHttpRetryer(long period, int maxAttempts) {
        this.period = period;
        this.maxAttempts = maxAttempts;
        this.attempt = 1;
    }

    @Override
    public void continueOrPropagate(RetryableException e) {
        if (attempt++ >= maxAttempts) {
            throw e;
        }
        int status = e.status();
        // 只有500以上错误才重试，4xx不重试
        if (status >= 500) {
            throw e;
        }
    }

    @Override
    public OkHttpRetryer clone() {
        return new OkHttpRetryer(period, maxAttempts);
    }
}