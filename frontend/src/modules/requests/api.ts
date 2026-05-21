import { requireModulePayload } from "@shared/apiContracts";
import { API_PATH } from "@shared/apiPaths";
import type { EntityIdentity } from "@shared/entityIdentity";
import { jsonRequest, requestJson } from "@shared/http";

export type BorrowItem = {
  requestId: string;
  fromShopId: string;
  toShopId: string;
  fruitId: string;
  quantity: number;
  status: string;
  createdAt: string;
  request: EntityIdentity;
  fromShop: EntityIdentity;
  toShop: EntityIdentity;
  fruit: EntityIdentity;
};

export type ReservationItem = {
  reservationId: string;
  fruitId: string;
  shopId: string;
  quantity: string;
  status: string;
  reserveDate: string;
  reservation: EntityIdentity;
  fruit: EntityIdentity;
  shop: EntityIdentity;
};

export type RequestsResponse = {
  module: string;
  status: string;
  data: {
    viewMode: "admin-overview" | "store-operations";
    allowedSections: string[];
    capabilities: {
      canCreateBorrow: boolean;
      canApproveBorrow: boolean;
      canRejectBorrow: boolean;
      canCancelBorrow: boolean;
      canCreateReservation: boolean;
      canCancelReservation: boolean;
    };
    summary: {
      inboxCount: number;
      outboxCount: number;
      reservationCount: number;
      pendingApprovalCount: number;
    };
    borrow: {
      inbox: BorrowItem[];
      outbox: BorrowItem[];
      network: BorrowItem[];
    };
    reservations: {
      mine: ReservationItem[];
      network: ReservationItem[];
    };
  };
};

export async function getRequestsStatus(): Promise<RequestsResponse> {
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "GET",
    credentials: "same-origin",
  });
  return requireModulePayload<RequestsResponse["data"]>(response, "requests");
}

export type RequestsActionResponse = {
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

export async function createBorrowRequest(input: {
  toShopId: string;
  fruitId: string;
  quantity: number;
}): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "create",
      toShopId: input.toShopId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}

export async function approveBorrowRequest(requestId: string): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "approve",
      requestId,
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}

export async function rejectBorrowRequest(requestId: string): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "reject",
      requestId,
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}

export async function addReservation(input: {
  reservationId: string;
  fruitId: string;
  quantity: number;
  reserveDate: string;
  status?: string;
}): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "add",
      reservationId: input.reservationId,
      fruitId: input.fruitId,
      quantity: input.quantity,
      reserveDate: input.reserveDate,
      status: input.status ?? "Pending",
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}

export async function cancelBorrowRequest(requestId: string): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "cancel-borrow",
      requestId,
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}

export async function cancelReservation(reservationId: string): Promise<RequestsActionResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest({
      action: "cancel-reservation",
      reservationId,
    }, { csrfToken }),
  });
  return requireModulePayload<RequestsActionResponse["data"]>(response, "requests");
}
