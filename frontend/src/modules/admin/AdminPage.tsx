import { Button, Card, Group, Stack, Text } from "@mantine/core";
import { useEffect, useMemo } from "react";
import { Link, Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { useModuleRefresh } from "@app/layout/useModuleRefresh";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { useModuleData } from "@app/ui/management/useModuleData";
import { useConsumeCommandIntent } from "@app/intent/CommandIntentStore";
import { useRegisterFindItems } from "@app/search/SearchIndexStore";
import type { SessionUser } from "@shared/api";
import { moduleSectionLinks, resolveSectionBreadcrumbLabel } from "@shared/routing";
import { CityManagementPage } from "./pages/CityManagementPage";
import { CountryManagementPage } from "./pages/CountryManagementPage";
import { FruitManagementPage } from "./pages/FruitManagementPage";
import { ShopManagementPage } from "./pages/ShopManagementPage";
import { UserManagementPage } from "./pages/UserManagementPage";
import { WarehouseManagementPage } from "./pages/WarehouseManagementPage";
import { getAdminStatus, mutateAdminEntity, type AdminData, type AdminManagementActionRequest, type ModuleStatusResponse } from "./api";

const EMPTY_DATA: AdminData = {
  countries: [],
  cities: [],
  shops: [],
  warehouses: [],
  fruits: [],
  users: [],
};

export function AdminPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const { loading, data, error, reload } = useModuleData<ModuleStatusResponse>(getAdminStatus);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const registerFindItems = useRegisterFindItems("admin");
  const consumeIntent = useConsumeCommandIntent();

  useModuleRefresh("admin", () => reload());

  useEffect(() => {
    if (!data) {
      registerFindItems([]);
      return;
    }
    const adminData = data.data;
    registerFindItems([
      ...adminData.countries.map((country) => ({
        id: country.countryId,
        module: "admin" as const,
        section: "catalog/countries",
        title: `Country ${country.countryId}`,
        subtitle: country.countryName,
        keywords: [country.countryId, country.countryName],
        targetRoute: "/admin/catalog/countries" as const,
        targetId: country.countryId,
        roleGuard: ["Admin"] as const,
      })),
      ...adminData.cities.map((city) => ({
        id: city.cityId,
        module: "admin" as const,
        section: "catalog/cities",
        title: `City ${city.cityId}`,
        subtitle: city.cityName,
        keywords: [city.cityId, city.cityName, city.countryId],
        targetRoute: "/admin/catalog/cities" as const,
        targetId: city.cityId,
        roleGuard: ["Admin"] as const,
      })),
      ...adminData.shops.map((shop) => ({
        id: shop.shopId,
        module: "admin" as const,
        section: "locations/shops",
        title: `Shop ${shop.shopId}`,
        subtitle: shop.shopName,
        keywords: [shop.shopId, shop.shopName, shop.cityId],
        targetRoute: "/admin/locations/shops" as const,
        targetId: shop.shopId,
        roleGuard: ["Admin"] as const,
      })),
    ]);
  }, [data, registerFindItems]);

  useEffect(() => {
    const intent = consumeIntent("admin");
    if (!intent) {
      return;
    }
    if (intent.action === "create-country" || intent.action === "create-city") {
      // Intent is consumed by page load; action form is inline in destination section.
    }
  }, [consumeIntent, location.pathname]);

  const adminData = data?.data ?? EMPTY_DATA;
  const currentSection = resolveAdminSection(location.pathname);
  const adminSectionLinks = useMemo(
    () => moduleSectionLinks(user.role, "admin").filter((section) => section.key !== "overview"),
    [user.role]
  );

  async function runAction(payload: AdminManagementActionRequest, success: string) {
    await execute(async () => {
      await mutateAdminEntity(payload);
    }, success);
  }

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="overview" replace /> },
    { path: "overview", element: <AdminOverview data={adminData} sections={adminSectionLinks} /> },
    { path: "catalog/countries", element: <CountryManagementPage countries={adminData.countries} runAction={runAction} /> },
    { path: "catalog/cities", element: <CityManagementPage cities={adminData.cities} countries={adminData.countries} runAction={runAction} /> },
    { path: "catalog/fruits", element: <FruitManagementPage fruits={adminData.fruits} cities={adminData.cities} countries={adminData.countries} runAction={runAction} /> },
    { path: "locations/shops", element: <ShopManagementPage shops={adminData.shops} cities={adminData.cities} runAction={runAction} /> },
    { path: "locations/warehouses", element: <WarehouseManagementPage warehouses={adminData.warehouses} countries={adminData.countries} cities={adminData.cities} runAction={runAction} /> },
    { path: "access/users", element: <UserManagementPage users={adminData.users} shops={adminData.shops} warehouses={adminData.warehouses} runAction={runAction} /> },
    { path: "*", element: <Navigate to="overview" replace /> },
  ]);

  return (
    <ModuleFrame module="admin" user={user} subtitle="Grouped admin workspace with catalog, locations, and access domains.">
      {loading ? <PageStateLoading label="Loading admin data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No admin data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          {currentSection === "overview" ? (
            <ModuleOverviewCard
              title="Admin Workspace"
              status={data.status}
              details={["Use grouped sections to maintain catalog, locations, and access policies."]}
              kpis={[
                { label: "Countries", value: adminData.countries.length },
                { label: "Cities", value: adminData.cities.length },
                { label: "Shops", value: adminData.shops.length },
                { label: "Warehouses", value: adminData.warehouses.length },
              ]}
            />
          ) : (
            <Card withBorder radius="md">
              <Stack gap="xs">
                <Text fw={600}>{resolveSectionBreadcrumbLabel("admin", currentSection)}</Text>
                <Text size="sm" c="dimmed">
                  One section per page. Use overview shortcuts or header search to switch sections.
                </Text>
                <Group>
                  <Button component={Link} to="/admin/overview" size="xs" variant="light">
                    Back to Overview
                  </Button>
                </Group>
                <Group gap="xs">
                  {adminSectionLinks.map((section) => (
                    <Button
                      key={section.key}
                      component={Link}
                      to={section.to}
                      size="xs"
                      variant={section.key === currentSection ? "filled" : "light"}
                    >
                      {section.label}
                    </Button>
                  ))}
                </Group>
              </Stack>
            </Card>
          )}
          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}

function AdminOverview({
  data,
  sections,
}: {
  data: AdminData;
  sections: ReadonlyArray<{ key: string; label: string; to: string }>;
}) {
  return (
    <Card withBorder radius="md">
      <Stack gap="sm">
        <Text fw={600}>Admin decision snapshot</Text>
        <Text size="sm" c="dimmed">
          Review posture first, then jump to grouped maintenance sections.
        </Text>
        <Group gap="xs">
          {sections.map((section) => (
            <Button key={section.key} component={Link} to={section.to} size="xs" variant="light">
              {section.label}
            </Button>
          ))}
        </Group>
        <Text size="sm" c="dimmed">
          Last snapshot: {data.users.length} users, {data.fruits.length} fruits, {data.warehouses.length} warehouses.
        </Text>
      </Stack>
    </Card>
  );
}

function resolveAdminSection(pathname: string): string {
  const prefix = "/admin/";
  if (!pathname.startsWith(prefix)) {
    return "overview";
  }
  const section = pathname.slice(prefix.length);
  return section || "overview";
}
