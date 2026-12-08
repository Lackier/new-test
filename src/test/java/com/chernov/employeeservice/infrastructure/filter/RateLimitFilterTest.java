package com.chernov.employeeservice.infrastructure.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RateLimitFilterTest {

    private final RateLimitFilter filter =
            new RateLimitFilter(new ObjectMapper().registerModule(new JavaTimeModule()), 3, 60);

    @Test
    void allowsUpToTheLimitThenRejects() throws Exception {
        for (int i = 1; i <= 3; i++) {
            HttpServletRequest request = requestFrom("10.0.0.1");
            HttpServletResponse response = mock(HttpServletResponse.class);
            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(request, response, chain);

            verify(chain, times(1)).doFilter(request, response);
        }
    }

    @Test
    void rejectsOnceLimitExceeded() throws Exception {
        for (int i = 1; i <= 3; i++) {
            filter.doFilter(requestFrom("10.0.0.2"), mock(HttpServletResponse.class), mock(FilterChain.class));
        }

        HttpServletResponse response = mock(HttpServletResponse.class);
        PrintWriter writer = mock(PrintWriter.class);
        when(response.getWriter()).thenReturn(writer);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(requestFrom("10.0.0.2"), response, chain);

        verify(chain, times(0)).doFilter(any(), any());
        verify(response).setStatus(429);
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        verify(writer).write(bodyCaptor.capture());
        assertThat(bodyCaptor.getValue()).contains("\"status\":429");
    }

    @Test
    void differentClientsHaveIndependentLimits() throws Exception {
        for (int i = 1; i <= 3; i++) {
            filter.doFilter(requestFrom("10.0.0.3"), mock(HttpServletResponse.class), mock(FilterChain.class));
        }

        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(requestFrom("10.0.0.4"), response, chain);

        verify(chain, times(1)).doFilter(any(), any());
    }

    private HttpServletRequest requestFrom(String ip) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn(ip);
        return request;
    }
}
