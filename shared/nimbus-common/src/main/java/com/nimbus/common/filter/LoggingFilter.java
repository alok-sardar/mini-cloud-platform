package com.nimbus.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
public class LoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);
    private static final String TRACE_ID = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String traceId = request.getHeader(TRACE_ID);
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        response.setHeader(TRACE_ID, traceId);

        Instant start = Instant.now();
        String endpoint = request.getRequestURI();

        try {
            MDC.put(TRACE_ID, traceId);
            filterChain.doFilter(request, response);
        } finally {
            Instant finish = Instant.now();
            long duration = finish.toEpochMilli() - start.toEpochMilli();
            int status = response.getStatus();

            logger.info("trace_id={}, timestamp={}, endpoint={}, status={}, duration={}ms",
                    traceId, start, endpoint, status, duration);
            MDC.remove(TRACE_ID);
        }
    }
}
