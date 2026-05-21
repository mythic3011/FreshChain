import { requireModulePayload } from "@shared/apiContracts";
import { API_PATH } from "@shared/apiPaths";
import type { EntityIdentity } from "@shared/entityIdentity";
import { jsonRequest, requestJson } from "@shared/http";

export type DeliveryQueueItem = {
  deliveryId: string;
  type: string;
  referenceId: string;
  fruitId: string;
  fromLocationId: string;
  toLocationId: string;
  status: string;
  createdAt: string;
  completedAt: string;
  delivery: EntityIdentity;
  reference: EntityIdentity;
  fruit: EntityIdentity;
  fromLocation: EntityIdentity;
  toLocation: EntityIdentity;
};

export type DeliveryResponse = {
  module: string;
  status: string;
  data: {
    viewMode: "admin-overview" | "warehouse-operations";
    allowedSections: string[];
    capabilities: {
      canStartDelivery: boolean;
      canFinishDelivery: boolean;
    };
    summary: {
      pendingCount: number;
      activeCount: number;
      completedRecentCount: number;
    };
    queue: DeliveryQueueItem[];
    recent: DeliveryQueueItem[];
    referenceOptionsByType: {
      borrow: EntityIdentity[];
      reserve: EntityIdentity[];
    };
  };
};

export async function getDeliveryStatus(): Promise<DeliveryResponse> {
  const response = await requestJson<unknown>(API_PATH.delivery, {
    method: "GET",
    credentials: "same-origin",
  });
  return requireModulePayload<DeliveryResponse["data"]>(response, "delivery");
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

async function getCsrfToken(): Promise<string> {
  const session = await requestJson<{ csrfToken?: string }>(API_PATH.authSession, {
    method: "GET",
    credentials: "same-origin",
  });
  return session.csrfToken ?? "";
}

export async function startDelivery(input: { type: "reserve" | "borrow"; referenceId: string }): Promise<DeliveryActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.delivery, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "start",
      type: input.type,
      referenceId: input.referenceId,
    }, { csrfToken }),
  });
  return requireModulePayload<DeliveryActionResponse["data"]>(response, "delivery");
}

export async function finishDelivery(input: { type: "reserve" | "borrow"; referenceId: string }): Promise<DeliveryActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.delivery, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "finish",
      type: input.type,
      referenceId: input.referenceId,
    }, { csrfToken }),
  });
  return requireModulePayload<DeliveryActionResponse["data"]>(response, "delivery");
}
