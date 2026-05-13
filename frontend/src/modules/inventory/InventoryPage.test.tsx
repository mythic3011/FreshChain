import { screen } from "@testing-library/react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { InventoryPage } from "./InventoryPage";

const user = {
  username: "alice",
  role: "StoreStaff",
  locationId: "S001",
  locationType: "shop",
};

describe("InventoryPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("shows user-safe error when inventory data is unavailable", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: false,
      status: 404,
      headers: { get: () => "application/problem+json" },
      json: async () => ({ detail: "Unsupported inventory endpoint" }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/inventory/records"]}>
        <Routes>
          <Route path="/inventory/*" element={<InventoryPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("This information is not available right now.")).toBeInTheDocument();
  });
});
