import { requestJson } from "./http";
import { API_PATH } from "./apiPaths";

export type SessionUser = {
  username: string;
  role: string;
  locationId: string;
  locationType: string;
};

export type SessionResponse =
  | { authenticated: false; csrfToken?: string }
  | { authenticated: true; user: SessionUser; csrfToken?: string };

const jsonHeaders = { "Content-Type": "application/json" };

export async function fetchSession(): Promise<SessionResponse> {
  return requestJson<SessionResponse>(API_PATH.authSession, {
    method: "GET",
    credentials: "same-origin",
    headers: jsonHeaders,
  });
}

export async function logout(csrfToken?: string): Promise<void> {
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
