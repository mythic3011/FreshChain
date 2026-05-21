import { describe, expect, it } from "vitest";
import {
  allowedModulePaths,
  allowedRoutesForRole,
  buildBreadcrumb,
  findRouteMeta,
  moduleNavItems,
  moduleSectionLinks,
  moduleTitle,
  resolveSectionBreadcrumbLabel,
  resolveModuleRootRedirect,
  resolveRoleDefaultPath,
  toSectionNavItems,
} from "./routing";

describe("shared/routing", () => {
  it("maps role defaults to section routes", () => {
    expect(resolveRoleDefaultPath("Admin")).toBe("/admin/overview");
    expect(resolveRoleDefaultPath("StoreStaff")).toBe("/inventory/stock");
    expect(resolveRoleDefaultPath("WarehouseStaff")).toBe("/inventory/stock");
  });

  it("keeps module root redirects aligned with role matrix", () => {
    expect(resolveModuleRootRedirect("Admin", "delivery")).toBe("/delivery/overview");
    expect(resolveModuleRootRedirect("StoreStaff", "requests")).toBe("/requests/inbox");
    expect(resolveModuleRootRedirect("WarehouseStaff", "delivery")).toBe("/delivery/queue");
    expect(resolveModuleRootRedirect("StoreStaff", "delivery")).toBeNull();
  });

  it("builds breadcrumbs from route metadata", () => {
    expect(buildBreadcrumb("/reporting/forecast")).toEqual(["Reporting", "Forecast"]);
    expect(buildBreadcrumb("/admin/catalog/countries")).toEqual(["Admin", "Catalog / Countries"]);
  });

  it("returns only role-allowed module and route sets", () => {
    expect(allowedModulePaths("Admin")).toEqual(["/admin", "/inventory", "/delivery", "/requests", "/reporting"]);
    expect(allowedModulePaths("StoreStaff")).toEqual(["/inventory", "/requests", "/reporting"]);

    const warehouseRoutes = allowedRoutesForRole("WarehouseStaff");
    expect(warehouseRoutes.some((route) => route.route === "/delivery/start")).toBe(true);
    expect(warehouseRoutes.some((route) => route.route === "/requests/create")).toBe(false);
  });

  it("keeps route metadata discoverable by path", () => {
    expect(findRouteMeta("/inventory/alerts")?.section).toBe("alerts");
    expect(findRouteMeta("/inventory/alerts/details")?.section).toBe("alerts");
    expect(moduleTitle("admin")).toBe("Admin");
  });

  it("reuses route metadata for shared nav builders", () => {
    expect(moduleNavItems("StoreStaff").map((item) => item.module)).toEqual(["inventory", "requests", "reporting"]);
    expect(toSectionNavItems("delivery", ["queue", "finish"])).toEqual([
      { key: "queue", label: "Queue" },
      { key: "finish", label: "Finish" },
    ]);
    expect(moduleSectionLinks("Admin", "admin").find((item) => item.key === "catalog/countries")?.to)
      .toBe("/admin/catalog/countries");
    expect(resolveSectionBreadcrumbLabel("admin", "catalog/countries")).toBe("Catalog / Countries");
  });
});
