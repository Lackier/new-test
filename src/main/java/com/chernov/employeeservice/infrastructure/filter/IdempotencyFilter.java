package com.chernov.employeeservice.infrastructure.filter;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Opt-in idempotency for POST /v1/employees: a client that sends the same Idempotency-Key
 * header on a retried request (e.g. after a timeout where it's unsure whether the first attempt
 * landed) gets back the exact same response instead of creating a duplicate batch of employees.
 * Responses are only cached below 500 - a 5xx is treated as transient, so a retry with the same
 * key is allowed to actually try again rather than replaying a server error forever.
 * In-memory only and never evicted, same trade-off already made for RateLimitFilter: fine at
 * this project's scale, not multi-instance-safe and would leak memory under sustained unique-key
 * traffic in a long-running real deployment.
 */
@Component
@Order(3)
public class IdempotencyFilter implements Filter {

    private static final String HEADER_NAME = "Idempotency-Key";
    private static final String IDEMPOTENT_PATH = "/v1/employees";

    private final ConcurrentHashMap<String, CachedResponse> responsesByKey = new ConcurrentHashMap<>();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String idempotencyKey = httpRequest.getHeader(HEADER_NAME);
        if (!isEligible(httpRequest, idempotencyKey)) {
            chain.doFilter(request, response);
            return;
        }

        CachedResponse cached = responsesByKey.get(idempotencyKey);
        if (cached != null) {
            cached.replay(httpResponse);
            return;
        }

        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);
        chain.doFilter(request, wrappedResponse);

        if (wrappedResponse.getStatus() < 500) {
            responsesByKey.put(idempotencyKey, CachedResponse.capture(wrappedResponse));
        }
        wrappedResponse.copyBodyToResponse();
    }

    private boolean isEligible(HttpServletRequest request, String idempotencyKey) {
        return "POST".equalsIgnoreCase(request.getMethod())
                && IDEMPOTENT_PATH.equals(request.getRequestURI())
                && StringUtils.hasText(idempotencyKey);
    }

    private static final class CachedResponse {
        private final int status;
        private final byte[] body;
        private final String contentType;

        private CachedResponse(int status, byte[] body, String contentType) {
            this.status = status;
            this.body = body;
            this.contentType = contentType;
        }

        static CachedResponse capture(ContentCachingResponseWrapper response) {
            return new CachedResponse(response.getStatus(), response.getContentAsByteArray(), response.getContentType());
        }

        void replay(HttpServletResponse response) throws IOException {
            response.setStatus(status);
            if (contentType != null) {
                response.setContentType(contentType);
            }
            response.getOutputStream().write(body);
        }
    }
}
