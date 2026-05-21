export type ModuleKey = "admin" | "inventory" | "delivery" | "requests" | "reporting";
export type AppRole = "Admin" | "StoreStaff" | "WarehouseStaff";
export type SearchIntentType =
  | "navigate"
  | "focus-row"
  | "open-inline-action"
  | "apply-inline-filter"
  | "open-insight";

export type RouteMeta = {
  module: ModuleKey;
  section: string;
  label: string;
  breadcrumbLabel: string;
  route: ModuleRoutePath;
  roleGuards: ReadonlyArray<AppRole>;
  searchKeywords: ReadonlyArray<string>;
  defaultChildRoute?: ModuleRoutePath;
  supportsCommandIntent: boolean;
};

type SectionDefinition = Omit<RouteMeta, "module" | "route" | "defaultChildRoute"> & {
  path: string;
};

type ModuleDefinition = {
  key: ModuleKey;
  label: string;
  basePath: ModuleBasePath;
  roleGuards: ReadonlyArray<AppRole>;
  defaultByRole: Partial<Record<AppRole, string>>;
  sections: ReadonlyArray<SectionDefinition>;
};

export const APP_BASENAME = "/app" as const;
export const AUTH_PATH = "/auth" as const;

export const MODULE_BASE_PATH = {
  admin: "/admin",
  inventory: "/inventory",
  delivery: "/delivery",
  requests: "/requests",
  reporting: "/reporting",
} as const;

export type ModuleBasePath = (typeof MODULE_BASE_PATH)[ModuleKey];
export type ModuleRoutePath = `${ModuleBasePath}/${string}`;
export type ModuleNavItem = {
  module: ModuleKey;
  label: string;
  to: ModuleBasePath;
};
export type ModuleSectionNavItem = {
  key: string;
  label: string;
};
export type ModuleSectionLink = {
  key: string;
  label: string;
  breadcrumbLabel: string;
  to: ModuleRoutePath;
};

