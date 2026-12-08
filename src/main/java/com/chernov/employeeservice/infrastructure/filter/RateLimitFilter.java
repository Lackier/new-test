package com.chernov.employeeservice.infrastructure.filter;

import com.chernov.employeeservice.api.dto.exception.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Simple in-memory fixed-window rate limiter, keyed by client IP — no external dependency,
 * same pattern as RequestSizeLimitFilter. One process/instance only (doesn't share state across
 * replicas) and the per-IP map is never evicted, so it's a reasonable fit for this project's
 * scale but not a drop-in for a multi-instance deployment (would need a shared store like Redis).
 */
@Component
@Order(2)
public class RateLimitFilter implements Filter {

    private final ObjectMapper objectMapper;
    private final int maxRequestsPerWindow;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Window> windowsByClient = new ConcurrentHashMap<>();

    public RateLimitFilter(ObjectMapper objectMapper,
                            @Value("${app.rate-limit.max-requests:60}") int maxRequestsPerWindow,
                            @Value("${app.rate-limit.window-seconds:60}") long windowSeconds) {
        this.objectMapper = objectMapper;
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowMillis = windowSeconds * 1000;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        Window window = windowsByClient.computeIfAbsent(httpRequest.getRemoteAddr(), key -> new Window());
        if (!window.tryConsume(windowMillis, maxRequestsPerWindow)) {
            writeTooManyRequests(httpRequest, httpResponse);
            return;
        }
        chain.doFilter(request, response);
    }

    private void writeTooManyRequests(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ApiError error = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(TOO_MANY_REQUESTS.value())
                .error(TOO_MANY_REQUESTS.getReasonPhrase())
                .message(String.format("Rate limit exceeded: max %d requests per %d ms", maxRequestsPerWindow, windowMillis))
                .path(request.getRequestURI())
                .requestId(MDC.get(CorrelationIdFilter.MDC_KEY))
                .build();

        response.setStatus(TOO_MANY_REQUESTS.value());
        response.setContentType(APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }

    private static final class Window {
        private long windowStart = System.currentTimeMillis();
        private final AtomicInteger count = new AtomicInteger(0);

        synchronized boolean tryConsume(long windowMillis, int max) {
            long now = System.currentTimeMillis();
            if (now - windowStart >= windowMillis) {
                windowStart = now;
                count.set(0);
            }
            return count.incrementAndGet() <= max;
        }
    }
}
