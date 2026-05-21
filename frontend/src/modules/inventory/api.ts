import { requireModulePayload } from "@shared/apiContracts";
import { API_PATH } from "@shared/apiPaths";
import type { EntityIdentity } from "@shared/entityIdentity";
import { jsonRequest, requestJson } from "@shared/http";

export type InventoryItem = {
  stockId: string;
  fruitId: string;
  locationType: string;
  locationId: string;
  quantity: number;
  level: string;
  stock: EntityIdentity;
  fruit: EntityIdentity;
  location: EntityIdentity;
};

export type InventoryAlert = {
  stockId: string;
  fruitId: string;
  locationId: string;
  level: string;
  quantity: number;
  stock: EntityIdentity;
  fruit: EntityIdentity;
  location: EntityIdentity;
};

export type InventoryLocationSummary = {
  locationId: string;
  locationType: string;
  totalQuantity: number;
  criticalCount: number;
  lowCount: number;
  normalCount: number;
  location: EntityIdentity;
};

export type InventoryCapabilities = {
  canAddStock: boolean;
  canUpdateStock: boolean;
  canDeleteStock: boolean;
};

export type InventoryResponse = {
  module: string;
  status: string;
  data: {
    viewMode: "admin-overview" | "store-operations" | "warehouse-operations";
    allowedSections: string[];
    capabilities: InventoryCapabilities;
    summary: {
      totalRecords: number;
      criticalCount: number;
      lowCount: number;
      normalCount: number;
    };
    items: InventoryItem[];
    alerts: InventoryAlert[];
    locationSummary: InventoryLocationSummary[];
  };
};

export async function getInventoryStatus(): Promise<InventoryResponse> {
  const response = await requestJson<unknown>(API_PATH.inventory, {
    method: "GET",
    credentials: "same-origin",
  });
  return requireModulePayload<InventoryResponse["data"]>(response, "inventory");
}

export type InventoryActionResponse = {
  module: string;
  status: string;
  data: {
    success: boolean;
    action: string;
  };
};

async function getCsrfToken(): Promise<string> {
  const session = await requestJson<{ csrfToken?: string }>(API_PATH.authSession, {
    method: "GET",
    credentials: "same-origin",
  });
  return session.csrfToken ?? "";
}

export async function addInventoryStock(input: {
  stockId: string;
  fruitId: string;
  quantity: number;
}): Promise<InventoryActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "add",
      stockId: input.stockId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }, { csrfToken }),
  });
  return requireModulePayload<InventoryActionResponse["data"]>(response, "inventory");
}

export async function updateInventoryStock(input: {
  stockId: string;
  fruitId: string;
  quantity: number;
}): Promise<InventoryActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "update",
      stockId: input.stockId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }, { csrfToken }),
  });
  return requireModulePayload<InventoryActionResponse["data"]>(response, "inventory");
}

export async function deleteInventoryStock(stockId: string): Promise<InventoryActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "delete",
      stockId,
    }, { csrfToken }),
  });
  return requireModulePayload<InventoryActionResponse["data"]>(response, "inventory");
}
