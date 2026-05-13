import { describe, expect, it, vi, beforeEach } from "vitest";
import { fetchSession, logout } from "./api";
import { API_PATH } from "./apiPaths";

describe("shared/api", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("fetchSession returns authenticated payload", async () => {
    const mockResponse = {
      authenticated: true as const,
      user: {
        username: "alice",
        role: "Admin",
        locationId: "S001",
        locationType: "shop",
      },
      csrfToken: "token-1",
    };

    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        headers: { get: () => "application/json" },
        json: async () => mockResponse,
      })
    );

    const result = await fetchSession();
    expect(result).toEqual(mockResponse);
    expect(fetch).toHaveBeenCalledWith(
      API_PATH.authSession,
      expect.objectContaining({
        method: "GET",
        credentials: "same-origin",
      })
    );
  });

  it("fetchSession returns user-safe error when response is not ok", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
        headers: { get: () => "application/problem+json" },
        json: async () => ({ detail: "Server broken" }),
      })
    );

    await expect(fetchSession()).rejects.toThrow("Service is temporarily unavailable. Please try again.");
  });

  it("logout calls auth logout endpoint with csrf token", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        headers: { get: () => "application/json" },
        json: async () => ({ success: true }),
      })
    );

    await logout("token-1");
    expect(fetch).toHaveBeenCalledWith(
      API_PATH.authLogout,
      expect.objectContaining({
        method: "POST",
        credentials: "same-origin",
        body: JSON.stringify({ csrfToken: "token-1" }),
      })
    );
  });
});