const MODULES: ReadonlyArray<ModuleDefinition> = [
  {
    key: "admin",
    label: "Admin",
    basePath: MODULE_BASE_PATH.admin,
    roleGuards: ["Admin"],
    defaultByRole: { Admin: "overview" },
    sections: [
      {
        section: "overview",
        path: "overview",
        label: "Overview",
        breadcrumbLabel: "Overview",
        roleGuards: ["Admin"],
        searchKeywords: ["dashboard", "kpi", "admin"],
        supportsCommandIntent: true,
      },
      {
        section: "catalog/countries",
        path: "catalog/countries",
        label: "Countries",
        breadcrumbLabel: "Catalog / Countries",
        roleGuards: ["Admin"],
        searchKeywords: ["catalog", "country", "countries"],
        supportsCommandIntent: true,
      },
      {
        section: "catalog/cities",
        path: "catalog/cities",
        label: "Cities",
        breadcrumbLabel: "Catalog / Cities",
        roleGuards: ["Admin"],
        searchKeywords: ["catalog", "city", "cities"],
        supportsCommandIntent: true,
      },
      {
        section: "catalog/fruits",
        path: "catalog/fruits",
        label: "Fruits",
        breadcrumbLabel: "Catalog / Fruits",
        roleGuards: ["Admin"],
        searchKeywords: ["catalog", "fruit", "fruits"],
        supportsCommandIntent: true,
      },
      {
        section: "locations/shops",
        path: "locations/shops",
        label: "Shops",
        breadcrumbLabel: "Locations / Shops",
        roleGuards: ["Admin"],
        searchKeywords: ["location", "shop", "shops"],
        supportsCommandIntent: true,
      },
      {
        section: "locations/warehouses",
        path: "locations/warehouses",
        label: "Warehouses",
        breadcrumbLabel: "Locations / Warehouses",
        roleGuards: ["Admin"],
        searchKeywords: ["location", "warehouse", "warehouses"],
        supportsCommandIntent: true,
      },
      {
        section: "access/users",
        path: "access/users",
        label: "Users",
        breadcrumbLabel: "Access / Users",
        roleGuards: ["Admin"],
        searchKeywords: ["access", "user", "users", "roles"],
        supportsCommandIntent: true,
      },
    ],
  },
  {
    key: "inventory",
    label: "Inventory",
    basePath: MODULE_BASE_PATH.inventory,
    roleGuards: ["Admin", "StoreStaff", "WarehouseStaff"],
    defaultByRole: {
      Admin: "overview",
      StoreStaff: "stock",
      WarehouseStaff: "stock",
    },
    sections: [
      {
        section: "overview",
        path: "overview",
        label: "Overview",
        breadcrumbLabel: "Overview",
        roleGuards: ["Admin"],
        searchKeywords: ["overview", "network", "kpi"],
        supportsCommandIntent: true,
      },
      {
        section: "network",
        path: "network",
        label: "Network",
        breadcrumbLabel: "Network",
        roleGuards: ["Admin"],
        searchKeywords: ["network", "cross location", "posture"],
        supportsCommandIntent: true,
      },
      {
        section: "risk",
        path: "risk",
        label: "Risk",
        breadcrumbLabel: "Risk",
        roleGuards: ["Admin"],
        searchKeywords: ["risk", "critical", "hotspot"],
        supportsCommandIntent: true,
      },
      {
        section: "stock",
        path: "stock",
        label: "Stock",
        breadcrumbLabel: "Stock",
        roleGuards: ["StoreStaff", "WarehouseStaff"],
        searchKeywords: ["stock", "items", "records"],
        supportsCommandIntent: true,
      },
      {
        section: "adjustments",
        path: "adjustments",
        label: "Adjustments",
        breadcrumbLabel: "Adjustments",
        roleGuards: ["StoreStaff"],
        searchKeywords: ["adjust", "update", "delete", "create stock"],
        supportsCommandIntent: true,
      },
      {
        section: "alerts",
        path: "alerts",
        label: "Alerts",
        breadcrumbLabel: "Alerts",
        roleGuards: ["StoreStaff", "WarehouseStaff"],
        searchKeywords: ["alerts", "low", "critical"],
        supportsCommandIntent: true,
      },
    ],
  },
  {
    key: "delivery",
    label: "Delivery",
    basePath: MODULE_BASE_PATH.delivery,
    roleGuards: ["Admin", "WarehouseStaff"],
    defaultByRole: {
      Admin: "overview",
      WarehouseStaff: "queue",
    },
    sections: [
      {
        section: "overview",
        path: "overview",
        label: "Overview",
        breadcrumbLabel: "Overview",
        roleGuards: ["Admin"],
        searchKeywords: ["overview", "delivery posture"],
        supportsCommandIntent: true,
      },
      {
        section: "queue",
        path: "queue",
        label: "Queue",
        breadcrumbLabel: "Queue",
        roleGuards: ["Admin", "WarehouseStaff"],
        searchKeywords: ["queue", "pending", "active"],
        supportsCommandIntent: true,
      },
      {
        section: "start",
        path: "start",
        label: "Start",
        breadcrumbLabel: "Start",
        roleGuards: ["WarehouseStaff"],
        searchKeywords: ["start delivery", "borrow", "reserve"],
        supportsCommandIntent: true,
      },
      {
        section: "finish",
        path: "finish",
        label: "Finish",
        breadcrumbLabel: "Finish",
        roleGuards: ["WarehouseStaff"],
        searchKeywords: ["finish delivery", "complete delivery"],
        supportsCommandIntent: true,
      },
      {
        section: "recent",
        path: "recent",
        label: "Recent",
        breadcrumbLabel: "Recent",
        roleGuards: ["Admin"],
        searchKeywords: ["recent", "outcome", "history"],
        supportsCommandIntent: true,
      },
    ],
  },
  {
    key: "requests",
    label: "Requests",
    basePath: MODULE_BASE_PATH.requests,
    roleGuards: ["Admin", "StoreStaff"],
    defaultByRole: {
      Admin: "overview",
      StoreStaff: "inbox",
    },
    sections: [
      {
        section: "overview",
        path: "overview",
        label: "Overview",
        breadcrumbLabel: "Overview",
        roleGuards: ["Admin"],
        searchKeywords: ["overview", "request posture"],
        supportsCommandIntent: true,
      },
      {
        section: "inbox",
        path: "inbox",
        label: "Inbox",
        breadcrumbLabel: "Inbox",
        roleGuards: ["StoreStaff"],
        searchKeywords: ["inbox", "approve", "reject"],
        supportsCommandIntent: true,
      },
      {
        section: "outbox",
        path: "outbox",
        label: "Outbox",
        breadcrumbLabel: "Outbox",
        roleGuards: ["StoreStaff"],
        searchKeywords: ["outbox", "sent", "cancel"],
        supportsCommandIntent: true,
      },
      {
        section: "reservations",
        path: "reservations",
        label: "Reservations",
        breadcrumbLabel: "Reservations",
        roleGuards: ["Admin", "StoreStaff"],
        searchKeywords: ["reservation", "reserve"],
        supportsCommandIntent: true,
      },
      {
        section: "create",
        path: "create",
        label: "Create",
        breadcrumbLabel: "Create",
        roleGuards: ["StoreStaff"],
        searchKeywords: ["create request", "borrow", "reservation"],
        supportsCommandIntent: true,
      },
    ],
  },
  {
    key: "reporting",
    label: "Reporting",
    basePath: MODULE_BASE_PATH.reporting,
    roleGuards: ["Admin", "StoreStaff", "WarehouseStaff"],
    defaultByRole: {
      Admin: "overview",
      StoreStaff: "overview",
      WarehouseStaff: "overview",
    },
    sections: [
      {
        section: "overview",
        path: "overview",
        label: "Overview",
        breadcrumbLabel: "Overview",
        roleGuards: ["Admin", "StoreStaff", "WarehouseStaff"],
        searchKeywords: ["kpi", "insight", "risk"],
        supportsCommandIntent: true,
      },
      {
        section: "demand",
        path: "demand",
        label: "Demand",
        breadcrumbLabel: "Demand",
        roleGuards: ["Admin", "StoreStaff"],
        searchKeywords: ["demand", "reserve", "status", "location"],
        supportsCommandIntent: true,
      },
      {
        section: "consumption",
        path: "consumption",
        label: "Consumption",
        breadcrumbLabel: "Consumption",
        roleGuards: ["Admin", "WarehouseStaff"],
        searchKeywords: ["consumption", "delivery throughput", "season"],
        supportsCommandIntent: true,
      },
      {
        section: "forecast",
        path: "forecast",
        label: "Forecast",
        breadcrumbLabel: "Forecast",
        roleGuards: ["Admin", "StoreStaff", "WarehouseStaff"],
        searchKeywords: ["forecast", "pressure", "trend"],
        supportsCommandIntent: true,
      },
      {
        section: "export",
        path: "export",
        label: "Export",
        breadcrumbLabel: "Export",
        roleGuards: ["Admin", "StoreStaff", "WarehouseStaff"],
        searchKeywords: ["export", "csv", "download"],
        supportsCommandIntent: true,
      },
    ],
  },
];

