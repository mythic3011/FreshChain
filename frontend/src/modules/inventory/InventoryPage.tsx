import { Stack } from "@mantine/core";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback } from "react";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useModuleData } from "@app/ui/management/useModuleData";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { accessorColumns, computedColumn } from "@app/ui/tableColumns";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import type { SessionUser } from "@shared/api";
import { getInventoryStatus, type InventoryResponse } from "./api";
import { InventoryActionsPage } from "./pages/InventoryActionsPage";
import { InventoryRecordsPage } from "./pages/InventoryRecordsPage";

type InventoryRow = InventoryResponse["data"]["items"][number];

const inventoryColumns: ColumnDef<InventoryRow>[] = [
  ...accessorColumns<InventoryRow>([
    { key: "stockId", header: "Stock ID" },
    { key: "fruitId", header: "Fruit ID" },
  ]),
  computedColumn<InventoryRow>({
    id: "location",
    header: "Location",
    cell: (row) => `${row.locationType} · ${row.locationId}`,
  }),
  ...accessorColumns<InventoryRow>([
    { key: "quantity", header: "Quantity" },
    { key: "level", header: "Level" },
  ]),
];

export function InventoryPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadInventory = useCallback(async () => getInventoryStatus(), []);
  const { loading, data, error, reload } = useModuleData<InventoryResponse>(loadInventory);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="records" replace /> },
    { path: "records", element: data ? <InventoryRecordsPage rows={data.data.items} columns={inventoryColumns} /> : null },
    { path: "actions", element: data ? <InventoryActionsPage data={data} runAction={(fn, success) => execute(fn, success)} /> : null },
    { path: "*", element: <Navigate to="records" replace /> },
  ]);

  return (
    <ModuleFrame module="inventory" user={user} subtitle="Track stock posture and rebalance by city, shop, and warehouse.">
      {loading ? <PageStateLoading label="Loading inventory data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No inventory data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Inventory Overview"
            status={data.status}
            kpis={[
              { label: "Stock Records", value: data.data.items.length },
              { label: "Critical Items", value: data.data.items.filter((item) => item.level === "critical").length },
              { label: "Low Items", value: data.data.items.filter((item) => item.level === "low").length },
              { label: "Normal Items", value: data.data.items.filter((item) => item.level === "normal").length },
            ]}
          />
          <ModuleSectionNav
            basePath="/inventory"
            pathname={location.pathname}
            sections={[
              { key: "records", label: "Records" },
              { key: "actions", label: "Actions" },
            ]}
          />

          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}
