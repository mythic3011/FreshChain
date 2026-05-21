import { fireEvent, screen, waitFor } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { renderWithProviders } from "@test/render";
import { AuthGatewayPage } from "./AuthGatewayPage";

const { mockAdapter } = vi.hoisted(() => ({
  mockAdapter: {
    loadProviders: vi.fn(),
    startProviderLogin: vi.fn(),
    fetchSession: vi.fn(),
    logout: vi.fn(),
  },
}));

vi.mock("./adapter", () => ({
  authAdapter: mockAdapter,
}));

describe("AuthGatewayPage", () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it("renders provider list and local form when credentials provider is enabled", async () => {
    mockAdapter.loadProviders.mockResolvedValue({
      defaultProvider: "credentials",
      providers: [
        { id: "sso", type: "redirect", label: "Single Sign-On", enabled: true, priority: 10, startUrl: "/login/sso" },
        { id: "credentials", type: "credentials", label: "Username & Password", enabled: true, priority: 20 },
      ],
    });
    mockAdapter.fetchSession.mockResolvedValue({ authenticated: false, csrfToken: "token-1" });

    renderWithProviders(
      <MemoryRouter initialEntries={["/auth"]}>
        <Routes>
          <Route path="/auth" element={<AuthGatewayPage />} />
        </Routes>
      </MemoryRouter>
    );

    expect(await screen.findByRole("button", { name: "Continue with Single Sign-On" })).toBeInTheDocument();
    expect(screen.getByRole("textbox", { name: /Username/i })).toBeInTheDocument();
    expect(screen.getByLabelText(/Password/i)).toBeInTheDocument();
  });

  it("successful local login refreshes session and redirects to role default route", async () => {
    mockAdapter.loadProviders.mockResolvedValue({
      defaultProvider: "credentials",
      providers: [{ id: "credentials", type: "credentials", label: "Username & Password", enabled: true, priority: 20 }],
    });
    mockAdapter.fetchSession
      .mockResolvedValueOnce({ authenticated: false, csrfToken: "token-1" })
      .mockResolvedValueOnce({
        authenticated: true,
        user: { username: "alice", role: "Admin", locationId: "S001", locationType: "shop" },
        csrfToken: "token-2",
      });

    renderWithProviders(
      <MemoryRouter initialEntries={["/auth"]}>
        <Routes>
          <Route path="/auth" element={<AuthGatewayPage />} />
          <Route path="/admin/overview" element={<div>Admin Route</div>} />
        </Routes>
      </MemoryRouter>
    );

    fireEvent.change(await screen.findByRole("textbox", { name: /Username/i }), { target: { value: "alice" } });
    fireEvent.change(screen.getByLabelText(/Password/i), { target: { value: "secret" } });
    fireEvent.click(screen.getByRole("button", { name: "Sign In" }));

    await waitFor(() => {
      expect(mockAdapter.startProviderLogin).toHaveBeenCalledWith("credentials", {
        username: "alice",
        password: "secret",
      });
    });
    expect(await screen.findByText("Admin Route")).toBeInTheDocument();
  });

  it("SSO button triggers redirect flow", async () => {
    mockAdapter.loadProviders.mockResolvedValue({
      defaultProvider: "sso",
      providers: [{ id: "sso", type: "redirect", label: "Single Sign-On", enabled: true, priority: 10, startUrl: "/login/sso" }],
    });
    mockAdapter.fetchSession.mockResolvedValue({ authenticated: false, csrfToken: "token-1" });

    renderWithProviders(
      <MemoryRouter initialEntries={["/auth"]}>
        <Routes>
          <Route path="/auth" element={<AuthGatewayPage />} />
        </Routes>
      </MemoryRouter>
    );

    fireEvent.click(await screen.findByRole("button", { name: "Continue with Single Sign-On" }));

    await waitFor(() => {
      expect(mockAdapter.startProviderLogin).toHaveBeenCalledWith("sso");
    });
  });
});
