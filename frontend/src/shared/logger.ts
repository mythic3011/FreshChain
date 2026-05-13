const HTTP_LOG_PREFIX = "[freshchain:http]";

function isHttpDebugEnabled(): boolean {
  return import.meta.env.DEV || import.meta.env.VITE_HTTP_DEBUG === "1";
}

export function logHttpRequestStart(method: string, url: string): void {
  if (!isHttpDebugEnabled()) {
    return;
  }
  console.info(`${HTTP_LOG_PREFIX} request`, { method, url });
}

export function logHttpRequestEnd(method: string, url: string, status: number, durationMs: number): void {
  if (!isHttpDebugEnabled()) {
    return;
  }
  console.info(`${HTTP_LOG_PREFIX} response`, { method, url, status, durationMs });
}

export function logHttpRequestError(method: string, url: string, error: unknown, durationMs: number): void {
  if (!isHttpDebugEnabled()) {
    return;
  }
  console.error(`${HTTP_LOG_PREFIX} error`, { method, url, durationMs, error });
}
