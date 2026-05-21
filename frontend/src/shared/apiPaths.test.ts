import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { describe, expect, it } from "vitest";
import { API_PATH, BACKEND_ONLY_API_PATH, DEV_ONLY_API_PATH } from "./apiPaths";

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

describe("shared/apiPaths", () => {
  it("keeps frontend-owned routes on the /api/v1 boundary", () => {
    for (const value of Object.values(API_PATH)) {
      expect(value.startsWith("/api/v1/")).toBe(true);
    }
    expect(DEV_ONLY_API_PATH.openApi).toBe("/api/docs/openapi.json");
    expect(BACKEND_ONLY_API_PATH.me).toBe("/api/v1/me");
  });

  it("prevents raw /api/v1 literals outside the shared path catalog and tests", async () => {
    const files = await listSourceFiles(srcRoot);
    const codeFiles = files.filter((file) => /\.(ts|tsx)$/.test(file) && !file.endsWith(".test.ts") && !file.endsWith(".test.tsx"));
    const offenders: string[] = [];

    for (const file of codeFiles) {
      if (file.endsWith(path.join("shared", "apiPaths.ts"))) {
        continue;
      }
      const source = await fs.readFile(file, "utf8");
      if (source.includes("/api/v1/")) {
        offenders.push(path.relative(srcRoot, file));
      }
    }

    expect(offenders).toEqual([]);
  });
});
