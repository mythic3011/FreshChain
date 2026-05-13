import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  BrowserRouter,
  Link,
  Navigate,
  Route,
  Routes,
  useLocation,
  useNavigate,
} from "react-router-dom";
import { fetchSession, logout, type SessionUser } from "./shared/api";

type ModuleKey =
  | "auth"
  | "admin"
  | "inventory"
  | "delivery"
  | "requests"
  | "reporting";

const ROLE_DEFAULT_ROUTE: Record<string, `/${ModuleKey}`> = {
  Admin: "/admin",
  StoreStaff: "/inventory",
  WarehouseStaff: "/delivery",
};

function moduleTitle(module: ModuleKey): string {
  return `${module.charAt(0).toUpperCase()}${module.slice(1)} Module`;
}

function LoadingScreen() {
  return (
    <main style={styles.main}>
      <p>Loading session...</p>
    </main>
  );
}

function ModulePage({ module, user }: { module: ModuleKey; user: SessionUser }) {
  return (
    <main style={styles.main}>
      <h1 style={styles.h1}>{moduleTitle(module)}</h1>
      <p style={styles.muted}>
        Logged in as <strong>{user.username}</strong> ({user.role})
      </p>
      <p style={styles.muted}>
        API + feature migration for this module is pending in the next slice.
      </p>
    </main>
  );
}

function AuthLanding() {
  return (
    <main style={styles.main}>
      <h1 style={styles.h1}>Auth Module</h1>
      <p style={styles.muted}>Sign in from the server login page to continue.</p>
      <a href="/login" style={styles.link}>
        Open Login
      </a>
    </main>
  );
}

function Shell({
  user,
  onLogout,
}: {
  user: SessionUser;
  onLogout: () => Promise<void>;
}) {
  return (
    <div style={styles.shell}>
      <header style={styles.header}>
        <div>
          <strong>FreshChain</strong>
          <span style={styles.headerMeta}> {user.username} · {user.role}</span>
        </div>
        <nav style={styles.nav}>
          <NavLink to="/admin" label="Admin" />
          <NavLink to="/inventory" label="Inventory" />
          <NavLink to="/delivery" label="Delivery" />
          <NavLink to="/requests" label="Requests" />
          <NavLink to="/reporting" label="Reporting" />
          <button style={styles.logout} onClick={onLogout}>
            Logout
          </button>
        </nav>
      </header>
      <Routes>
        <Route path="/admin" element={<ModulePage module="admin" user={user} />} />
        <Route
          path="/inventory"
          element={<ModulePage module="inventory" user={user} />}
        />
        <Route
          path="/delivery"
          element={<ModulePage module="delivery" user={user} />}
        />
        <Route
          path="/requests"
          element={<ModulePage module="requests" user={user} />}
        />
        <Route
          path="/reporting"
          element={<ModulePage module="reporting" user={user} />}
        />
        <Route
          path="*"
          element={
            <Navigate to={ROLE_DEFAULT_ROUTE[user.role] ?? "/inventory"} replace />
          }
        />
      </Routes>
    </div>
  );
}

function NavLink({ to, label }: { to: `/${ModuleKey}`; label: string }) {
  const location = useLocation();
  const active = location.pathname === to;
  return (
    <Link to={to} style={{ ...styles.navLink, ...(active ? styles.navLinkActive : {}) }}>
      {label}
    </Link>
  );
}

function App() {
  const [loading, setLoading] = useState(true);
  const [user, setUser] = useState<SessionUser | null>(null);
  const navigate = useNavigate();

  useEffect(() => {
    void (async () => {
      try {
        const session = await fetchSession();
        setUser(session.authenticated ? session.user : null);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  async function handleLogout() {
    await logout();
    setUser(null);
    navigate("/auth", { replace: true });
  }

  if (loading) {
    return <LoadingScreen />;
  }

  return (
    <Routes>
      <Route path="/auth" element={<AuthLanding />} />
      <Route
        path="/*"
        element={
          user ? (
            <Shell user={user} onLogout={handleLogout} />
          ) : (
            <Navigate to="/auth" replace />
          )
        }
      />
    </Routes>
  );
}

const styles: Record<string, React.CSSProperties> = {
  shell: { minHeight: "100vh", fontFamily: "system-ui, sans-serif", background: "#f8fafc" },
  header: {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    padding: "12px 20px",
    borderBottom: "1px solid #e2e8f0",
    background: "#ffffff",
    position: "sticky",
    top: 0,
  },
  headerMeta: { color: "#475569", marginLeft: 8, fontSize: 14 },
  nav: { display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" },
  navLink: {
    padding: "6px 10px",
    borderRadius: 6,
    textDecoration: "none",
    color: "#334155",
    fontSize: 14,
  },
  navLinkActive: { background: "#e2e8f0", color: "#0f172a" },
  logout: {
    border: "1px solid #cbd5e1",
    background: "white",
    borderRadius: 6,
    padding: "6px 10px",
    cursor: "pointer",
  },
  main: { padding: 24, fontFamily: "system-ui, sans-serif" },
  h1: { margin: 0, marginBottom: 12, color: "#0f172a" },
  muted: { color: "#475569", margin: "8px 0" },
  link: { color: "#0f766e", textDecoration: "none", fontWeight: 600 },
};

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <BrowserRouter basename="/app">
      <App />
    </BrowserRouter>
  </React.StrictMode>
);
