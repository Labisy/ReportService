package ru.stepchenkov.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

@Slf4j
@Component
@Order(99)
@RequiredArgsConstructor
public class RqRsAuditFilter extends OncePerRequestFilter {

    private static final int MAX_PARAM_VALUE_LENGTH = 20;
    private static final int MAX_PARAM_NAME_LENGTH = 100;
    private static final int MAX_URI_LENGTH = 500;
    private static final int MAX_METHOD_LENGTH = 10;
    private static final int MAX_IP_LENGTH = 64;
    private static final int MAX_LOGGED_PARAMS = 50;
    private static final int MAX_VALUES_PER_PARAM = 10;
    private static final int MAX_JSON_LOG_LENGTH = 16_384;
    private static final Set<String> SENSITIVE_NAME_PARTS = Set.of(
            "password",
            "passwd",
            "pwd",
            "secret",
            "token",
            "accesstoken",
            "refreshtoken",
            "authorization",
            "cookie",
            "session",
            "credential",
            "apikey",
            "xapikey"
    );

    private final ObjectMapper objectMapper;

    private static boolean isSensitive(String name) {
        String normalized = normalizeForSensitiveCheck(name);
        if (normalized.isEmpty()) return false;

        return SENSITIVE_NAME_PARTS.stream()
                .anyMatch(normalized::contains);
    }

    private static String normalizeForSensitiveCheck(String input) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(MAX_PARAM_NAME_LENGTH);

        int written = 0;
        int index = 0;
        int length = input.length();
        while (index < length && written < MAX_PARAM_NAME_LENGTH) {
            int codePoint = input.codePointAt(index);
            int charCount = Character.charCount(codePoint);

            index += charCount;
            if (isUnsafeForLog(codePoint)) continue;
            if (!Character.isLetterOrDigit(codePoint)) continue;

            int lower = Character.toLowerCase(codePoint);
            sb.appendCodePoint(lower);
            written++;
        }

        return sb.toString();
    }

    static String safe(String input, int maxCodePoints) {
        if (input == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(input.length(), maxCodePoints + 1));

        int written = 0;
        int index = 0;
        int length = input.length();
        while (index < length && written < maxCodePoints) {
            int codePoint = input.codePointAt(index);
            int charCount = Character.charCount(codePoint);

            if (isUnsafeForLog(codePoint)) {
                sb.append('_');
            } else {
                sb.appendCodePoint(codePoint);
            }
            written++;
            index += charCount;
        }

        if (index < length) {
            sb.append('…');
        }
        return sb.toString();
    }

    private static boolean isUnsafeForLog(int codePoint) {
        if (!Character.isValidCodePoint(codePoint)) return true;
        if (Character.isISOControl(codePoint)) return true;

        int type = Character.getType(codePoint);
        return type == Character.CONTROL
                || type == Character.FORMAT
                || type == Character.SURROGATE
                || type == Character.PRIVATE_USE
                || type == Character.UNASSIGNED;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {
        long start = System.currentTimeMillis();
        logRequest(request);

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info(
                    "Audit response: method={} path={} status={} durationMs={}",
                    safe(request.getMethod(), MAX_METHOD_LENGTH),
                    safe(request.getRequestURI(), MAX_URI_LENGTH),
                    response.getStatus(),
                    duration
            );
        }
    }

    private void logRequest(HttpServletRequest request) {
        String paramsJson = safeParamsAsJson(request);
        log.info(
                "Audit request: method={} path={} client={} params={}",
                safe(request.getMethod(), MAX_METHOD_LENGTH),
                safe(request.getRequestURI(), MAX_URI_LENGTH),
                safe(request.getRemoteAddr(), MAX_IP_LENGTH),
                paramsJson
        );
    }

    private String safeParamsAsJson(HttpServletRequest request) {
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (parameterMap.isEmpty()) return "{}";

        Map<String, Object> result = new LinkedHashMap<>();
        int loggedParams = 0;

        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (loggedParams >= MAX_LOGGED_PARAMS) {
                result.put("_warning", "too many parameters, rest omitted");
                result.put("_parameterCount", parameterMap.size());
                break;
            }

            String rawName = entry.getKey();
            String safeName = safe(rawName, MAX_PARAM_NAME_LENGTH);

            if (isSensitive(rawName)) {
                result.put(safeName, "***");
                loggedParams++;
                continue;
            }

            String[] values = entry.getValue();
            if (values == null) {
                result.put(safeName, "");
            } else if (values.length == 1) {
                result.put(safeName, safe(values[0], MAX_PARAM_VALUE_LENGTH));
            } else {
                List<String> safeValues = new ArrayList<>();
                int limit = Math.min(values.length, MAX_VALUES_PER_PARAM);

                for (int i = 0; i < limit; i++) {
                    safeValues.add(safe(values[i], MAX_PARAM_VALUE_LENGTH));
                }

                if (values.length > limit) {
                    safeValues.add("... " + (values.length - limit) + " more values omitted");
                }
                result.put(safeName, safeValues);
            }
            loggedParams++;
        }

        try {
            String json = objectMapper.writeValueAsString(result);
            if (json.length() > MAX_JSON_LOG_LENGTH) {
                return "{\"_warning\":\"audit log truncated\"}";
            }

            return json;
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
