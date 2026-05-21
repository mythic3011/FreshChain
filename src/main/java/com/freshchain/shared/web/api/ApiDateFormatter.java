package com.freshchain.shared.web.api;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ApiDateFormatter {
    private ApiDateFormatter() {
    }

    public static String toApiString(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate().toString();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant().toString();
        }
        if (value instanceof java.util.Date date) {
            return date.toInstant().toString();
        }
        if (value instanceof LocalDate localDate) {
            return localDate.toString();
        }
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime.toString();
        }
        return value.toString();
    }
}
