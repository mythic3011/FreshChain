import { AppShell, Button, Group, NavLink as MantineNavLink, Paper, ScrollArea, Text } from "@mantine/core";
import { IconBuildingWarehouse, IconChartBar, IconClipboardList, IconHome2, IconLogout, IconPackage, IconSettings } from "@tabler/icons-react";
import type { ReactNode } from "react";
import { Link, Outlet, useLocation } from "react-router-dom";
import type { SessionUser } from "@shared/api";
import { APP_PATH, allowedModulePaths, type ModuleKey } from "@shared/routing";

type AppNavItem = {
  to: `/${ModuleKey}`;
  label: string;
  icon: ReactNode;
};

const navItems: AppNavItem[] = [
  { to: APP_PATH.store, label: "Store Home", icon: <IconHome2 size={16} /> },
  { to: APP_PATH.warehouse, label: "Warehouse Home", icon: <IconHome2 size={16} /> },
  { to: APP_PATH.admin, label: "Admin", icon: <IconSettings size={16} /> },
  { to: APP_PATH.inventory, label: "Inventory", icon: <IconPackage size={16} /> },
  { to: APP_PATH.delivery, label: "Delivery", icon: <IconBuildingWarehouse size={16} /> },
  { to: APP_PATH.requests, label: "Requests", icon: <IconClipboardList size={16} /> },
  { to: APP_PATH.reporting, label: "Reporting", icon: <IconChartBar size={16} /> },
];

function AppNavLink({ item }: { item: AppNavItem }) {
  const location = useLocation();
  const active = location.pathname === item.to || location.pathname.startsWith(`${item.to}/`);

  return (
    <MantineNavLink
      component={Link}
      to={item.to}
      label={item.label}
      leftSection={item.icon}
      active={active}
      variant="light"
      className="app-toolbar-link"
      aria-label={item.label}
      title={item.label}
    />
  );
}

export function AppShellLayout({
  user,
  onLogout,
}: {
  user: SessionUser;
  onLogout: () => Promise<void>;
}) {
  const allowedPaths = new Set(allowedModulePaths(user.role));
  const visibleItems = navItems.filter((item) => allowedPaths.has(item.to));

  return (
    <AppShell header={{ height: 64 }} padding="md">
      <AppShell.Header>
        <Group justify="space-between" h="100%" px="md">
          <Text fw={700}>FreshChain</Text>
          <Group gap="xs">
            <Text c="dimmed" size="sm">
              {user.username} · {user.role}
            </Text>
            <Button size="xs" variant="light" leftSection={<IconLogout size={14} />} onClick={() => void onLogout()}>
              Logout
            </Button>
          </Group>
        </Group>
      </AppShell.Header>
      <AppShell.Main pb={100}>
        <Outlet />
      </AppShell.Main>
      <Paper className="floating-toolbar" shadow="md" radius="xl" withBorder aria-label="Primary">
        <ScrollArea type="never" scrollbarSize={0}>
          <Group gap="xs" wrap="nowrap">
            {visibleItems.map((item) => (
              <AppNavLink key={item.to} item={item} />
            ))}
          </Group>
        </ScrollArea>
      </Paper>
    </AppShell>
  );
}
