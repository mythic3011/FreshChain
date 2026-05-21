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

import {
  addReservation,
  approveBorrowRequest,
  cancelBorrowRequest,
  cancelReservation,
  createBorrowRequest,
  getRequestsStatus,
  rejectBorrowRequest,
} from "./api";

describe("modules/requests/api", () => {
  beforeEach(() => {
    mockRequestJson.mockReset();
  });

  it("loads requests status through the requests endpoint", async () => {
    const payload = {
      module: "requests",
      status: "unavailable",
      data: {
        viewMode: "store-operations",
        allowedSections: ["inbox"],
        capabilities: {
          canCreateBorrow: false,
          canApproveBorrow: false,
          canRejectBorrow: false,
          canCancelBorrow: false,
          canCreateReservation: false,
          canCancelReservation: false,
        },
        summary: {
          inboxCount: 0,
          outboxCount: 0,
          reservationCount: 0,
          pendingApprovalCount: 0,
        },
        borrow: {
          inbox: [],
          outbox: [],
          network: [],
        },
        reservations: {
          mine: [],
          network: [],
        },
      },
    };
    mockRequestJson.mockResolvedValue(payload);

    await expect(getRequestsStatus()).resolves.toEqual(payload);
    expect(mockRequestJson).toHaveBeenCalledWith(API_PATH.requests, {
      method: "GET",
      credentials: "same-origin",
    });
  });

  it("posts create borrow actions with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-1" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "create" },
      });

    await createBorrowRequest({ toShopId: "SHOP-002", fruitId: "F-APPLE", quantity: 25 });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      method: "POST",
      body: JSON.stringify({
        action: "create",
        toShopId: "SHOP-002",
        fruitId: "F-APPLE",
        quantity: 25,
      }),
    }));
  });

  it("posts approve and reject borrow actions with request ids", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-2" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "approve" },
      });

    await approveBorrowRequest("B002");

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      body: JSON.stringify({
        action: "approve",
        requestId: "B002",
      }),
    }));

    mockRequestJson.mockReset();
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-3" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "reject" },
      });

    await rejectBorrowRequest("B003");

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      body: JSON.stringify({
        action: "reject",
        requestId: "B003",
      }),
    }));
  });

  it("posts reservation and cancellation flows with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-4" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "add" },
      });

    await addReservation({
      reservationId: "R020",
      fruitId: "F014",
      quantity: 12,
      reserveDate: "2026-05-14T00:00:00Z",
    });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      body: JSON.stringify({
        action: "add",
        reservationId: "R020",
        fruitId: "F014",
        quantity: 12,
        reserveDate: "2026-05-14T00:00:00Z",
        status: "Pending",
      }),
    }));

    mockRequestJson.mockReset();
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-5" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "cancel-borrow" },
      });

    await cancelBorrowRequest("B002");

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      body: JSON.stringify({
        action: "cancel-borrow",
        requestId: "B002",
      }),
    }));

    mockRequestJson.mockReset();
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-6" })
      .mockResolvedValueOnce({
        module: "requests",
        status: "ready",
        data: { success: true, action: "cancel-reservation" },
      });

    await cancelReservation("R020");

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.requests, expect.objectContaining({
      body: JSON.stringify({
        action: "cancel-reservation",
        reservationId: "R020",
      }),
    }));
  });

  it("rejects incomplete requests payloads as a contract gap", async () => {
    mockRequestJson.mockResolvedValue({
      module: "requests",
      status: "ready",
    });

    await expect(getRequestsStatus()).rejects.toThrow("This information is not available right now.");
  });
});
