import { logHttpRequestEnd, logHttpRequestError, logHttpRequestStart } from "./logger";

export class HttpError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = "HttpError";
    this.status = status;
  }
}

type ProblemDetails = {
  title?: string;
  detail?: string;
  message?: string;
};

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
    throw error;
  }

  logHttpRequestEnd(method, url, response.status, Date.now() - start);
  const contentType = response.headers.get("content-type") ?? "";
  const isJson = contentType.includes("application/json") || contentType.includes("application/problem+json");

  if (!response.ok) {
    let message = messageForStatus(response.status);
    if (isJson) {
      // Read problem payload to drain stream, but do not expose raw backend details to end users.
      void (await response.json());
    }
    throw new HttpError(response.status, message);
  }

  if (!isJson) {
    throw new HttpError(response.status, "We couldn't load this information. Please try again.");
  }

  return (await response.json()) as T;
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
