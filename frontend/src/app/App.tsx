import { Suspense, lazy, useEffect, useState } from "react";
import { Navigate, useNavigate, useRoutes, type RouteObject } from "react-router-dom";
import { AppShellLayout } from "./layout/AppShellLayout";
import { PageStateError } from "./ui/PageStateError";
import { PageStateLoading } from "./ui/PageStateLoading";
import type { SessionUser } from "@shared/api";
import { toUserErrorMessage, USER_ERROR_COPY } from "@shared/errors";
import { APP_PATH, allowedModulePaths, resolveRoleDefaultPath, type ModuleKey } from "@shared/routing";
import { authAdapter } from "@modules/auth/adapter";

const AuthGatewayPage = lazy(() =>
  import("@modules/auth/AuthGatewayPage").then((m) => ({ default: m.AuthGatewayPage }))
);
const StoreHomePage = lazy(() =>
  import("@modules/store/StoreHomePage").then((m) => ({ default: m.StoreHomePage }))
);
const WarehouseHomePage = lazy(() =>
  import("@modules/warehouse/WarehouseHomePage").then((m) => ({ default: m.WarehouseHomePage }))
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
  path: `/${ModuleKey}`;
  render: (user: SessionUser) => JSX.Element;
};

const MODULE_ROUTES: ModuleRoute[] = [
  {
    path: APP_PATH.store,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <StoreHomePage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.warehouse,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <WarehouseHomePage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.admin,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <AdminPage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.inventory,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <InventoryPage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.delivery,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <DeliveryPage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.requests,
    render: (user) => (
      <Suspense fallback={<PageStateLoading label="Loading module..." />}>
        <RequestsPage user={user} />
      </Suspense>
    ),
  },
  {
    path: APP_PATH.reporting,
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
    navigate(APP_PATH.auth, { replace: true });
  }

  let routes: RouteObject[];
  if (loading) {
    routes = [{ path: "*", element: <PageStateLoading label="Loading session..." /> }];
  } else if (error) {
    routes = [{ path: "*", element: <PageStateError message={error} onRetry={() => void loadSession()} /> }];
  } else if (!user) {
    routes = [{ path: "*", element: <Navigate to={APP_PATH.auth} replace /> }];
  } else {
    const defaultPath = resolveRoleDefaultPath(user.role);
    const allowedPaths = new Set(allowedModulePaths(user.role));
    if (!defaultPath || allowedPaths.size === 0) {
      routes = [{ path: "*", element: <Navigate to={APP_PATH.auth} replace /> }];
    } else {
      const moduleChildren: RouteObject[] = [
        ...MODULE_ROUTES
          .filter((route) => allowedPaths.has(route.path))
          .map((route) => ({
            path: route.path === APP_PATH.admin
              || route.path === APP_PATH.inventory
              || route.path === APP_PATH.delivery
              || route.path === APP_PATH.requests
              || route.path === APP_PATH.reporting
              ? `${route.path}/*`
              : route.path,
            element: route.render(user),
          })),
        { path: "*", element: <Navigate to={defaultPath} replace /> },
      ];
      routes = [
        {
          path: "/",
          element: <AppShellLayout user={user} onLogout={handleLogout} />,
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
      path: APP_PATH.auth,
      element: (
        <Suspense fallback={<PageStateLoading label="Loading page..." />}>
          <AuthGatewayPage />
        </Suspense>
      ),
    },
    { path: "/*", element: <SessionGate /> },
  ]);
}
