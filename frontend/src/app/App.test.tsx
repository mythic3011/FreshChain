import { screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { renderWithProviders } from "@test/render";
import { App } from "./App";

const { mockAdapter } = vi.hoisted(() => ({
  mockAdapter: {
    loadProviders: vi.fn(),
    startProviderLogin: vi.fn(),
    fetchSession: vi.fn(),
    logout: vi.fn(),
  },
}));

vi.mock("@modules/auth/adapter", () => ({
  authAdapter: mockAdapter,
}));

vi.mock("@modules/auth/AuthGatewayPage", () => ({
  AuthGatewayPage: () => <div>Auth Gateway</div>,
}));

vi.mock("@modules/admin/AdminPage", () => ({
  AdminPage: () => <div>Admin Module</div>,
}));

vi.mock("@modules/inventory/InventoryPage", () => ({
  InventoryPage: () => <div>Inventory Module</div>,
}));

vi.mock("@modules/delivery/DeliveryPage", () => ({
  DeliveryPage: () => <div>Delivery Module</div>,
}));

vi.mock("@modules/requests/RequestsPage", () => ({
  RequestsPage: () => <div>Requests Module</div>,
}));

vi.mock("@modules/reporting/ReportingPage", () => ({
  ReportingPage: () => <div>Reporting Module</div>,
}));

describe("App routing/session", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("redirects unauthenticated users to /auth", async () => {
    mockAdapter.fetchSession.mockResolvedValue({ authenticated: false, csrfToken: "token-1" });

    renderWithProviders(
      <MemoryRouter initialEntries={["/inventory"]}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText("Auth Gateway")).toBeInTheDocument();
  });

  it("loads authenticated users into role default module", async () => {
    mockAdapter.fetchSession.mockResolvedValue({
      authenticated: true,
      user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
      csrfToken: "token-1",
    });

    renderWithProviders(
      <MemoryRouter initialEntries={["/"]}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText("alice")).toBeInTheDocument();
    expect(screen.getAllByText("Admin").length).toBeGreaterThan(0);
    expect(screen.getAllByRole("link", { name: "Admin" }).length).toBeGreaterThan(0);
  });

  it("routes store staff to inventory section defaults", async () => {
    mockAdapter.fetchSession.mockResolvedValue({
      authenticated: true,
      user: { username: "bob", role: "StoreStaff", locationId: "S009", locationType: "shop" },
      csrfToken: "token-1",
    });

    renderWithProviders(
      <MemoryRouter initialEntries={["/"]}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText(/bob/i)).toBeInTheDocument();
    expect(screen.getAllByRole("link", { name: "Inventory" }).length).toBeGreaterThan(0);
    expect(screen.queryByRole("link", { name: "Delivery" })).not.toBeInTheDocument();
  });

  it("logout returns to /auth", async () => {
    mockAdapter.fetchSession.mockResolvedValue({
      authenticated: true,
      user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
      csrfToken: "token-1",
    });
    mockAdapter.logout.mockResolvedValue(undefined);

    renderWithProviders(
      <MemoryRouter initialEntries={["/admin"]}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText("alice")).toBeInTheDocument();
    const logoutButton = await screen.findByRole("button", { name: "Logout" });
    logoutButton.click();

    await waitFor(() => {
      expect(mockAdapter.logout).toHaveBeenCalledWith("token-1");
    });
    expect(await screen.findByText("Auth Gateway")).toBeInTheDocument();
  });

  it("redirects authenticated users with unknown role to /auth", async () => {
    mockAdapter.fetchSession.mockResolvedValue({
      authenticated: true,
      user: { username: "alice", role: "UnknownRole", locationId: "S001", locationType: "shop" },
      csrfToken: "token-1",
    });

    renderWithProviders(
      <MemoryRouter initialEntries={["/admin"]}>
        <App />
      </MemoryRouter>
    );

    expect(await screen.findByText("Auth Gateway")).toBeInTheDocument();
  });
});
