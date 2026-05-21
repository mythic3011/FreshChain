import { beforeEach, describe, expect, it, vi } from "vitest";
import { API_PATH } from "@shared/apiPaths";
import { ServerDrivenAuthAdapter } from "./adapter";

function mockJsonResponse(payload: unknown, ok = true, status = 200) {
  return {
    ok,
    status,
    headers: { get: () => "application/json" },
    json: async () => payload,
  };
}

describe("ServerDrivenAuthAdapter", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("loads and orders enabled providers by priority", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          defaultProvider: "credentials",
          providers: [
            { id: "credentials", type: "credentials", label: "Credentials", enabled: true, priority: 20 },
            { id: "disabled", type: "redirect", label: "Disabled", enabled: false, priority: 1 },
            { id: "sso", type: "redirect", label: "SSO", enabled: true, priority: 10, startUrl: "/login/sso" },
          ],
        })
      )
    );

    const adapter = new ServerDrivenAuthAdapter();
    const registry = await adapter.loadProviders();

    expect(registry.providers.map((provider) => provider.id)).toEqual(["sso", "credentials"]);
    expect(fetch).toHaveBeenCalledWith(
      API_PATH.authProviders,
      expect.objectContaining({ method: "GET", credentials: "same-origin" })
    );
  });

  it("triggers redirect-provider flow", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          defaultProvider: "sso",
          providers: [{ id: "sso", type: "redirect", label: "SSO", enabled: true, priority: 10, startUrl: "/login/sso" }],
        })
      )
    );

    const assign = vi.fn();
    Object.defineProperty(window, "location", {
      configurable: true,
      value: { assign },
    });

    const adapter = new ServerDrivenAuthAdapter();
    await adapter.startProviderLogin("sso");

    expect(assign).toHaveBeenCalledWith("/login/sso");
  });

  it("handles credentials-provider login", async () => {
    vi.stubGlobal(
      "fetch",
      vi
        .fn()
        .mockResolvedValueOnce(
          mockJsonResponse({
            defaultProvider: "credentials",
            providers: [
              {
                id: "credentials",
                type: "credentials",
                label: "Credentials",
                enabled: true,
                priority: 20,
                loginPath: API_PATH.authLogin,
              },
            ],
          })
        )
        .mockResolvedValueOnce(
          mockJsonResponse({
            authenticated: true,
            user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
            csrfToken: "token-1",
          })
        )
    );

    const adapter = new ServerDrivenAuthAdapter();
    await adapter.startProviderLogin("credentials", { username: "alice", password: "secret" });

    expect(fetch).toHaveBeenLastCalledWith(
      API_PATH.authLogin,
      expect.objectContaining({
        method: "POST",
        credentials: "same-origin",
      })
    );
  });

  it("normalizes relative credentials login path", async () => {
    vi.stubGlobal(
      "fetch",
      vi
        .fn()
        .mockResolvedValueOnce(
          mockJsonResponse({
            defaultProvider: "credentials",
            providers: [
              {
                id: "credentials",
                type: "credentials",
                label: "Credentials",
                enabled: true,
                priority: 20,
                loginPath: "/login",
              },
            ],
          })
        )
        .mockResolvedValueOnce(
          mockJsonResponse({
            authenticated: true,
            user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
            csrfToken: "token-1",
          })
        )
    );

    const adapter = new ServerDrivenAuthAdapter();
    await adapter.startProviderLogin("credentials", { username: "alice", password: "secret" });

    expect(fetch).toHaveBeenLastCalledWith(
      API_PATH.authLogin,
      expect.objectContaining({
        method: "POST",
        credentials: "same-origin",
      })
    );
  });

  it("rejects unsupported provider", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          defaultProvider: "credentials",
          providers: [{ id: "credentials", type: "credentials", label: "Credentials", enabled: true, priority: 20 }],
        })
      )
    );

    const adapter = new ServerDrivenAuthAdapter();
    await expect(adapter.startProviderLogin("unknown")).rejects.toThrow("Selected auth provider is unavailable.");
  });

  it("rejects invalid credentials loginPath from provider metadata", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          defaultProvider: "credentials",
          providers: [
            { id: "credentials", type: "credentials", label: "Credentials", enabled: true, priority: 20, loginPath: "/api/v1/inventory" },
          ],
        })
      )
    );

    const adapter = new ServerDrivenAuthAdapter();
    await expect(adapter.startProviderLogin("credentials", { username: "alice", password: "secret" })).rejects.toThrow(
      "Selected credentials provider is misconfigured."
    );
  });

  it("loads session through the shared auth session endpoint", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          authenticated: true,
          user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
          csrfToken: "token-1",
        })
      )
    );

    const adapter = new ServerDrivenAuthAdapter();
    const session = await adapter.fetchSession();

    expect(session).toEqual({
      authenticated: true,
      user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
      csrfToken: "token-1",
    });
    expect(fetch).toHaveBeenCalledWith(
      API_PATH.authSession,
      expect.objectContaining({
        method: "GET",
        credentials: "same-origin",
      })
    );
  });

  it("posts logout with csrf protection", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(
        mockJsonResponse({
          success: true,
        })
      )
    );

    const adapter = new ServerDrivenAuthAdapter();
    await adapter.logout("csrf-1");

    expect(fetch).toHaveBeenCalledWith(
      API_PATH.authLogout,
      expect.objectContaining({
        method: "POST",
        credentials: "same-origin",
        headers: expect.objectContaining({
          "Content-Type": "application/json",
          "X-CSRF-Token": "csrf-1",
        }),
        body: JSON.stringify({ csrfToken: "csrf-1" }),
      })
    );
  });
});
