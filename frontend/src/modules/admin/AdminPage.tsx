import { Stack } from "@mantine/core";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { useModuleData } from "@app/ui/management/useModuleData";
import type { SessionUser } from "@shared/api";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { getAdminStatus, mutateAdminEntity, type AdminData, type AdminManagementActionRequest, type ModuleStatusResponse } from "./api";
import { CityManagementPage } from "./pages/CityManagementPage";
import { CountryManagementPage } from "./pages/CountryManagementPage";
import { FruitManagementPage } from "./pages/FruitManagementPage";
import { ShopManagementPage } from "./pages/ShopManagementPage";
import { UserManagementPage } from "./pages/UserManagementPage";
import { WarehouseManagementPage } from "./pages/WarehouseManagementPage";

const EMPTY_DATA: AdminData = {
  countries: [],
  cities: [],
  shops: [],
  warehouses: [],
  fruits: [],
  users: [],
};

const ADMIN_SECTIONS = [
  { key: "countries", label: "Countries" },
  { key: "cities", label: "Cities" },
  { key: "shops", label: "Shops" },
  { key: "warehouses", label: "Warehouses" },
  { key: "fruits", label: "Fruits" },
  { key: "users", label: "Users" },
] as const;

export function AdminPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const { loading, data, error, reload } = useModuleData<ModuleStatusResponse>(getAdminStatus);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });

  const adminData = data?.data ?? EMPTY_DATA;

  async function runAction(payload: AdminManagementActionRequest, success: string) {
    await execute(async () => {
      await mutateAdminEntity(payload);
    }, success);
  }

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="countries" replace /> },
    { path: "countries", element: <CountryManagementPage countries={adminData.countries} runAction={runAction} /> },
    { path: "cities", element: <CityManagementPage cities={adminData.cities} countries={adminData.countries} runAction={runAction} /> },
    { path: "shops", element: <ShopManagementPage shops={adminData.shops} cities={adminData.cities} runAction={runAction} /> },
    { path: "warehouses", element: <WarehouseManagementPage warehouses={adminData.warehouses} countries={adminData.countries} cities={adminData.cities} runAction={runAction} /> },
    { path: "fruits", element: <FruitManagementPage fruits={adminData.fruits} cities={adminData.cities} countries={adminData.countries} runAction={runAction} /> },
    { path: "users", element: <UserManagementPage users={adminData.users} shops={adminData.shops} warehouses={adminData.warehouses} runAction={runAction} /> },
    { path: "*", element: <Navigate to="countries" replace /> },
  ]);

  return (
    <ModuleFrame module="admin" user={user} subtitle="Admin workspace split by domain with modal actions for safer operations.">
      {loading ? <PageStateLoading label="Loading admin data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No admin data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Admin Overview"
            status={data.status}
            details={[`Workspace: ${data.module}`, "Select a management section below."]}
            kpis={[
              { label: "Countries", value: adminData.countries.length },
              { label: "Cities", value: adminData.cities.length },
              { label: "Shops", value: adminData.shops.length },
              { label: "Warehouses", value: adminData.warehouses.length },
              { label: "Users", value: adminData.users.length },
            ]}
          />
          <ModuleSectionNav
            basePath="/admin"
            pathname={location.pathname}
            sections={ADMIN_SECTIONS}
          />

          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}
