import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { HttpError, requestJson } from "./http";

const srcRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");

async function listSourceFiles(root: string): Promise<string[]> {
  const entries = await fs.readdir(root, { withFileTypes: true });
  const files = await Promise.all(entries.map(async (entry) => {
    const fullPath = path.join(root, entry.name);
    if (entry.isDirectory()) {
      return listSourceFiles(fullPath);
    }
    return [fullPath];
  }));

  return files.flat();
}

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

  it("preserves request id from problem responses", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: false,
        status: 403,
        headers: {
          get: (name: string) => (name.toLowerCase() === "content-type" ? "application/problem+json" : null),
        },
        json: async () => ({ detail: "forbidden", requestId: "req-123" }),
      })
    );

    await expect(requestJson("/test")).rejects.toEqual(expect.objectContaining<HttpError>({
      name: "HttpError",
      status: 403,
      message: "You do not have permission to view this page.",
      requestId: "req-123",
    }));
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

  it("rejects non-json success responses with a user-safe error", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        headers: { get: () => "text/html" },
        json: async () => ({ ignored: true }),
      })
    );

    await expect(requestJson("/test")).rejects.toEqual(expect.objectContaining<HttpError>({
      name: "HttpError",
      status: 200,
      message: "We couldn't load this information. Please try again.",
    }));
  });

  it("normalizes network failures to a user-safe http error", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));

    await expect(requestJson("/test")).rejects.toEqual(expect.objectContaining<HttpError>({
      name: "HttpError",
      status: 0,
      message: "We couldn't load this information. Please try again.",
    }));
  });

  it("keeps fetch isolated to the shared http boundary", async () => {
    const files = await listSourceFiles(srcRoot);
    const codeFiles = files.filter((file) => /\.(ts|tsx)$/.test(file) && !file.endsWith(".test.ts") && !file.endsWith(".test.tsx"));
    const offenders: string[] = [];

    for (const file of codeFiles) {
      if (file.endsWith(path.join("shared", "http.ts"))) {
        continue;
      }
      const source = await fs.readFile(file, "utf8");
      if (source.includes("fetch(")) {
        offenders.push(path.relative(srcRoot, file));
      }
    }

    expect(offenders).toEqual([]);
  });
});
