import {
  ActionIcon,
  AppShell,
  Avatar,
  Badge,
  Burger,
  Drawer,
  Group,
  Kbd,
  NavLink as MantineNavLink,
  Paper,
  ScrollArea,
  Stack,
  Text,
  TextInput,
  UnstyledButton,
} from "@mantine/core";
import { IconAdjustmentsHorizontal, IconBuildingWarehouse, IconChartBar, IconClipboardList, IconLogout, IconPackage, IconRefresh, IconSearch, IconSettings } from "@tabler/icons-react";
import { useEffect, useMemo, useState, type ReactNode } from "react";
import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import type { SessionUser } from "@shared/api";
import {
  buildBreadcrumb,
  findRouteMeta,
  moduleBasePath,
  moduleNavItems,
  moduleTitle,
  resolveModuleFromPath,
  type ModuleNavItem,
  type ModuleKey,
} from "@shared/routing";
import { useSetCommandIntent } from "@app/intent/CommandIntentStore";
import { buildCommandSearchItems, searchCommandItems } from "@app/search/commandSearch";
import { useGetFindItems } from "@app/search/SearchIndexStore";

const MODULE_NAV_ICONS: Readonly<Record<ModuleKey, ReactNode>> = {
  admin: <IconSettings size={16} />,
  inventory: <IconPackage size={16} />,
  delivery: <IconBuildingWarehouse size={16} />,
  requests: <IconClipboardList size={16} />,
  reporting: <IconChartBar size={16} />,
};

