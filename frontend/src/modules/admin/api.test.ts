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

import { getAdminStatus, mutateAdminEntity } from "./api";

describe("modules/admin/api", () => {
  beforeEach(() => {
    mockRequestJson.mockReset();
  });

  it("loads admin status from the shared admin endpoint", async () => {
    const payload = {
      module: "admin",
      status: "ready",
      data: {
        countries: [],
        cities: [],
        shops: [],
        warehouses: [],
        fruits: [],
        users: [],
      },
    };
    mockRequestJson.mockResolvedValue(payload);

    await expect(getAdminStatus()).resolves.toEqual(payload);
    expect(mockRequestJson).toHaveBeenCalledWith(API_PATH.admin, {
      method: "GET",
      credentials: "same-origin",
    });
  });

  it("posts entity mutations with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-1" })
      .mockResolvedValueOnce({
        module: "admin",
        status: "ready",
        data: {
          countries: [],
          cities: [],
          shops: [],
          warehouses: [],
          fruits: [],
          users: [],
        },
      });

    await mutateAdminEntity({
      entity: "shop",
      action: "create",
      shopName: "Central Market Shop",
      cityId: "C001",
    });

    expect(mockRequestJson).toHaveBeenNthCalledWith(1, API_PATH.authSession, {
      method: "GET",
      credentials: "same-origin",
    });
    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.admin, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-Token": "csrf-1",
      },
      body: JSON.stringify({
        entity: "shop",
        action: "create",
        shopName: "Central Market Shop",
        cityId: "C001",
      }),
    });
  });

  it("rejects incomplete admin payloads as a contract gap", async () => {
    mockRequestJson.mockResolvedValue({
      module: "admin",
      status: "ready",
    });

    await expect(getAdminStatus()).rejects.toThrow("This information is not available right now.");
  });
});
