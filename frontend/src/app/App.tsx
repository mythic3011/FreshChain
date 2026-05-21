import { Suspense, lazy, useEffect, useState } from "react";
import { Navigate, useNavigate, useRoutes, type RouteObject } from "react-router-dom";
import { AppShellLayout } from "./layout/AppShellLayout";
import { PageStateError } from "./ui/PageStateError";
import { PageStateLoading } from "./ui/PageStateLoading";
import { CommandIntentProvider } from "./intent/CommandIntentStore";
import { SearchIndexProvider } from "./search/SearchIndexStore";
import type { SessionUser } from "@shared/api";
import { toUserErrorMessage, USER_ERROR_COPY } from "@shared/errors";
import {
  AUTH_PATH,
  allowedModules,
  resolveModuleRootRedirect,
  resolveRoleDefaultPath,
  type ModuleKey,
} from "@shared/routing";
import { authAdapter } from "@modules/auth/adapter";

const AuthGatewayPage = lazy(() =>
  import("@modules/auth/AuthGatewayPage").then((m) => ({ default: m.AuthGatewayPage }))
);
const AdminPage = lazy(() =>
  import("@modules/admin/AdminPage").then((m) => ({ default: m.AdminPage }))
);
const InventoryPage = lazy(() =>
  import("@modules/inventory/InventoryPage").then((m) => ({ default: m.InventoryPage }))
);
const DeliveryPage = lazy(() =>
  import("@modules/delivery/DeliveryPage").then((m) => ({ default: m.DeliveryPage }))
);
const RequestsPage = lazy(() =>
  import("@modules/requests/RequestsPage").then((m) => ({ default: m.RequestsPage }))
);
const ReportingPage = lazy(() =>
  import("@modules/reporting/ReportingPage").then((m) => ({ default: m.ReportingPage }))
);

type ModuleRoute = {
  module: ModuleKey;
  render: (user: SessionUser) => JSX.Element;
};

const MODULE_ROUTES: ModuleRoute[] = [
  {
    module: "admin",
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <AdminPage user={user} />
      </Suspense>
    ),
  },
  {
    module: "inventory",
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <InventoryPage user={user} />
      </Suspense>
    ),
  },
  {
    module: "delivery",
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <DeliveryPage user={user} />
      </Suspense>
    ),
  },
  {
    module: "requests",
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <RequestsPage user={user} />
      </Suspense>
    ),
  },
  {
    module: "reporting",
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <ReportingPage user={user} />
      </Suspense>
    ),
  },
];

function SessionGate() {
  const [loading, setLoading] = useState(true);
  const [user, setUser] = useState<SessionUser | null>(null);
  const [csrfToken, setCsrfToken] = useState("");
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();

  async function loadSession() {
    try {
      setError(null);
      const session = await authAdapter.fetchSession();
      setCsrfToken(session.csrfToken ?? "");
      setUser(session.authenticated ? session.user : null);
    } catch (err) {
      setError(toUserErrorMessage(err, USER_ERROR_COPY.sessionLoad));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadSession();
  }, []);

  async function handleLogout() {
    await authAdapter.logout(csrfToken);
    setUser(null);
    navigate(AUTH_PATH, { replace: true });
  }

  let routes: RouteObject[];
  if (loading) {
    routes = [{ path: "*", element: <PageStateLoading label="Loading session..." /> }];
  } else if (error) {
    routes = [{ path: "*", element: <PageStateError message={error} onRetry={() => void loadSession()} /> }];
  } else if (!user) {
    routes = [{ path: "*", element: <Navigate to={AUTH_PATH} replace /> }];
  } else {
    const defaultRoute = resolveRoleDefaultPath(user.role);
    const visibleModules = allowedModules(user.role);
    if (!defaultRoute || visibleModules.length === 0) {
      routes = [{ path: "*", element: <Navigate to={AUTH_PATH} replace /> }];
    } else {
      const moduleChildren: RouteObject[] = [
        { index: true, element: <Navigate to={defaultRoute} replace /> },
        ...MODULE_ROUTES
          .filter((route) => visibleModules.some((allowed) => allowed.key === route.module))
          .map((route) => ({
            path: `${route.module}/*`,
            element: route.render(user),
          })),
        ...visibleModules.map((module) => ({
          path: module.key,
          element: <Navigate to={resolveModuleRootRedirect(user.role, module.key) ?? defaultRoute} replace />,
        })),
        { path: "*", element: <Navigate to={defaultRoute} replace /> },
      ];
      routes = [
        {
          path: "/",
          element: (
            <CommandIntentProvider>
              <SearchIndexProvider>
                <AppShellLayout user={user} onLogout={handleLogout} />
              </SearchIndexProvider>
            </CommandIntentProvider>
          ),
          children: moduleChildren,
        },
      ];
    }
  }

  return useRoutes(routes);
}

export function App() {
  return useRoutes([
    {
      path: AUTH_PATH,
      element: (
        <Suspense fallback={<PageStateLoading label="Loading page..." />}>
          <AuthGatewayPage />
        </Suspense>
      ),
    },
    { path: "/*", element: <SessionGate /> },
  ]);
}
