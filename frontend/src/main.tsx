import React, { useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  AppShell,
  Badge,
  Button,
  Card,
  Divider,
  Group,
  SimpleGrid,
  Table,
  TextInput,
  MantineProvider,
  NavLink as MantineNavLink,
  Stack,
  Text,
  createTheme,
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
import { moduleTitle, ROLE_DEFAULT_ROUTE, type ModuleKey } from "./shared/routing";
import "@mantine/core/styles.css";
import "./styles.css";

function LoadingScreen() {
  return (
    <main className="app-main"><Text>Loading session...</Text></main>
  );
}

function AuthLanding() {
  return (
    <main className="app-main">
      <section className="auth-hero">
        <span className="module-badge">Session</span>
        <h1 className="module-title">
          You can&apos;t fix issues if you&apos;re <span className="script-accent">not paying attention</span>
        </h1>
        <p>Sign in from the server login page to continue.</p>
        <Button component="a" href="/login" mt="md">Open Login</Button>
      </section>
    </main>
  );
}

function DashboardShell({
  module,
  user,
  subtitle,
  children,
}: {
  module: ModuleKey;
  user: SessionUser;
  subtitle: string;
  children: React.ReactNode;
}) {
  return (
    <main className="app-main">
      <section className="module-card">
        <span className="module-badge">{moduleTitle(module)}</span>
        <h1 className="module-title">
          {moduleTitle(module)} <span className="script-accent">workspace</span>
        </h1>
        <p className="module-copy">{subtitle}</p>
        <p className="module-copy">
          Operator: <strong>{user.username}</strong> ({user.role})
        </p>
      </section>
      <section className="module-section">{children}</section>
    </main>
  );
}

function MetricCards({ items }: { items: Array<{ label: string; value: string; tone?: string }> }) {
  return (
    <SimpleGrid cols={{ base: 1, md: 3 }} spacing="md">
      {items.map((item) => (
        <Card key={item.label} withBorder radius="md" className="metric-card">
          <Text size="sm" c="dimmed">{item.label}</Text>
          <Text mt={4} fw={700} fz={32} c={item.tone ?? "var(--color-boardroom-navy)"}>{item.value}</Text>
        </Card>
      ))}
    </SimpleGrid>
  );
}

function AdminPage({ user }: { user: SessionUser }) {
  return (
    <DashboardShell module="admin" user={user} subtitle="Govern users, locations, and access policies across regions.">
      <MetricCards items={[
        { label: "Active Users", value: "1,248" },
        { label: "Pending Invites", value: "37", tone: "var(--color-accent-orange)" },
        { label: "Role Exceptions", value: "3", tone: "var(--color-feedback-yellow)" },
      ]} />
      <SimpleGrid cols={{ base: 1, md: 2 }} mt="md">
        <Card withBorder radius="md">
          <Group justify="space-between"><Text fw={600}>Quick Add User</Text><Badge variant="light">Draft</Badge></Group>
          <Stack mt="sm">
            <TextInput label="Username" placeholder="warehouse.hk.01" radius={0} />
            <TextInput label="Role" placeholder="WarehouseStaff" radius={0} />
            <Button>Queue User Creation</Button>
          </Stack>
        </Card>
        <Card withBorder radius="md">
          <Text fw={600}>Recent Admin Events</Text>
          <Table mt="sm" withRowBorders>
            <Table.Thead><Table.Tr><Table.Th>Time</Table.Th><Table.Th>Action</Table.Th><Table.Th>Status</Table.Th></Table.Tr></Table.Thead>
            <Table.Tbody>
              <Table.Tr><Table.Td>10:31</Table.Td><Table.Td>User role update</Table.Td><Table.Td><Badge color="brand">Applied</Badge></Table.Td></Table.Tr>
              <Table.Tr><Table.Td>09:18</Table.Td><Table.Td>City mapping sync</Table.Td><Table.Td><Badge color="yellow">Review</Badge></Table.Td></Table.Tr>
            </Table.Tbody>
          </Table>
        </Card>
      </SimpleGrid>
    </DashboardShell>
  );
}

function InventoryPage({ user }: { user: SessionUser }) {
  return (
    <DashboardShell module="inventory" user={user} subtitle="Track stock posture and rebalance by city, shop, and warehouse.">
      <MetricCards items={[
        { label: "In-stock SKUs", value: "486" },
        { label: "Low-stock Alerts", value: "22", tone: "var(--color-accent-orange)" },
        { label: "Warehouse Coverage", value: "92%" },
      ]} />
      <Card withBorder radius="md" mt="md">
        <Group justify="space-between"><Text fw={600}>Stock Snapshot</Text><Button variant="outline">Refresh</Button></Group>
        <Table mt="sm" withRowBorders>
          <Table.Thead><Table.Tr><Table.Th>SKU</Table.Th><Table.Th>Location</Table.Th><Table.Th>Qty</Table.Th><Table.Th>Status</Table.Th></Table.Tr></Table.Thead>
          <Table.Tbody>
            <Table.Tr><Table.Td>APL-001</Table.Td><Table.Td>Shop S001</Table.Td><Table.Td>320</Table.Td><Table.Td><Badge color="brand">Healthy</Badge></Table.Td></Table.Tr>
            <Table.Tr><Table.Td>BAN-042</Table.Td><Table.Td>Warehouse W004</Table.Td><Table.Td>14</Table.Td><Table.Td><Badge color="yellow">Low</Badge></Table.Td></Table.Tr>
            <Table.Tr><Table.Td>ORG-173</Table.Td><Table.Td>Shop S019</Table.Td><Table.Td>0</Table.Td><Table.Td><Badge color="red">Out</Badge></Table.Td></Table.Tr>
          </Table.Tbody>
        </Table>
      </Card>
    </DashboardShell>
  );
}

function DeliveryPage({ user }: { user: SessionUser }) {
  return (
    <DashboardShell module="delivery" user={user} subtitle="Monitor outbound queues and cross-location transfer execution.">
      <MetricCards items={[
        { label: "Queued Transfers", value: "58" },
        { label: "In Transit", value: "19" },
        { label: "Blocked Dispatches", value: "4", tone: "var(--color-accent-orange)" },
      ]} />
      <Card withBorder radius="md" mt="md">
        <Text fw={600}>Dispatch Queue</Text>
        <Divider my="sm" />
        <Stack>
          <Group justify="space-between"><Text>S001 → W004 · BAN-042 · 80 units</Text><Badge color="yellow">Awaiting Dock</Badge></Group>
          <Group justify="space-between"><Text>W004 → S019 · ORG-173 · 100 units</Text><Badge color="brand">On Route</Badge></Group>
          <Group justify="space-between"><Text>S003 → S011 · APL-001 · 40 units</Text><Badge color="red">Driver Delay</Badge></Group>
        </Stack>
      </Card>
    </DashboardShell>
  );
}

function RequestsPage({ user }: { user: SessionUser }) {
  return (
    <DashboardShell module="requests" user={user} subtitle="Handle borrow and reservation workflow with queue-state clarity.">
      <MetricCards items={[
        { label: "Open Requests", value: "41" },
        { label: "Pending Approval", value: "13", tone: "var(--color-feedback-yellow)" },
        { label: "Expired Holds", value: "7", tone: "var(--color-accent-orange)" },
      ]} />
      <SimpleGrid cols={{ base: 1, md: 2 }} mt="md">
        <Card withBorder radius="md">
          <Text fw={600}>Create Borrow Request</Text>
          <Stack mt="sm">
            <TextInput label="From Shop" placeholder="S001" radius={0} />
            <TextInput label="To Shop" placeholder="S019" radius={0} />
            <TextInput label="Fruit ID" placeholder="BAN-042" radius={0} />
            <Button>Queue Request</Button>
          </Stack>
        </Card>
        <Card withBorder radius="md">
          <Text fw={600}>Recent Decisions</Text>
          <Table mt="sm" withRowBorders>
            <Table.Thead><Table.Tr><Table.Th>ID</Table.Th><Table.Th>Result</Table.Th></Table.Tr></Table.Thead>
            <Table.Tbody>
              <Table.Tr><Table.Td>BR-9013</Table.Td><Table.Td><Badge color="brand">Approved</Badge></Table.Td></Table.Tr>
              <Table.Tr><Table.Td>BR-9012</Table.Td><Table.Td><Badge color="red">Rejected</Badge></Table.Td></Table.Tr>
            </Table.Tbody>
          </Table>
        </Card>
      </SimpleGrid>
    </DashboardShell>
  );
}

function ReportingPage({ user }: { user: SessionUser }) {
  return (
    <DashboardShell module="reporting" user={user} subtitle="Read consumption and reserve-needs trends with actionable summaries.">
      <MetricCards items={[
        { label: "Generated Today", value: "12" },
        { label: "Consumption Delta", value: "+8.4%" },
        { label: "Countries with Gaps", value: "5", tone: "var(--color-accent-orange)" },
      ]} />
      <Card withBorder radius="md" mt="md">
        <Group justify="space-between"><Text fw={600}>Report Exports</Text><Button variant="outline">Generate CSV</Button></Group>
        <Table mt="sm" withRowBorders>
          <Table.Thead><Table.Tr><Table.Th>Report</Table.Th><Table.Th>Range</Table.Th><Table.Th>Status</Table.Th></Table.Tr></Table.Thead>
          <Table.Tbody>
            <Table.Tr><Table.Td>Reserve Needs</Table.Td><Table.Td>Last 30 days</Table.Td><Table.Td><Badge color="brand">Ready</Badge></Table.Td></Table.Tr>
            <Table.Tr><Table.Td>Consumption</Table.Td><Table.Td>Q2</Table.Td><Table.Td><Badge color="yellow">Refreshing</Badge></Table.Td></Table.Tr>
          </Table.Tbody>
        </Table>
      </Card>
    </DashboardShell>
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
          <Route path="/admin" element={<AdminPage user={user} />} />
          <Route path="/inventory" element={<InventoryPage user={user} />} />
          <Route path="/delivery" element={<DeliveryPage user={user} />} />
          <Route path="/requests" element={<RequestsPage user={user} />} />
          <Route path="/reporting" element={<ReportingPage user={user} />} />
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

const theme = createTheme({
  primaryColor: "brand",
  fontFamily: "var(--font-inter)",
  headings: {
    fontFamily: "var(--font-abcfavoritvariable)",
    fontWeight: "500",
  },
  colors: {
    brand: [
      "#eef0ff",
      "#d9dfff",
      "#b8c3ff",
      "#95a6ff",
      "#7289ff",
      "#5872ff",
      "#4a62ff",
      "#3a50ff",
      "#2f47ff",
      "#2545ff",
    ],
  },
  radius: {
    md: "16px",
    xl: "16px",
  },
  components: {
    Button: Button.extend({
      defaultProps: { radius: "xl", size: "md" },
      styles: {
        root: {
          borderRadius: "100px",
          paddingInline: "32px",
          fontWeight: 500,
        },
      },
    }),
    NavLink: MantineNavLink.extend({
      styles: {
        root: {
          borderRadius: "16px",
        },
        label: {
          fontWeight: 500,
        },
      },
    }),
  },
});

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <MantineProvider theme={theme} defaultColorScheme="light">
      <BrowserRouter basename="/app">
        <App />
      </BrowserRouter>
    </MantineProvider>
  </React.StrictMode>
);
