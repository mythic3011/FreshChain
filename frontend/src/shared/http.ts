import { logHttpRequestEnd, logHttpRequestError, logHttpRequestStart } from "./logger";

export class HttpError extends Error {
  status: number;
  requestId?: string;

  constructor(status: number, message: string, requestId?: string) {
    super(message);
    this.name = "HttpError";
    this.status = status;
    this.requestId = requestId;
  }
}

type ProblemDetails = {
  title?: string;
  detail?: string;
  message?: string;
  requestId?: string;
};

type JsonInit = {
  csrfToken?: string;
};

function isProblemDetails(value: unknown): value is ProblemDetails {
  if (typeof value !== "object" || value === null) {
    return false;
  }

  const candidate = value as Record<string, unknown>;
  return (
    candidate.title === undefined || typeof candidate.title === "string"
  ) && (
    candidate.detail === undefined || typeof candidate.detail === "string"
  ) && (
    candidate.message === undefined || typeof candidate.message === "string"
  ) && (
    candidate.requestId === undefined || typeof candidate.requestId === "string"
  );
}

function messageForStatus(status: number): string {
  if (status === 401) {
    return "Please sign in to continue.";
  }
  if (status === 403) {
    return "You do not have permission to view this page.";
  }
  if (status === 404) {
    return "This information is not available right now.";
  }
  if (status >= 500) {
    return "Service is temporarily unavailable. Please try again.";
  }
  return "We couldn't load this information. Please try again.";
}

async function readJsonPayload(response: Response): Promise<unknown> {
  try {
    return await response.json();
  } catch {
    return null;
  }
}

function normalizeError(status: number, payload: unknown, fallbackRequestId?: string): HttpError {
  const requestId = isProblemDetails(payload) ? payload.requestId ?? fallbackRequestId : fallbackRequestId;
  return new HttpError(status, messageForStatus(status), requestId);
}

export async function requestJson<T>(input: RequestInfo | URL, init?: RequestInit): Promise<T> {
  const method = init?.method ?? "GET";
  const url = typeof input === "string" ? input : input.toString();
  const start = Date.now();

  logHttpRequestStart(method, url);

  let response: Response;
  try {
    response = await fetch(input, init);
  } catch (error) {
    logHttpRequestError(method, url, error, Date.now() - start);
    throw new HttpError(0, "We couldn't load this information. Please try again.");
  }

  logHttpRequestEnd(method, url, response.status, Date.now() - start);
  const contentType = response.headers.get("content-type") ?? "";
  const isJson = contentType.includes("application/json") || contentType.includes("application/problem+json");
  const responseRequestId = response.headers.get("X-Request-Id") ?? undefined;

  if (!response.ok) {
    if (isJson) {
      const payload = await readJsonPayload(response);
      throw normalizeError(response.status, payload, responseRequestId);
    }
    throw new HttpError(response.status, messageForStatus(response.status), responseRequestId);
  }

  if (!isJson) {
    throw new HttpError(response.status, "We couldn't load this information. Please try again.", responseRequestId);
  }

  return (await response.json()) as T;
}

export function jsonRequest(body: unknown, init?: JsonInit): Pick<RequestInit, "body" | "headers"> {
  return {
    headers: {
      "Content-Type": "application/json",
      ...(init?.csrfToken !== undefined ? { "X-CSRF-Token": init.csrfToken } : {}),
    },
    body: JSON.stringify(body),
  };
}

export async function requestFormJson<T>(
  input: RequestInfo | URL,
  form: Record<string, string>,
  init?: Omit<RequestInit, "body" | "headers">
): Promise<T> {
  return requestJson<T>(input, {
    method: "POST",
    credentials: "same-origin",
    ...init,
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
    },
    body: new URLSearchParams(form).toString(),
  });
}
