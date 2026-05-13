import { describe, expect, it, vi, beforeEach } from "vitest";
import { HttpError, requestJson } from "./http";

describe("shared/http", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("parses successful JSON responses", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        headers: { get: () => "application/json" },
        json: async () => ({ value: "ok" }),
      })
    );

    const response = await requestJson<{ value: string }>("/test");
    expect(response.value).toBe("ok");
  });

  it("maps error responses to user-safe messages", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: false,
        status: 400,
        headers: { get: () => "application/problem+json" },
        json: async () => ({ detail: "Bad request payload" }),
      })
    );

    await expect(requestJson("/test")).rejects.toEqual(expect.objectContaining<HttpError>({
      name: "HttpError",
      status: 400,
      message: "We couldn't load this information. Please try again.",
    }));
  });
});
