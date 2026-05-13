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
    vi.stubGlobal("fetch", vi.fn().mockImplementation(async (input: RequestInfo | URL) => {
      const url = String(input);
      if (url.includes("/api/v1/delivery")) {
        return {
          ok: true,
          headers: { get: () => "application/json" },
          json: async () => ({ module: "delivery", status: "ready" }),
        } as unknown as Response;
      }
      return {
        ok: true,
        headers: { get: () => "application/json" },
        json: async () => ({
          module: "requests",
          status: "ready",
          data: { borrow: { sent: [], received: [] }, reservations: [] },
        }),
      } as unknown as Response;
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/delivery/actions"]}>
        <Routes>
          <Route path="/delivery/*" element={<DeliveryPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("Delivery Overview")).toBeInTheDocument();
  });
});
