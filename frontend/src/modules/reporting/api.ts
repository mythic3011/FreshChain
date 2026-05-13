import { requestJson } from "@shared/http";
import { API_PATH } from "@shared/apiPaths";

export type ReserveNeedItem = {
  reservationId: string;
  fruitId: string;
  shopId: string;
  quantity: string;
  status: string;
  reserveDate: string;
};

export type AggregatedNeedItem = {
  fruitId: string;
  totalQuantity: number;
};

export type ReportingResponse = {
  module: string;
  status: string;
  data: {
    filters: {
      filterType: string;
      filterValue: string;
    };
    reserveNeeds: ReserveNeedItem[];
    aggregatedNeeds: AggregatedNeedItem[];
  };
};

export async function getReportingStatus(): Promise<ReportingResponse> {
  return requestJson<ReportingResponse>(API_PATH.reporting, {
    method: "GET",
    credentials: "same-origin",
  });
}

export async function getReportingStatusWithFilter(filter?: {
  filterType?: "shop" | "city" | "country";
  filterValue?: string;
}): Promise<ReportingResponse> {
  const params = new URLSearchParams();
  if (filter?.filterType) {
    params.set("filterType", filter.filterType);
  }
  if (filter?.filterValue) {
    params.set("filterValue", filter.filterValue);
  }
  const suffix = params.toString();
  const url = suffix ? `${API_PATH.reporting}?${suffix}` : API_PATH.reporting;
  return requestJson<ReportingResponse>(url, {
    method: "GET",
    credentials: "same-origin",
  });
}
