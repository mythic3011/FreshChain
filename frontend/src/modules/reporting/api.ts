import { requireModulePayload } from "@shared/apiContracts";
import { API_PATH } from "@shared/apiPaths";
import type { EntityIdentity } from "@shared/entityIdentity";
import { jsonRequest, requestJson } from "@shared/http";

export type ReportingInsight = {
  id: string;
  title: string;
  whatChanged: string;
  whyItMatters: string;
  recommendedAction: string;
  severity: "low" | "medium" | "high";
};

export type DemandPayload = {
  aggregatedNeeds: Array<{ fruitId: string; totalQuantity: number; fruit: EntityIdentity }>;
  reserveNeeds: Array<{
    reservationId: string;
    fruitId: string;
    shopId: string;
    quantity: number;
    status: string;
    reserveDate: string;
    reservation: EntityIdentity;
    fruit: EntityIdentity;
    shop: EntityIdentity;
  }>;
  byStatus: Array<{ status: string; count: number }>;
  byLocation: Array<{ locationId: string; count: number; location: EntityIdentity }>;
};

export type ConsumptionPayload = {
  deliveries: Array<{
    deliveryId: string;
    type: string;
    referenceId: string;
    fruitId: string;
    toLocation: string;
    deliveredAt: string;
    deliveredTime: string;
    delivery: EntityIdentity;
    reference: EntityIdentity;
    fruit: EntityIdentity;
    toLocationIdentity: EntityIdentity;
  }>;
  seasonality: Array<{ season: string; count: number }>;
  throughput: Array<{ fruitId: string; throughputScore: number; fruit: EntityIdentity }>;
};

export type ForecastPayload = {
  skuPressure: Array<{ fruitId: string; pressure: number; fruit: EntityIdentity }>;
  leadTimeSignals: Array<{ fruitId: string; leadTimeDays: number; fruit: EntityIdentity }>;
  recommendations: Array<{ id: string; title: string; action: string; severity: string }>;
};

export type ReportingResponse = {
  module: string;
  status: string;
  data: {
    viewMode: "admin" | "store" | "warehouse";
    allowedSections: string[];
    summary: {
      reserveRecordCount: number;
      aggregatedItemCount: number;
      highRiskFruitCount: number;
      forecastHotspotCount: number;
    };
    activeFilters: {
      scopeType: string;
      scopeValue: string;
    };
    insights: ReportingInsight[];
    demand: DemandPayload;
    consumption: ConsumptionPayload;
    forecast: ForecastPayload;
  };
};

export type ReportingQueryRequest = {
  section: "demand" | "consumption" | "forecast";
  scopeType: "shop" | "city" | "country" | "none";
  scopeValue?: string;
  filters?: {
    season?: string;
    status?: string;
    fruitId?: string;
  };
};

export type ReportingQueryResponse = {
  module: string;
  status: string;
  data: {
    section: "demand" | "consumption" | "forecast";
    activeFilters: Record<string, string>;
    summary: Record<string, number>;
    insights: ReportingInsight[];
    payload: DemandPayload | ConsumptionPayload | ForecastPayload;
  };
};

export type ReportingExportRequest = {
  exportType: "reserve-needs-csv" | "demand-summary-csv" | "forecast-csv";
  scopeType: "shop" | "city" | "country" | "none";
  scopeValue?: string;
  filters?: Record<string, string>;
};

export type ReportingExportResponse = {
  module: string;
  status: string;
  data: {
    exportType: string;
    generatedAt: string;
    rows: number;
    message: string;
  };
};

export async function getReportingStatus(): Promise<ReportingResponse> {
  const response = await requestJson<unknown>(API_PATH.reporting, {
    method: "GET",
    credentials: "same-origin",
  });
  return requireModulePayload<ReportingResponse["data"]>(response, "reporting");
}

export async function queryReportingSection(payload: ReportingQueryRequest): Promise<ReportingQueryResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.reportingQuery, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest(payload, { csrfToken }),
  });
  return requireModulePayload<ReportingQueryResponse["data"]>(response, "reporting");
}

export async function exportReporting(payload: ReportingExportRequest): Promise<ReportingExportResponse> {
  const csrfToken = await getCsrfToken();
  const response = await requestJson<unknown>(API_PATH.reportingExport, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest(payload, { csrfToken }),
  });
  return requireModulePayload<ReportingExportResponse["data"]>(response, "reporting");
}

async function getCsrfToken(): Promise<string> {
  const session = await requestJson<{ csrfToken?: string }>(API_PATH.authSession, {
    method: "GET",
    credentials: "same-origin",
  });
  return session.csrfToken ?? "";
}
