import { describe, expect, it } from "vitest";
import { moduleTitle, ROLE_DEFAULT_ROUTE } from "./routing";

describe("shared/routing", () => {
  it("builds module title consistently", () => {
    expect(moduleTitle("admin")).toBe("Admin Module");
    expect(moduleTitle("reporting")).toBe("Reporting Module");
  });

  it("keeps default role routes mapped", () => {
    expect(ROLE_DEFAULT_ROUTE.Admin).toBe("/admin");
    expect(ROLE_DEFAULT_ROUTE.StoreStaff).toBe("/inventory");
    expect(ROLE_DEFAULT_ROUTE.WarehouseStaff).toBe("/delivery");
  });
});

