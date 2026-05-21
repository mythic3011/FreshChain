import { screen } from "@testing-library/react";
import { describe, expect, it, vi, beforeEach } from "vitest";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { ReportingPage } from "./ReportingPage";

const user = {
  username: "alice",
  role: "Admin",
  locationId: "S001",
  locationType: "shop",
};

describe("ReportingPage", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it("shows backend error when reporting api is unavailable", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({
      ok: false,
      status: 404,
      headers: { get: () => "application/problem+json" },
      json: async () => ({ detail: "Unsupported reporting endpoint" }),
    }));

    renderWithProviders(
      <MemoryRouter initialEntries={["/reporting/overview"]}>
        <Routes>
          <Route path="/reporting/*" element={<ReportingPage user={user} />} />
        </Routes>
      </MemoryRouter>
    );
    expect(await screen.findByText("This information is not available right now.")).toBeInTheDocument();
  });
});
