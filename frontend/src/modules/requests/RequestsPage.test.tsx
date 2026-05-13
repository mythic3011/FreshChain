import { screen } from "@testing-library/react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { RequestsPage } from "./RequestsPage";

const user = {
  username: "alice",
  role: "StoreStaff",
  locationId: "S001",
  locationType: "shop",
};

describe("RequestsPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("shows backend error when requests api is unavailable", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: false,
      status: 404,
      headers: { get: () => "application/problem+json" },
      json: async () => ({ detail: "Unsupported requests endpoint" }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/requests/records"]}>
        <Routes>
          <Route path="/requests/*" element={<RequestsPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("This information is not available right now.")).toBeInTheDocument();
  });
});
