import { requestJson } from "@shared/http";
import { API_PATH } from "@shared/apiPaths";

export type BorrowItem = {
  requestId: string;
  fromShopId: string;
  toShopId: string;
  fruitId: string;
  quantity: number;
  status: string;
  createdAt: string;
};

export type ReservationItem = {
  reservationId: string;
  fruitId: string;
  shopId: string;
  quantity: string;
  status: string;
  reserveDate: string;
};

export type RequestsResponse = {
  module: string;
  status: string;
  data: {
    borrow: {
      sent: BorrowItem[];
      received: BorrowItem[];
    };
    reservations: ReservationItem[];
  };
};

export async function getRequestsStatus(): Promise<RequestsResponse> {
  return requestJson<RequestsResponse>(API_PATH.requests, {
    method: "GET",
    credentials: "same-origin",
  });
}

export type RequestsActionResponse = {
  module: string;
  status: string;
  data: {
    success: boolean;
    action: string;
  };
};

export async function createBorrowRequest(input: {
  toShopId: string;
  fruitId: string;
  quantity: number;
}): Promise<RequestsActionResponse> {
  return requestJson<RequestsActionResponse>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "create",
      fromShopId: input.toShopId,
      fruitId: input.fruitId,
      quantity: input.quantity,
    }),
  });
}

export async function approveBorrowRequest(requestId: string): Promise<RequestsActionResponse> {
  return requestJson<RequestsActionResponse>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "approve",
      requestId,
    }),
  });
}

export async function rejectBorrowRequest(requestId: string): Promise<RequestsActionResponse> {
  return requestJson<RequestsActionResponse>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "reject",
      requestId,
    }),
  });
}

export async function addReservation(input: {
  reservationId: string;
  fruitId: string;
  quantity: number;
  reserveDate: string;
  status?: string;
}): Promise<RequestsActionResponse> {
  return requestJson<RequestsActionResponse>(API_PATH.requests, {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      action: "add",
      reservationId: input.reservationId,
      fruitId: input.fruitId,
      quantity: input.quantity,
      reserveDate: input.reserveDate,
      status: input.status ?? "Pending",
    }),
  });
}
