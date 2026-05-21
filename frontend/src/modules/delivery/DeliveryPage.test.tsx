import { screen } from "@testing-library/react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { DeliveryPage } from "./DeliveryPage";

const user = {
  username: "alice",
  role: "WarehouseStaff",
  locationId: "W001",
  locationType: "warehouse",
};

describe("DeliveryPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("renders delivery overview", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: true,
      headers: { get: () => "application/json" },
      json: async () => ({
        module: "delivery",
        status: "ready",
        data: {
          viewMode: "warehouse-operations",
          allowedSections: ["queue", "start", "finish"],
          capabilities: {
            canStartDelivery: true,
            canFinishDelivery: true,
          },
          summary: {
            pendingCount: 2,
            activeCount: 1,
            completedRecentCount: 3,
          },
          queue: [],
          recent: [],
          referenceOptionsByType: {
            borrow: [],
            reserve: [],
          },
        },
      }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/delivery/queue"]}>
        <Routes>
          <Route path="/delivery/*" element={<DeliveryPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("Delivery Decision Surface")).toBeInTheDocument();
  });
});
