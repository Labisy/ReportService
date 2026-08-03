package ru.stepchenkov._util.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@Order(99)
@RequiredArgsConstructor
public class RqRsAuditFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        SecurityContext context = SecurityContextHolder.getContext();
        String url = sanitize(getRequestUrl(request));

        if (context == null || context.getAuthentication() == null) {
            filterChain.doFilter(request, response);
        } else {
            log.info("[AUDIT] >>> {}:{}", request.getMethod(), url);
            filterChain.doFilter(request, response);
            log.info("[AUDIT] <<< {} for {}", response.getStatus(), url);
        }
    }

    private String sanitize(String value) {
        if (value == null) return "null";
        String cleaned = value
                .replaceAll("[\r\n\t]", "_")
                .replaceAll("[\\p{Cntrl}]", "_")
                .replaceAll("%0[aAdD]", "_");
        return cleaned.length() > 255 ? cleaned.substring(0, 255) + "...[truncated]" : cleaned;
    }

    private String getRequestUrl(HttpServletRequest rq) {
        String requestURI = rq.getRequestURI();
        String queryString = rq.getQueryString();
        if (Objects.isNull(queryString)) return requestURI;

        String truncatedQueryValues = truncatedQueryValues(queryString, 10);
        return requestURI + "?" + truncatedQueryValues;
    }

    private String truncatedQueryValues(String query, int maxValueLength) {
        return Arrays.stream(query.split("&"))
                .map(pair -> {
                    int eqIdx = pair.indexOf('=');
                    if (eqIdx == -1) return pair;

                    String key = pair.substring(0, eqIdx);
                    String value = pair.substring(eqIdx + 1);
                    String truncated = value.length() > maxValueLength
                            ? value.substring(0, maxValueLength) + "..."
                            : value;
                    return key + "=" + truncated;
                })
                .collect(Collectors.joining("&"));
    }
}
