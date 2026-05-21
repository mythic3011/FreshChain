import { API_PATH } from "@shared/apiPaths";
import { requestJson } from "@shared/http";
import type { SessionResponse } from "@shared/api";

export type AuthProvider = {
  id: string;
  type: "redirect" | "credentials";
  label: string;
  enabled: boolean;
  priority: number;
  startUrl?: string;
  loginPath?: string;
};

export type ProviderRegistry = {
  defaultProvider: string;
  providers: AuthProvider[];
};

export type CredentialsPayload = {
  username: string;
  password: string;
};

export interface AuthAdapter {
  loadProviders(): Promise<ProviderRegistry>;
  startProviderLogin(providerId: string, credentials?: CredentialsPayload): Promise<void>;
  fetchSession(): Promise<SessionResponse>;
  logout(csrfToken?: string): Promise<void>;
}

function normalizeRegistry(registry: ProviderRegistry): ProviderRegistry {
  const providers = registry.providers
    .filter((provider) => provider.enabled)
    .sort((a, b) => a.priority - b.priority);

  return {
    ...registry,
    providers,
  };
}

function resolveLoginPath(loginPath?: string): string {
  const authApiPrefix = API_PATH.authLogin.replace(/login$/, "");
  if (!loginPath) {
    return API_PATH.authLogin;
  }
  const normalized = loginPath.trim();
  if (!normalized) {
    return API_PATH.authLogin;
  }
  if (normalized === API_PATH.authLogin || normalized.startsWith(authApiPrefix)) {
    return normalized;
  }
  if (normalized === "/login" || normalized === "login") {
    return API_PATH.authLogin;
  }
  throw new Error("Selected credentials provider is misconfigured.");
}

export class ServerDrivenAuthAdapter implements AuthAdapter {
  async loadProviders(): Promise<ProviderRegistry> {
    const registry = await requestJson<ProviderRegistry>(API_PATH.authProviders, {
      method: "GET",
      credentials: "same-origin",
      headers: { "Content-Type": "application/json" },
    });

    return normalizeRegistry(registry);
  }

  async startProviderLogin(providerId: string, credentials?: CredentialsPayload): Promise<void> {
    const registry = await this.loadProviders();
    const provider = registry.providers.find((item) => item.id === providerId);
    if (!provider) {
      throw new Error("Selected auth provider is unavailable.");
    }

    if (provider.type === "redirect") {
      if (!provider.startUrl) {
        throw new Error("Selected redirect provider is misconfigured.");
      }
      window.location.assign(provider.startUrl);
      return;
    }

    if (!credentials?.username || !credentials.password) {
      throw new Error("Username and password are required.");
    }

    await requestJson<SessionResponse>(resolveLoginPath(provider.loginPath), {
      method: "POST",
      credentials: "same-origin",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        providerId: provider.id,
        username: credentials.username,
        password: credentials.password,
      }),
    });
  }

  async fetchSession(): Promise<SessionResponse> {
    return requestJson<SessionResponse>(API_PATH.authSession, {
      method: "GET",
      credentials: "same-origin",
      headers: { "Content-Type": "application/json" },
    });
  }

  async logout(csrfToken?: string): Promise<void> {
    await requestJson<unknown>(API_PATH.authLogout, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-Token": csrfToken ?? "",
      },
      body: JSON.stringify({
        csrfToken: csrfToken ?? "",
      }),
    });
  }
}

export const authAdapter: AuthAdapter = new ServerDrivenAuthAdapter();
