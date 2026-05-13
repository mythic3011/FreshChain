import { requestJson } from "@shared/http";
import { API_PATH } from "@shared/apiPaths";
import type { ModuleStatusResponse } from "@modules/admin/api";

export async function getDeliveryStatus(): Promise<ModuleStatusResponse> {
  return requestJson<ModuleStatusResponse>(API_PATH.delivery, {
    method: "GET",
    credentials: "same-origin",
  });
}

export type DeliveryActionResponse = {
  module: string;
  status: string;
  data: {
    success: boolean;
    action: string;
    type: string;
    referenceId: string;
  };
};

export async function startDelivery(input: { type: "reserve" | "borrow"; referenceId: string }): Promise<DeliveryActionResponse> {
  return requestJson<DeliveryActionResponse>(API_PATH.delivery, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "start",
      type: input.type,
      referenceId: input.referenceId,
    }),
  });
}

export async function finishDelivery(input: { type: "reserve" | "borrow"; referenceId: string }): Promise<DeliveryActionResponse> {
  return requestJson<DeliveryActionResponse>(API_PATH.delivery, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "finish",
      type: input.type,
      referenceId: input.referenceId,
    }),
  });
}
