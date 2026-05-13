import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  AppShell,
  Button,
  Group,
  MantineProvider,
  NavLink as MantineNavLink,
  Stack,
  Text,
  Title,
} from "@mantine/core";
import {
  BrowserRouter,
  Link,
  Navigate,
  Route,
  Routes,
  useLocation,
  useNavigate,
} from "react-router-dom";
import {
  IconBuildingWarehouse,
  IconChartBar,
  IconClipboardList,
  IconLogout,
  IconPackage,
  IconSettings,
} from "@tabler/icons-react";
import { fetchSession, logout, type SessionUser } from "./shared/api";
import "@mantine/core/styles.css";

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
    <main style={styles.main}><Text>Loading session...</Text></main>
  );
}

function ModulePage({ module, user }: { module: ModuleKey; user: SessionUser }) {
  return (
    <main style={styles.main}>
      <Title order={2}>{moduleTitle(module)}</Title>
      <Text c="dimmed" mt="sm">
        Logged in as <strong>{user.username}</strong> ({user.role})
      </Text>
      <Text c="dimmed" mt="sm">API + feature migration for this module is pending in the next slice.</Text>
    </main>
  );
}

function AuthLanding() {
  return (
    <main style={styles.main}>
      <Title order={2}>Auth Module</Title>
      <Text c="dimmed" mt="sm">Sign in from the server login page to continue.</Text>
      <Button component="a" href="/login" mt="md" variant="light">Open Login</Button>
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
    <AppShell
      header={{ height: 64 }}
      navbar={{ width: 240, breakpoint: "sm" }}
      padding="md"
    >
      <AppShell.Header>
        <Group justify="space-between" h="100%" px="md">
          <Text fw={700}>FreshChain</Text>
          <Group gap="xs">
            <Text c="dimmed" size="sm">{user.username} · {user.role}</Text>
            <Button size="xs" variant="light" leftSection={<IconLogout size={14} />} onClick={onLogout}>Logout</Button>
          </Group>
        </Group>
      </AppShell.Header>
      <AppShell.Navbar p="sm">
        <Stack gap="xs">
          <NavLink to="/admin" label="Admin" icon={<IconSettings size={16} />} />
          <NavLink to="/inventory" label="Inventory" icon={<IconPackage size={16} />} />
          <NavLink to="/delivery" label="Delivery" icon={<IconBuildingWarehouse size={16} />} />
          <NavLink to="/requests" label="Requests" icon={<IconClipboardList size={16} />} />
          <NavLink to="/reporting" label="Reporting" icon={<IconChartBar size={16} />} />
        </Stack>
      </AppShell.Navbar>
      <AppShell.Main>
        <Routes>
          <Route path="/admin" element={<ModulePage module="admin" user={user} />} />
          <Route path="/inventory" element={<ModulePage module="inventory" user={user} />} />
          <Route path="/delivery" element={<ModulePage module="delivery" user={user} />} />
          <Route path="/requests" element={<ModulePage module="requests" user={user} />} />
          <Route path="/reporting" element={<ModulePage module="reporting" user={user} />} />
          <Route path="*" element={<Navigate to={ROLE_DEFAULT_ROUTE[user.role] ?? "/inventory"} replace />} />
        </Routes>
      </AppShell.Main>
    </AppShell>
  );
}

function NavLink({
  to,
  label,
  icon,
}: {
  to: `/${ModuleKey}`;
  label: string;
  icon: React.ReactNode;
}) {
  const location = useLocation();
  const active = location.pathname === to;
  return (
    <MantineNavLink
      component={Link}
      to={to}
      label={label}
      leftSection={icon}
      active={active}
      variant="light"
    />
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
  main: { padding: 24, fontFamily: "system-ui, sans-serif" },
};

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <MantineProvider defaultColorScheme="light">
      <BrowserRouter basename="/app">
        <App />
      </BrowserRouter>
    </MantineProvider>
  </React.StrictMode>
);
