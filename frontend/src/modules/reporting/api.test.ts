import { beforeEach, describe, expect, it, vi } from "vitest";
import { API_PATH } from "@shared/apiPaths";

const { mockRequestJson } = vi.hoisted(() => ({
  mockRequestJson: vi.fn(),
}));

vi.mock("@shared/http", async () => {
  const actual = await vi.importActual<typeof import("@shared/http")>("@shared/http");
  return {
    ...actual,
    requestJson: mockRequestJson,
  };
});

import { exportReporting, getReportingStatus, queryReportingSection } from "./api";

describe("modules/reporting/api", () => {
  beforeEach(() => {
    mockRequestJson.mockReset();
  });

  it("loads reporting status through the reporting endpoint", async () => {
    const payload = {
      module: "reporting",
      status: "ready",
      data: {
        viewMode: "admin",
        allowedSections: ["overview"],
        summary: {
          reserveRecordCount: 0,
          aggregatedItemCount: 0,
          highRiskFruitCount: 0,
          forecastHotspotCount: 0,
        },
        activeFilters: {
          scopeType: "none",
          scopeValue: "",
        },
        insights: [],
        demand: {
          aggregatedNeeds: [],
          reserveNeeds: [],
          byStatus: [],
          byLocation: [],
        },
        consumption: {
          deliveries: [],
          seasonality: [],
          throughput: [],
        },
        forecast: {
          skuPressure: [],
          leadTimeSignals: [],
          recommendations: [],
        },
      },
    };
    mockRequestJson.mockResolvedValue(payload);

    await expect(getReportingStatus()).resolves.toEqual(payload);
    expect(mockRequestJson).toHaveBeenCalledWith(API_PATH.reporting, {
      method: "GET",
      credentials: "same-origin",
    });
  });

  it("posts reporting query requests with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-1" })
      .mockResolvedValueOnce({
        module: "reporting",
        status: "ready",
        data: {
          section: "demand",
          activeFilters: {},
          summary: {},
          insights: [],
          payload: {
            aggregatedNeeds: [],
            reserveNeeds: [],
            byStatus: [],
            byLocation: [],
          },
        },
      });

    await queryReportingSection({
      section: "demand",
      scopeType: "shop",
      scopeValue: "S001",
      filters: {
        season: "summer",
        status: "Pending",
        fruitId: "F001",
      },
    });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.reportingQuery, {
      method: "POST",
      credentials: "same-origin",
      headers: {
        "Content-Type": "application/json",
        "X-CSRF-Token": "csrf-1",
      },
      body: JSON.stringify({
        section: "demand",
        scopeType: "shop",
        scopeValue: "S001",
        filters: {
          season: "summer",
          status: "Pending",
          fruitId: "F001",
        },
      }),
    });
  });

  it("posts reporting export requests with csrf protection", async () => {
    mockRequestJson
      .mockResolvedValueOnce({ csrfToken: "csrf-2" })
      .mockResolvedValueOnce({
        module: "reporting",
        status: "ready",
        data: {
          exportType: "forecast-csv",
          generatedAt: "2026-05-14T00:00:00Z",
          rows: 1,
          message: "ok",
        },
      });

    await exportReporting({
      exportType: "forecast-csv",
      scopeType: "city",
      scopeValue: "C001",
      filters: {
        season: "summer",
        status: "Pending",
      },
    });

    expect(mockRequestJson).toHaveBeenNthCalledWith(2, API_PATH.reportingExport, expect.objectContaining({
      method: "POST",
      body: JSON.stringify({
        exportType: "forecast-csv",
        scopeType: "city",
        scopeValue: "C001",
        filters: {
          season: "summer",
          status: "Pending",
        },
      }),
    }));
  });

  it("rejects incomplete reporting payloads as a contract gap", async () => {
    mockRequestJson.mockResolvedValue({
      module: "reporting",
      status: "ready",
    });

    await expect(getReportingStatus()).rejects.toThrow("This information is not available right now.");
  });
});