function AppNavLink({ item, compact = false }: { item: ModuleNavItem; compact?: boolean }) {
  const location = useLocation();
  const base = moduleBasePath(item.module);
  const active = location.pathname === base || location.pathname.startsWith(`${base}/`);

  return (
    <MantineNavLink
      component={Link}
      to={item.to}
      label={item.label}
      leftSection={MODULE_NAV_ICONS[item.module]}
      active={active}
      variant="light"
      className="app-toolbar-link"
      aria-label={item.label}
      title={item.label}
      rightSection={compact ? null : <IconAdjustmentsHorizontal size={14} />}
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
  const location = useLocation();
  const navigate = useNavigate();
  const getFindItems = useGetFindItems();
  const setIntent = useSetCommandIntent();
  const [drawerOpened, setDrawerOpened] = useState(false);
  const [paletteOpened, setPaletteOpened] = useState(false);
  const [query, setQuery] = useState("");

  const visibleItems = moduleNavItems(user.role);
  const currentModule = resolveModuleFromPath(location.pathname);
  const routeMeta = findRouteMeta(location.pathname);
  const breadcrumb = buildBreadcrumb(location.pathname);
  const moduleHeading = currentModule ? moduleTitle(currentModule) : "Workspace";

  const allSearchItems = useMemo(
    () => buildCommandSearchItems(user.role, getFindItems()),
    [getFindItems, user.role]
  );
  const searchResults = useMemo(
    () => searchCommandItems(query, allSearchItems),
    [allSearchItems, query]
  );

  useEffect(() => {
    function onKeyDown(event: KeyboardEvent) {
      if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
        event.preventDefault();
        setPaletteOpened(true);
      }
    }
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, []);

  function runRefresh() {
    window.dispatchEvent(new CustomEvent("freshchain:module-refresh", {
      detail: { module: currentModule },
    }));
  }

  function closeNavigationOverlays() {
    setDrawerOpened(false);
    setPaletteOpened(false);
  }

  function selectResult(index: number) {
    const item = searchResults[index];
    if (!item) {
      return;
    }
    if (item.intentPayload) {
      setIntent(item.intentPayload);
    } else {
      setIntent(null);
    }
    closeNavigationOverlays();
    navigate(item.targetRoute);
  }

  const goToItems = searchResults.filter((item) => item.kind === "go-to");
  const runItems = searchResults.filter((item) => item.kind === "run");
  const findItems = searchResults.filter((item) => item.kind === "find");

  return (
    <AppShell header={{ height: 84 }} footer={{ height: 74 }} padding="md">
      <AppShell.Header>
        <Group justify="space-between" h="100%" px="md" wrap="nowrap">
          <Group gap="md" wrap="nowrap">
            <Burger opened={drawerOpened} onClick={() => setDrawerOpened((opened) => !opened)} size="sm" />
            <Stack gap={0}>
              <Text fw={800} size="lg">FreshChain</Text>
              <Text size="xs" c="dimmed">{moduleHeading}</Text>
            </Stack>
            <Stack gap={0} visibleFrom="sm">
              <Text size="sm" fw={600}>{routeMeta?.label ?? "Overview"}</Text>
              <Text size="xs" c="dimmed">
                {breadcrumb.join(" / ")}
              </Text>
            </Stack>
            <TextInput
              visibleFrom="md"
              w={360}
              leftSection={<IconSearch size={14} />}
              placeholder="Search routes, actions, and loaded IDs"
              value={query}
              onFocus={() => setPaletteOpened(true)}
              onChange={(event) => {
                setQuery(event.currentTarget.value);
                setPaletteOpened(true);
              }}
            />
          </Group>

          <Group gap="xs" wrap="nowrap">
            <ActionIcon
              variant="light"
              hiddenFrom="md"
              aria-label="Open search"
              onClick={() => setPaletteOpened(true)}
            >
              <IconSearch size={16} />
            </ActionIcon>
            <ActionIcon variant="light" aria-label="Refresh module" onClick={runRefresh}>
              <IconRefresh size={16} />
            </ActionIcon>
            <Avatar color="blue" radius="xl">{user.username.slice(0, 1).toUpperCase()}</Avatar>
            <Stack gap={0} visibleFrom="sm">
              <Text size="sm" fw={600}>{user.username}</Text>
              <Text size="xs" c="dimmed">{user.role}</Text>
            </Stack>
            <Badge variant="light" color="indigo">{user.role}</Badge>
            <Badge variant="outline">{`${user.locationType}:${user.locationId}`}</Badge>
            <ActionIcon color="red" variant="light" aria-label="Logout" onClick={() => void onLogout()}>
              <IconLogout size={16} />
            </ActionIcon>
          </Group>
        </Group>
      </AppShell.Header>
      <AppShell.Main>
        <Outlet />
      </AppShell.Main>
      <AppShell.Footer p="xs">
        <Group justify="space-between" align="center" wrap="wrap">
          <ScrollArea type="never" scrollbarSize={0} style={{ maxWidth: "100%" }}>
            <Group gap="xs" wrap="nowrap">
              {visibleItems.map((item) => (
                <AppNavLink key={item.module} item={item} compact />
              ))}
            </Group>
          </ScrollArea>
          <Group gap="sm">
            <Text size="xs" c="dimmed">Version v1</Text>
            <Text size="xs" c="dimmed">
              Search <Kbd>{navigator.platform.toLowerCase().includes("mac") ? "Cmd" : "Ctrl"}+K</Kbd>
            </Text>
          </Group>
        </Group>
      </AppShell.Footer>

      <Drawer
        opened={drawerOpened}
        onClose={() => setDrawerOpened(false)}
        title="FreshChain"
        padding="md"
      >
        <Stack gap="md">
          <Paper withBorder radius="md" p="sm">
            <Group>
              <Avatar color="blue" radius="xl">{user.username.slice(0, 1).toUpperCase()}</Avatar>
              <div>
                <Text size="sm" fw={600}>{user.username}</Text>
                <Text size="xs" c="dimmed">{user.role}</Text>
              </div>
            </Group>
          </Paper>
          <Stack gap="xs">
            {visibleItems.map((item) => (
              <AppNavLink key={`drawer-${item.module}`} item={item} />
            ))}
          </Stack>
          <ActionIcon
            variant="light"
            color="red"
            radius="md"
            size="lg"
            aria-label="Logout"
            onClick={() => void onLogout()}
          >
            <IconLogout size={18} />
          </ActionIcon>
        </Stack>
      </Drawer>

      <Drawer
        opened={paletteOpened}
        onClose={() => setPaletteOpened(false)}
        returnFocus={false}
        title="Command search"
        position="top"
        size="md"
        padding="md"
      >
        <Stack gap="sm">
          <TextInput
            autoFocus
            value={query}
            leftSection={<IconSearch size={14} />}
            placeholder="Type route, action, or loaded ID..."
            onChange={(event) => setQuery(event.currentTarget.value)}
            onKeyDown={(event) => {
              if (event.key === "Enter") {
                event.preventDefault();
                selectResult(0);
              }
            }}
          />
          <ScrollArea.Autosize mah={420}>
            <SearchGroup
              title="Go to"
              emptyText="No route matches."
              items={goToItems}
              onSelect={(index) => selectResult(index)}
            />
            <SearchGroup
              title="Run"
              emptyText="No action matches."
              items={runItems}
              onSelect={(index) => selectResult(goToItems.length + index)}
            />
            <SearchGroup
              title="Find"
              emptyText="No loaded data matches."
              items={findItems}
              onSelect={(index) => selectResult(goToItems.length + runItems.length + index)}
            />
          </ScrollArea.Autosize>
        </Stack>
      </Drawer>
    </AppShell>
  );
}

function SearchGroup({
  title,
  items,
  onSelect,
  emptyText,
}: {
  title: string;
  items: ReadonlyArray<{ id: string; title: string; subtitle: string; keywords: ReadonlyArray<string> }>;
  onSelect: (index: number) => void;
  emptyText: string;
}) {
  return (
    <Stack gap={4} mb="md">
      <Text size="xs" c="dimmed" tt="uppercase">{title}</Text>
      {items.length === 0 ? <Text size="sm" c="dimmed">{emptyText}</Text> : null}
      {items.map((item, index) => (
        <UnstyledButton key={item.id} onClick={() => onSelect(index)}>
          <Paper withBorder radius="sm" p="xs">
            <Text fw={600} size="sm">{item.title}</Text>
            <Text size="xs" c="dimmed">{item.subtitle}</Text>
            <Text size="xs" c="dimmed">{item.keywords.join(" · ")}</Text>
          </Paper>
        </UnstyledButton>
      ))}
    </Stack>
  );
}
