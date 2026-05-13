export type ModuleKey =
  | "auth"
  | "store"
  | "warehouse"
  | "admin"
  | "inventory"
  | "delivery"
  | "requests"
  | "reporting";

export type AppRole = "Admin" | "StoreStaff" | "WarehouseStaff";

export const APP_BASENAME = "/app" as const;

export const APP_PATH = {
  auth: "/auth",
  store: "/store",
  warehouse: "/warehouse",
  admin: "/admin",
  inventory: "/inventory",
  delivery: "/delivery",
  requests: "/requests",
  reporting: "/reporting",
} as const;

export const ROLE_DEFAULT_ROUTE: Record<string, `/${ModuleKey}`> = {
  Admin: APP_PATH.admin,
  StoreStaff: APP_PATH.store,
  WarehouseStaff: APP_PATH.warehouse,
};

export const ROLE_ALLOWED_MODULES: Record<AppRole, ReadonlyArray<`/${ModuleKey}`>> = {
  Admin: [
    APP_PATH.admin,
    APP_PATH.inventory,
    APP_PATH.delivery,
    APP_PATH.requests,
    APP_PATH.reporting,
  ],
  StoreStaff: [
    APP_PATH.store,
    APP_PATH.inventory,
    APP_PATH.requests,
    APP_PATH.reporting,
  ],
  WarehouseStaff: [
    APP_PATH.warehouse,
    APP_PATH.delivery,
    APP_PATH.inventory,
    APP_PATH.reporting,
  ],
};

export function allowedModulePaths(role: string): ReadonlyArray<`/${ModuleKey}`> {
  if (role in ROLE_ALLOWED_MODULES) {
    return ROLE_ALLOWED_MODULES[role as AppRole];
  }
  return [];
}

export function resolveRoleDefaultPath(role: string): `/${ModuleKey}` | null {
  const mapped = ROLE_DEFAULT_ROUTE[role];
  if (mapped) {
    return mapped;
  }
  const firstAllowed = allowedModulePaths(role)[0];
  return firstAllowed ?? null;
}

export function moduleTitle(module: ModuleKey): string {
  return `${module.charAt(0).toUpperCase()}${module.slice(1)} Module`;
}
