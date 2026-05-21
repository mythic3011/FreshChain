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

import { finishDelivery, getDeliveryStatus, startDelivery } from "./api";

describe("modules/delivery/api", () => {
  beforeEach(() => {
    mockRequestJson.mockReset();
  });

  it("loads delivery status through the delivery endpoint", async () => {
    const payload = {
      module: "delivery",
      status: "ready",
      data: {
        viewMode: "warehouse-operations",
        allowedSections: ["queue"],
        capabilities: {
          canStartDelivery: true,
          canFinishDelivery: true,
        },
        summary: {
          pendingCount: 0,
          activeCount: 0,
          completedRecentCount: 0,
        },
        queue: [],
        recent: [],
        referenceOptionsByType: {
          borrow: [],
          reserve: [],
        },
      },
    };
    mockRequestJson.mockResolvedValue(payload);

    await expect(getDeliveryStatus()).resolves.toEqual(payload);
    expect(mockRequestJson).toHaveBeenCalledWith(API_PATH.delivery, {
      method: "GET",
      credentials: "same-origin",
    });
  });

  it("posts start delivery actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-1" })
      .mockResolvedValueOnce({
        module: "delivery",
        status: "ready",
        data: { success: true, action: "start", type: "reserve", referenceId: "RSV-9001" },
      });

    await startDelivery({ type: "reserve", referenceId: "RSV-9001" });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.delivery, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-Token": "csrf-1",
      },
      body: JSON.stringify({
        action: "start",
        type: "reserve",
        referenceId: "RSV-9001",
      }),
    });
  });

  it("posts finish delivery actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-2" })
      .mockResolvedValueOnce({
        module: "delivery",
        status: "ready",
        data: { success: true, action: "finish", type: "borrow", referenceId: "BRW-9001" },
      });

    await finishDelivery({ type: "borrow", referenceId: "BRW-9001" });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.delivery, expect.objectContaining({
      method: "POST",
      body: JSON.stringify({
        action: "finish",
        type: "borrow",
        referenceId: "BRW-9001",
      }),
    }));
  });

  it("rejects incomplete delivery payloads as a contract gap", async () => {
    mockRequestJson.mockResolvedValue({
      module: "delivery",
      status: "ready",
    });

    await expect(getDeliveryStatus()).rejects.toThrow("This information is not available right now.");
  });
});
