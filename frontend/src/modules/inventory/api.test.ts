import { beforeEach, describe, expect, it, vi } from "vitest";
import { API_PATH } from "@shared/apiPaths";

const { mockRequestJson } = vi.hoisted(() => ({
  mockRequestJson: vi.fn(),
}));

vi.mock("@shared/http", async () => {
  const actual = await vi.importActual<typeof import("@shared/http")>("@shared/http");
  return {
    ...actual,
    requestJson: mockRequestJson,
  };
});

import { addInventoryStock, deleteInventoryStock, getInventoryStatus, updateInventoryStock } from "./api";

describe("modules/inventory/api", () => {
  beforeEach(() => {
    mockRequestJson.mockReset();
  });

  it("loads inventory status through the inventory endpoint", async () => {
    const payload = {
      module: "inventory",
      status: "unavailable",
      data: {
        viewMode: "store-operations",
        allowedSections: ["stock"],
        capabilities: {
          canAddStock: false,
          canUpdateStock: false,
          canDeleteStock: false,
        },
        summary: {
          totalRecords: 0,
          criticalCount: 0,
          lowCount: 0,
          normalCount: 0,
        },
        items: [],
        alerts: [],
        locationSummary: [],
      },
    };
    mockRequestJson.mockResolvedValue(payload);

    await expect(getInventoryStatus()).resolves.toEqual(payload);
    expect(mockRequestJson).toHaveBeenCalledWith(API_PATH.inventory, {
      method: "GET",
      credentials: "same-origin",
    });
  });

  it("posts inventory add actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-1" })
      .mockResolvedValueOnce({
        module: "inventory",
        status: "ready",
        data: { success: true, action: "add" },
      });

    await addInventoryStock({ stockId: "STK-9001", fruitId: "F-APPLE", quantity: 50 });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.inventory, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-Token": "csrf-1",
      },
      body: JSON.stringify({
        action: "add",
        stockId: "STK-9001",
        fruitId: "F-APPLE",
        quantity: 50,
      }),
    });
  });

  it("posts inventory update actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-2" })
      .mockResolvedValueOnce({
        module: "inventory",
        status: "ready",
        data: { success: true, action: "update" },
      });

    await updateInventoryStock({ stockId: "STK-9001", fruitId: "F-APPLE", quantity: 25 });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.inventory, expect.objectContaining({
      method: "POST",
      headers: expect.objectContaining({
        "X-CSRF-Token": "csrf-2",
      }),
      body: JSON.stringify({
        action: "update",
        stockId: "STK-9001",
        fruitId: "F-APPLE",
        quantity: 25,
      }),
    }));
  });

  it("posts inventory delete actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-3" })
      .mockResolvedValueOnce({
        module: "inventory",
        status: "ready",
        data: { success: true, action: "delete" },
      });

    await deleteInventoryStock("STK-9001");

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.inventory, expect.objectContaining({
      method: "POST",
      body: JSON.stringify({
        action: "delete",
        stockId: "STK-9001",
      }),
    }));
  });

  it("rejects incomplete inventory payloads as a contract gap", async () => {
    mockRequestJson.mockResolvedValue({
      module: "inventory",
      status: "ready",
    });

    await expect(getInventoryStatus()).rejects.toThrow("This information is not available right now.");
  });
});
