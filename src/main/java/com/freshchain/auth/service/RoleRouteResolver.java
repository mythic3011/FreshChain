package com.freshchain.auth.service;

import com.freshchain.shared.web.DomainTypes;
import java.util.Map;
import java.util.Optional;

public final class RoleRouteResolver {
    private final Map<String, String> roleToRoute;

    public RoleRouteResolver(Map<String, String> roleToRoute) {
        this.roleToRoute = Map.copyOf(roleToRoute);
    }

    public Optional<String> resolve(String role) {
        return Optional.ofNullable(roleToRoute.get(role));
    }

    public static RoleRouteResolver defaultResolver() {
        return new RoleRouteResolver(Map.of(
                DomainTypes.Role.ADMIN, "/admin/AdminMain.jsp",
                DomainTypes.Role.WAREHOUSE_STAFF, "/warehouse/WarehouseStaffMain.jsp",
                DomainTypes.Role.STORE_STAFF, "/store/StoreStaffMain.jsp"
        ));
    }
}
