package com.freshchain.shared.web;

import com.freshchain.shared.web.RoleNames;
import java.util.Set;

public final class RolePolicy {
    public static final Set<String> ADMIN_ONLY = Set.of(RoleNames.ADMIN);
    public static final Set<String> INVENTORY_VIEWERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.STORE_STAFF,
            RoleNames.WAREHOUSE_STAFF
    );
    public static final Set<String> INVENTORY_MANAGERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.STORE_STAFF
    );
    public static final Set<String> DELIVERY_VIEWERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.WAREHOUSE_STAFF
    );
    public static final Set<String> DELIVERY_MANAGERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.WAREHOUSE_STAFF
    );
    public static final Set<String> REQUESTS_VIEWERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.STORE_STAFF
    );
    public static final Set<String> STORE_ONLY = Set.of(RoleNames.STORE_STAFF);
    public static final Set<String> WAREHOUSE_ONLY = Set.of(RoleNames.WAREHOUSE_STAFF);
    public static final Set<String> REPORT_VIEWERS = Set.of(
            RoleNames.ADMIN,
            RoleNames.STORE_STAFF,
            RoleNames.WAREHOUSE_STAFF
    );

    private RolePolicy() {
    }
}
