import { fireEvent, screen, waitFor } from "@testing-library/react";
import { renderWithProviders } from "@test/render";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { CommandIntentProvider } from "@app/intent/CommandIntentStore";
import { SearchIndexProvider } from "@app/search/SearchIndexStore";
import { AppShellLayout } from "./AppShellLayout";

const adminUser = {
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

function renderShell(user: typeof adminUser, initialPath: string) {
  const onLogout = vi.fn().mockResolvedValue(undefined);
  renderWithProviders(
    <MemoryRouter initialEntries={[initialPath]}>
      <CommandIntentProvider>
        <SearchIndexProvider>
          <Routes>
            <Route element={<AppShellLayout user={user} onLogout={onLogout} />}>
              <Route path="/admin/overview" element={<div>Admin child</div>} />
              <Route path="/inventory/stock" element={<div>Inventory child</div>} />
            </Route>
          </Routes>
        </SearchIndexProvider>
      </CommandIntentProvider>
    </MemoryRouter>
  );
}

describe("AppShellLayout", () => {
  it("renders header context, footer nav, and outlet content", () => {
    renderShell(adminUser, "/admin/overview");

    expect(screen.getByText("FreshChain")).toBeInTheDocument();
    expect(screen.getAllByText("Admin").length).toBeGreaterThan(0);
    expect(screen.getByRole("button", { name: "Refresh module" })).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Logout" })).toBeInTheDocument();
    expect(screen.getByText("Admin child")).toBeInTheDocument();
    expect(screen.getAllByRole("link", { name: "Inventory" }).length).toBeGreaterThan(0);
  });

  it("filters module nav by role", () => {
    renderShell(storeStaffUser, "/inventory/stock");

    expect(screen.queryByRole("link", { name: "Admin" })).not.toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Delivery" })).not.toBeInTheDocument();
    expect(screen.getAllByRole("link", { name: "Inventory" }).length).toBeGreaterThan(0);
    expect(screen.getAllByRole("link", { name: "Requests" }).length).toBeGreaterThan(0);
    expect(screen.getAllByRole("link", { name: "Reporting" }).length).toBeGreaterThan(0);
  });

  it("closes command search after selecting a result", async () => {
    renderShell(adminUser, "/admin/overview");

    fireEvent.click(screen.getByRole("button", { name: "Open search" }));
    expect(await screen.findByPlaceholderText("Type route, action, or loaded ID...")).toBeInTheDocument();

    fireEvent.click(screen.getByText("Admin · Overview"));

    await waitFor(() => {
      expect(screen.queryByPlaceholderText("Type route, action, or loaded ID...")).not.toBeInTheDocument();
    });
    expect(screen.getByText("Admin child")).toBeInTheDocument();
  });
});
