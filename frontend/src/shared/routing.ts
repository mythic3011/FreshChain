export type ModuleKey =
  | "auth"
  | "admin"
  | "inventory"
  | "delivery"
  | "requests"
  | "reporting";

export const ROLE_DEFAULT_ROUTE: Record<string, `/${ModuleKey}`> = {
  Admin: "/admin",
  StoreStaff: "/inventory",
  WarehouseStaff: "/delivery",
};

export function moduleTitle(module: ModuleKey): string {
  return `${module.charAt(0).toUpperCase()}${module.slice(1)} Module`;
}