export const ROUTE_META: ReadonlyArray<RouteMeta> = MODULES.flatMap((module) => {
  const defaultSection = module.defaultByRole.Admin ?? module.sections[0]?.path;
  const defaultChildRoute = defaultSection ? `${module.basePath}/${defaultSection}` as ModuleRoutePath : undefined;
  return module.sections.map((section) => ({
    ...section,
    module: module.key,
    route: `${module.basePath}/${section.path}` as ModuleRoutePath,
    defaultChildRoute,
  }));
});

export function moduleTitle(module: ModuleKey): string {
  const found = MODULES.find((item) => item.key === module);
  return found?.label ?? module;
}

export function moduleNavItems(role: string): ReadonlyArray<ModuleNavItem> {
  return allowedModules(role).map((module) => ({
    module: module.key,
    label: module.label,
    to: module.basePath,
  }));
}

export function resolveRoleDefaultPath(role: string): ModuleRoutePath | null {
  if (!isAppRole(role)) {
    return null;
  }
  return resolveModuleRootRedirect(role, firstAllowedModule(role)?.key ?? null);
}

export function isAppRole(value: string): value is AppRole {
  return value === "Admin" || value === "StoreStaff" || value === "WarehouseStaff";
}

export function allowedModules(role: string): ReadonlyArray<ModuleDefinition> {
  if (!isAppRole(role)) {
    return [];
  }
  return MODULES.filter((module) => module.roleGuards.includes(role));
}

export function allowedModulePaths(role: string): ReadonlyArray<ModuleBasePath> {
  return allowedModules(role).map((module) => module.basePath);
}

export function allowedRoutesForRole(role: string): ReadonlyArray<RouteMeta> {
  if (!isAppRole(role)) {
    return [];
  }
  return ROUTE_META.filter((route) => route.roleGuards.includes(role));
}

