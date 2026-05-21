const USER_SAFE_CONTRACT_ERROR = "This information is not available right now.";

type UnknownRecord = Record<string, unknown>;

function isRecord(value: unknown): value is UnknownRecord {
  return typeof value === "object" && value !== null;
}

export type ModulePayload<T> = {
  module: string;
  status: string;
  data: T;
  requestId?: string;
};

export function requireModulePayload<T>(value: unknown, expectedModule: string): ModulePayload<T> {
  if (!isRecord(value)) {
    throw new Error(USER_SAFE_CONTRACT_ERROR);
  }

  const moduleName = value.module;
  const status = value.status;

  if (moduleName !== expectedModule || typeof status !== "string" || !("data" in value)) {
    throw new Error(USER_SAFE_CONTRACT_ERROR);
  }

  return value as ModulePayload<T>;
}
