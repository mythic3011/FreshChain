import { describe, expect, it, vi, beforeEach } from "vitest";
import { fetchSession, logout } from "./api";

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
        json: async () => mockResponse,
      })
    );

    const result = await fetchSession();
    expect(result).toEqual(mockResponse);
    expect(fetch).toHaveBeenCalledWith("/api/v1/auth/session", expect.objectContaining({
      method: "GET",
      credentials: "same-origin",
    }));
  });

  it("fetchSession throws when response is not ok", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
      })
    );

    await expect(fetchSession()).rejects.toThrow("API error 500");
  });

  it("logout calls auth logout endpoint", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
      })
    );

    await logout();
    expect(fetch).toHaveBeenCalledWith("/api/v1/auth/logout", expect.objectContaining({
      method: "POST",
      credentials: "same-origin",
    }));
  });
});