export function findRouteMeta(pathname: string): RouteMeta | null {
  const direct = ROUTE_META.find((route) => route.route === pathname);
  if (direct) {
    return direct;
  }
  return (
    ROUTE_META.find((route) => pathname.startsWith(`${route.route}/`))
    ?? null
  );
}

export function resolveModuleFromPath(pathname: string): ModuleKey | null {
  const module = MODULES.find((item) => pathname === item.basePath || pathname.startsWith(`${item.basePath}/`));
  return module?.key ?? null;
}

export function findRouteByModuleSection(moduleKey: ModuleKey, section: string): RouteMeta | null {
  return ROUTE_META.find((route) => route.module === moduleKey && route.section === section) ?? null;
}

export function resolveModuleRootRedirect(role: string, moduleKey: ModuleKey | null): ModuleRoutePath | null {
  if (!moduleKey || !isAppRole(role)) {
    return null;
  }
  const module = MODULES.find((item) => item.key === moduleKey);
  if (!module || !module.roleGuards.includes(role)) {
    return null;
  }
  const preferred = module.defaultByRole[role];
  if (preferred) {
    const preferredRoute = `${module.basePath}/${preferred}` as ModuleRoutePath;
    const preferredAllowed = ROUTE_META.find(
      (item) => item.module === module.key && item.route === preferredRoute && item.roleGuards.includes(role)
    );
    if (preferredAllowed) {
      return preferredRoute;
    }
  }
  const firstAllowed = firstAllowedRouteInModule(role, module.key);
  return firstAllowed?.route ?? null;
}

export function firstAllowedRouteInModule(role: string, moduleKey: ModuleKey): RouteMeta | null {
  if (!isAppRole(role)) {
    return null;
  }
  return (
    ROUTE_META.find((route) => route.module === moduleKey && route.roleGuards.includes(role))
    ?? null
  );
}

export function canAccessRoute(role: string, moduleKey: ModuleKey, section: string): boolean {
  if (!isAppRole(role)) {
    return false;
  }
  return ROUTE_META.some(
    (route) => route.module === moduleKey && route.section === section && route.roleGuards.includes(role)
  );
}

export function moduleSections(role: string, moduleKey: ModuleKey): ReadonlyArray<RouteMeta> {
  if (!isAppRole(role)) {
    return [];
  }
  return ROUTE_META.filter((route) => route.module === moduleKey && route.roleGuards.includes(role));
}

export function moduleSectionLinks(role: string, moduleKey: ModuleKey): ReadonlyArray<ModuleSectionLink> {
  return moduleSections(role, moduleKey).map((route) => ({
    key: route.section,
    label: route.label,
    breadcrumbLabel: route.breadcrumbLabel,
    to: route.route,
  }));
}

export function resolveSectionLabel(moduleKey: ModuleKey, section: string): string {
  const route = findRouteByModuleSection(moduleKey, section);
  if (route) {
    return route.label;
  }
  return toTitleCase(section.split("/").at(-1) ?? section);
}

export function resolveSectionBreadcrumbLabel(moduleKey: ModuleKey, section: string): string {
  const route = findRouteByModuleSection(moduleKey, section);
  if (route) {
    return route.breadcrumbLabel;
  }
  return resolveSectionLabel(moduleKey, section);
}

export function toSectionNavItems(moduleKey: ModuleKey, sections: ReadonlyArray<string>): ReadonlyArray<ModuleSectionNavItem> {
  return sections.map((section) => ({
    key: section,
    label: resolveSectionLabel(moduleKey, section),
  }));
}

export function moduleBasePath(moduleKey: ModuleKey): ModuleBasePath {
  return MODULE_BASE_PATH[moduleKey];
}

export function buildBreadcrumb(pathname: string): string[] {
  const route = findRouteMeta(pathname);
  if (!route) {
    return [];
  }
  return [moduleTitle(route.module), route.breadcrumbLabel];
}

function firstAllowedModule(role: AppRole): ModuleDefinition | null {
  return MODULES.find((module) => module.roleGuards.includes(role)) ?? null;
}

function toTitleCase(value: string): string {
  return value
    .split(/[-_]+/)
    .filter(Boolean)
    .map((segment) => `${segment.charAt(0).toUpperCase()}${segment.slice(1)}`)
    .join(" ");
}
