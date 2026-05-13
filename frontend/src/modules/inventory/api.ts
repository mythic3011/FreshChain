import { requestJson } from "@shared/http";
import { API_PATH } from "@shared/apiPaths";

export type InventoryItem = {
  stockId: string;
  fruitId: string;
  locationType: string;
  locationId: string;
  quantity: number;
  level: string;
};

export type InventoryResponse = {
  module: string;
  status: string;
  data: {
    items: InventoryItem[];
  };
};

export async function getInventoryStatus(): Promise<InventoryResponse> {
  return requestJson<InventoryResponse>(API_PATH.inventory, {
    method: "GET",
    credentials: "same-origin",
  });
}

export type InventoryActionResponse = {
  module: string;
  status: string;
  data: {
    success: boolean;
    action: string;
  };
};

export async function addInventoryStock(input: {
  stockId: string;
  fruitId: string;
  quantity: number;
}): Promise<InventoryActionResponse> {
  return requestJson<InventoryActionResponse>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "add",
      stockId: input.stockId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }),
  });
}

export async function updateInventoryStock(input: {
  stockId: string;
  fruitId: string;
  quantity: number;
}): Promise<InventoryActionResponse> {
  return requestJson<InventoryActionResponse>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "update",
      stockId: input.stockId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }),
  });
}

export async function deleteInventoryStock(stockId: string): Promise<InventoryActionResponse> {
  return requestJson<InventoryActionResponse>(API_PATH.inventory, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "delete",
      stockId,
    }),
  });
}
