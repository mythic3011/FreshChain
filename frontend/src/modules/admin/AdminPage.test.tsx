import { screen } from "@testing-library/react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { AdminPage } from "./AdminPage";

const user = {
  username: "alice",
  role: "Admin",
  locationId: "S001",
  locationType: "shop",
};

describe("AdminPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("shows admin overview from payload", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: true,
      headers: { get: () => "application/json" },
      json: async () => ({
        module: "admin",
        status: "ready",
        data: {
          countries: [{ countryId: "C001", countryName: "Wonderland" }],
          cities: [],
          shops: [],
          warehouses: [],
          fruits: [],
          users: [],
        },
      }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/admin/overview"]}>
        <Routes>
          <Route path="/admin/*" element={<AdminPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("Admin Workspace")).toBeInTheDocument();
    expect(screen.getByText("Admin decision snapshot")).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Countries" })).toBeInTheDocument();
  });

  it("shows retry on error", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: false,
      status: 404,
      headers: { get: () => "application/problem+json" },
      json: async () => ({ detail: "missing" }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/admin/catalog/countries"]}>
        <Routes>
          <Route path="/admin/*" element={<AdminPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("This information is not available right now.")).toBeInTheDocument();
  });
});
