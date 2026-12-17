
package com.retailhub.api.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER =
            "X-Correlation-ID";

    private static final String MDC_CORRELATION_ID =
            "correlationId";

    private static final Pattern VALID_CORRELATION_ID =
            Pattern.compile("^[a-zA-Z0-9._-]{1,64}$");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String correlationId = getOrCreateCorrelationId(request);

        try {
            MDC.put(MDC_CORRELATION_ID, correlationId);

            response.setHeader(
                    CORRELATION_ID_HEADER,
                    correlationId
            );

            filterChain.doFilter(request, response);

        } finally {
            MDC.remove(MDC_CORRELATION_ID);
        }
    }

    private String getOrCreateCorrelationId(
            HttpServletRequest request
    ) {
        String correlationId =
                request.getHeader(CORRELATION_ID_HEADER);

        if (correlationId != null
                && VALID_CORRELATION_ID.matcher(correlationId).matches()) {
            return correlationId;
        }

        return UUID.randomUUID().toString();
    }
}
