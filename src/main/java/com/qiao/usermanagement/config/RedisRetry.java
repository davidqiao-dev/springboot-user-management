package com.qiao.usermanagement.config;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class RedisRetry {
    private static final int MAX_ATTEMPTS = 3; // 包含第一次
    private static final long BASE_DELAY_MS = 50;
    private static final long MAX_DELAY_MS = 500;

    private RedisRetry() {
    }

    public static <T> T execute(Supplier<T> read, Predicate<T> success) {
        for (int attempt = 1; ; attempt++) {
            long delayMs = computeDelayMs(attempt);
            try {
                T result = read.get();
                if (success == null || !success.test(result)) {
                    Thread.sleep(delayMs);

                }
                return result;
            } catch (RuntimeException e) {
                if (attempt >= MAX_ATTEMPTS || !isRetryable(e)) {
                    throw e;
                }

                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Redis 重试等待被中断", interrupted);
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Redis 重试等待被中断", interrupted);
            }
        }
    }

    private static boolean isRetryable(Throwable error) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof TransientDataAccessException
                    || t instanceof DataAccessResourceFailureException) {
                return true;
            }

            // 某些客户端超时异常可能被包装在 Spring 异常中
            String name = t.getClass().getName();
            if (name.equals("io.lettuce.core.RedisCommandTimeoutException")
                    || name.equals("io.lettuce.core.RedisConnectionException")) {
                return true;
            }
        }
        return false;
    }

    private static long computeDelayMs(int attempt) {
        long cap = BASE_DELAY_MS;
        for (int i = 1; i < attempt && cap < MAX_DELAY_MS; i++) {
            cap = Math.min(MAX_DELAY_MS, cap * 2);
        }
        long delayMs = ThreadLocalRandom.current().nextLong(cap + 1);
        return Math.min(delayMs, MAX_DELAY_MS);
    }


}