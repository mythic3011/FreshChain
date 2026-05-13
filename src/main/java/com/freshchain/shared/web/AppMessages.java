package com.freshchain.shared.web;

public final class AppMessages {
    private static final String TEMPLATE_MISSING_REQUIRED_FIELD = "Missing required field: %s";
    private static final String TEMPLATE_INVALID_FIELD_VALUE = "Invalid value for field: %s";
    private static final String TEMPLATE_INVALID_FIELD_FORMAT = "Invalid format for field: %s";
    private static final String TEMPLATE_MISSING_REQUIRED_INFO = "Missing required information for %s %s.";
    private static final String TEMPLATE_FAILED_TO = "Failed to %s.";
    private static final String TEMPLATE_UNABLE_TO = "Unable to %s";

    private AppMessages() {
    }

    public static final String RESERVATION_CREATED = "Reservation created";
    public static final String RESERVATION_CREATE_FAILED = "Failed to create reservation.";
    public static final String UNEXPECTED_SERVER_ERROR = "Unexpected server error";
    public static final String UNSUPPORTED_ACTION = "Unsupported action";
    public static final String UNSUPPORTED_ACTION_DOT = "Unsupported action.";
    public static final String UNSUPPORTED_ACTION_POST_DELETE = "Use POST for delete.";
    public static final String ACTION_EXECUTION_FAILED = "Action execution failed";
    public static final String INVALID_QUANTITY = "Invalid quantity";
    public static final String MISSING_CITY_CREATE_INFO = missingRequiredInfo("city", "creation");
    public static final String MISSING_CITY_UPDATE_INFO = missingRequiredInfo("city", "update");
    public static final String MISSING_SHOP_CREATE_INFO = missingRequiredInfo("shop", "creation");
    public static final String MISSING_SHOP_UPDATE_INFO = missingRequiredInfo("shop", "update");
    public static final String MISSING_WAREHOUSE_CREATE_INFO = missingRequiredInfo("warehouse", "creation");
    public static final String MISSING_WAREHOUSE_UPDATE_INFO = missingRequiredInfo("warehouse", "update");
    public static final String USER_DELETE_FAILED = failedTo("delete user");
    public static final String USER_CREATE_FAILED = "Failed to add user. Username may already exist.";
    public static final String USER_UPDATE_FAILED = failedTo("update user");
    public static final String BORROW_REQUEST_CREATE_FAILED = unableTo("create borrow request");
    public static final String RESERVATION_ERROR_PREFIX = "Error: ";

    public static String missingRequiredField(String fieldName) {
        return TEMPLATE_MISSING_REQUIRED_FIELD.formatted(fieldName);
    }

    public static String invalidFieldValue(String fieldName) {
        return TEMPLATE_INVALID_FIELD_VALUE.formatted(fieldName);
    }

    public static String invalidFieldFormat(String fieldName) {
        return TEMPLATE_INVALID_FIELD_FORMAT.formatted(fieldName);
    }

    public static String prefixedError(String detail) {
        return RESERVATION_ERROR_PREFIX + detail;
    }

    public static String missingRequiredInfo(String subject, String operation) {
        return TEMPLATE_MISSING_REQUIRED_INFO.formatted(subject, operation);
    }

    public static String failedTo(String action) {
        return TEMPLATE_FAILED_TO.formatted(action);
    }

    public static String unableTo(String action) {
        return TEMPLATE_UNABLE_TO.formatted(action);
    }
}
