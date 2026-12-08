package com.chernov.employeeservice.infrastructure.filter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class IdempotencyFilterTest {

    private final IdempotencyFilter filter = new IdempotencyFilter();

    private static final FilterChain CREATES_EMPLOYEE = (req, res) -> {
        HttpServletResponse httpResponse = (HttpServletResponse) res;
        httpResponse.setStatus(201);
        httpResponse.setContentType("application/json");
        httpResponse.getWriter().write("{\"id\":1}");
    };

    @Test
    void sameKeyOnRetry_returnsCachedResponseWithoutInvokingChainAgain() throws Exception {
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        filter.doFilter(postRequestWithKey("key-1"), firstResponse, CREATES_EMPLOYEE);

        assertThat(firstResponse.getStatus()).isEqualTo(201);
        assertThat(firstResponse.getContentAsString()).isEqualTo("{\"id\":1}");

        MockHttpServletResponse retryResponse = new MockHttpServletResponse();
        FilterChain chainThatMustNotRun = (req, res) -> fail("chain must not run on an idempotent replay");

        filter.doFilter(postRequestWithKey("key-1"), retryResponse, chainThatMustNotRun);

        assertThat(retryResponse.getStatus()).isEqualTo(201);
        assertThat(retryResponse.getContentAsString()).isEqualTo("{\"id\":1}");
    }

    @Test
    void differentKeys_eachInvokeTheChainIndependently() throws Exception {
        AtomicInteger invocationCount = new AtomicInteger();
        FilterChain countingChain = (req, res) -> {
            invocationCount.incrementAndGet();
            CREATES_EMPLOYEE.doFilter(req, res);
        };

        filter.doFilter(postRequestWithKey("key-A"), new MockHttpServletResponse(), countingChain);
        filter.doFilter(postRequestWithKey("key-B"), new MockHttpServletResponse(), countingChain);

        assertThat(invocationCount.get()).isEqualTo(2);
    }

    @Test
    void withoutIdempotencyKeyHeader_alwaysInvokesChain() throws Exception {
        AtomicInteger invocationCount = new AtomicInteger();
        FilterChain countingChain = (req, res) -> {
            invocationCount.incrementAndGet();
            CREATES_EMPLOYEE.doFilter(req, res);
        };
        MockHttpServletRequest requestWithoutKey = new MockHttpServletRequest("POST", "/v1/employees");

        filter.doFilter(requestWithoutKey, new MockHttpServletResponse(), countingChain);
        filter.doFilter(requestWithoutKey, new MockHttpServletResponse(), countingChain);

        assertThat(invocationCount.get()).isEqualTo(2);
    }

    @Test
    void serverErrorResponse_isNotCached_soRetryInvokesChainAgain() throws Exception {
        FilterChain failsWithServerError = (req, res) -> ((HttpServletResponse) res).setStatus(500);

        filter.doFilter(postRequestWithKey("key-retry-on-error"), new MockHttpServletResponse(), failsWithServerError);

        AtomicInteger invocationCount = new AtomicInteger();
        FilterChain countingChain = (req, res) -> {
            invocationCount.incrementAndGet();
            CREATES_EMPLOYEE.doFilter(req, res);
        };
        filter.doFilter(postRequestWithKey("key-retry-on-error"), new MockHttpServletResponse(), countingChain);

        assertThat(invocationCount.get()).isEqualTo(1);
    }

    private MockHttpServletRequest postRequestWithKey(String key) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/employees");
        request.addHeader("Idempotency-Key", key);
        return request;
    }
}
