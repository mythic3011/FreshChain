package com.freshchain.shared.web.api;

public record EntityIdentity(
        String id,
        String name,
        String displayName,
        String displayContext,
        String type,
        String city,
        String country,
        String parent
) {
}
