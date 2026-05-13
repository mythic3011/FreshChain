import { screen } from "@testing-library/react";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { AppShellLayout } from "./AppShellLayout";

const user = {
  username: "alice",
  role: "Admin",
  locationId: "S001",
  locationType: "shop",
};

const storeStaffUser = {
  username: "bob",
  role: "StoreStaff",
  locationId: "S002",
  locationType: "shop",
};

describe("AppShellLayout", () => {
  it("renders shell header, nav and children outlet", () => {
    const onLogout = vi.fn().mockResolvedValue(undefined);
    renderWithProviders(
      <MemoryRouter initialEntries={["/admin"]}>
        <Routes>
          <Route element={<AppShellLayout user={user} onLogout={onLogout} />}>
            <Route path="/admin" element={<div>Admin child</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.getByText("FreshChain")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Logout" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Admin" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Inventory" })).toBeInTheDocument();
    expect(screen.getByText("Admin child")).toBeInTheDocument();
  });

  it("shows only allowed nav items for store staff", () => {
    const onLogout = vi.fn().mockResolvedValue(undefined);
    renderWithProviders(
      <MemoryRouter initialEntries={["/inventory"]}>
        <Routes>
          <Route element={<AppShellLayout user={storeStaffUser} onLogout={onLogout} />}>
            <Route path="/inventory" element={<div>Inventory child</div>} />
          </Route>
        </Routes>
      </MemoryRouter>
    );

    expect(screen.queryByRole("link", { name: "Admin" })).not.toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Store Home" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Inventory" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Requests" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Reporting" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Warehouse Home" })).not.toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Delivery" })).not.toBeInTheDocument();
  });
});
