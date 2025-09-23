package com.taitly.weatherapp.controller.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.regex.Pattern;

@Slf4j
public class SearchPageInterceptor implements HandlerInterceptor {
    private static final int MAX_QUERY_LENGTH = 100;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String rawQuery = request.getParameter("query");
        log.info("Raw search query received: '{}'", rawQuery);

        if (rawQuery == null || rawQuery.isBlank()) {
            log.info("Query is null or blank; normalizing to empty string.");
            rawQuery = "";
        }

        String query = removeMultipleSpaces(rawQuery);

        if (!isQueryValid(query)) {
            log.warn("Query '{}' failed character validation and was replaced by empty string", query);
            query = "";
        } else if (!isQueryLengthValid(query)) {
            log.warn("Query '{}' failed length check and was replaced by empty string", query);
            query = "";
        } else if (query.isBlank()) {
            log.warn("Query is blank after trimming and normalization; replaced by empty string.");
            query = "";
        }

        request.setAttribute("queryAttribute", query);
        log.info("Normalized search query set as request attribute: '{}'", query);

        return true;
    }

    private String removeMultipleSpaces(String rawQuery) {
        return rawQuery.replaceAll("\\s{2,}", " ").trim();
    }

    private boolean isQueryLengthValid(String query) {
        return query.length() <= MAX_QUERY_LENGTH;
    }

    private boolean isQueryValid(String query) {
        String regex = "^[a-zA-Z\\u0410-\\u044F0-9\\s'.,()\\-]+$";
        Pattern pattern = Pattern.compile(regex, Pattern.UNICODE_CHARACTER_CLASS);
        return pattern.matcher(query).matches();
    }
}
