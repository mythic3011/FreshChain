package com.freshchain.shared.web.api;

public record AuthLoginRequest(String providerId, String username, String password) {
}
