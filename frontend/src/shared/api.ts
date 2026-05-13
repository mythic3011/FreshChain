export type SessionUser = {
  username: string;
  role: string;
  locationId: string;
  locationType: string;
};

type SessionResponse =
  | { authenticated: false }
  | { authenticated: true; user: SessionUser; csrfToken?: string };

const jsonHeaders = { "Content-Type": "application/json" };

async function parseJson<T>(response: Response): Promise<T> {
  if (!response.ok) {
    throw new Error(`API error ${response.status}`);
  }
  return (await response.json()) as T;
}

export async function fetchSession(): Promise<SessionResponse> {
  const response = await fetch("/api/v1/auth/session", {
    method: "GET",
    credentials: "same-origin",
    headers: jsonHeaders,
  });
  return parseJson<SessionResponse>(response);
}

export async function logout(): Promise<void> {
  const response = await fetch("/api/v1/auth/logout", {
    method: "POST",
    credentials: "same-origin",
  });
  if (!response.ok) {
    throw new Error(`Logout failed (${response.status})`);
  }
}

