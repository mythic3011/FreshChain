import { Button, Card, Group, NumberInput, Stack, Text, TextInput } from "@mantine/core";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback, useEffect, useMemo, useState, type Dispatch, type SetStateAction } from "react";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { useModuleRefresh } from "@app/layout/useModuleRefresh";
import { DataTableCard } from "@app/ui/DataTableCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import { StatusBadge } from "@app/ui/StatusBadge";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { useModuleData } from "@app/ui/management/useModuleData";
import { useConsumeCommandIntent } from "@app/intent/CommandIntentStore";
import { useRegisterFindItems } from "@app/search/SearchIndexStore";
import { moduleSections, toSectionNavItems } from "@shared/routing";
import type { SessionUser } from "@shared/api";
import {
  addInventoryStock,
  deleteInventoryStock,
  getInventoryStatus,
  type InventoryAlert,
  type InventoryItem,
  type InventoryResponse,
  updateInventoryStock,
} from "./api";

const stockColumns: ColumnDef<InventoryItem>[] = [
  {
    id: "stock",
    header: "Stock",
    accessorFn: (row) => `${row.stock?.displayName ?? row.stockId} ${row.stock?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.stock} />,
  },
  {
    id: "fruit",
    header: "Fruit",
    accessorFn: (row) => `${row.fruit?.displayName ?? row.fruitId} ${row.fruit?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fruit} />,
  },
  {
    id: "location",
    header: "Location",
    accessorFn: (row) => `${row.location?.displayName ?? row.locationId} ${row.location?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.location} />,
  },
  { accessorKey: "quantity", header: "Qty" },
  {
    accessorKey: "level",
    header: "Level",
    cell: ({ getValue }) => <StatusBadge value={String(getValue() ?? "")} />,
  },
];

const alertColumns: ColumnDef<InventoryAlert>[] = [
  {
    id: "stock",
    header: "Stock",
    accessorFn: (row) => `${row.stock?.displayName ?? row.stockId} ${row.stock?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.stock} />,
  },
  {
    id: "fruit",
    header: "Fruit",
    accessorFn: (row) => `${row.fruit?.displayName ?? row.fruitId} ${row.fruit?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fruit} />,
  },
  {
    id: "location",
    header: "Location",
    accessorFn: (row) => `${row.location?.displayName ?? row.locationId} ${row.location?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.location} />,
  },
  { accessorKey: "quantity", header: "Qty" },
  {
    accessorKey: "level",
    header: "Level",
    cell: ({ getValue }) => <StatusBadge value={String(getValue() ?? "")} />,
  },
];

const networkColumns: ColumnDef<InventoryResponse["data"]["locationSummary"][number]>[] = [
  {
    id: "location",
    header: "Location",
    accessorFn: (row) => `${row.location?.displayName ?? row.locationId} ${row.location?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.location} />,
  },
  { accessorKey: "totalQuantity", header: "Total Qty" },
  { accessorKey: "criticalCount", header: "Critical" },
  { accessorKey: "lowCount", header: "Low" },
  { accessorKey: "normalCount", header: "Normal" },
];

export function InventoryPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadInventory = useCallback(async () => getInventoryStatus(), []);
  const { loading, data, error, reload } = useModuleData<InventoryResponse>(loadInventory);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const registerFindItems = useRegisterFindItems("inventory");
  const consumeIntent = useConsumeCommandIntent();
  const [selectedStockId, setSelectedStockId] = useState<string>("");
  const [formState, setFormState] = useState({
    stockId: "",
    fruitId: "",
    quantity: 0,
  });

  useModuleRefresh("inventory", () => reload());

  useEffect(() => {
    if (!data) {
      registerFindItems([]);
      return;
    }
    registerFindItems(
      data.data.items.map((item) => ({
        id: item.stockId,
        module: "inventory",
        section: "stock",
        title: item.stock?.displayName || item.stockId,
        subtitle: `${item.fruit?.displayName ?? item.fruitId} · ${item.location?.displayName ?? item.locationId}`,
        keywords: [
          item.stockId,
          item.fruitId,
          item.locationId,
          item.level,
          item.fruit?.displayName ?? "",
          item.location?.displayName ?? "",
          item.location?.displayContext ?? "",
        ],
        targetRoute: "/inventory/stock",
        targetId: item.stockId,
        roleGuard: ["Admin", "StoreStaff", "WarehouseStaff"],
      }))
    );
  }, [data, registerFindItems]);

  useEffect(() => {
    const intent = consumeIntent("inventory");
    if (!intent) {
      return;
    }
    if (intent.type === "focus-row" && intent.targetId) {
      setSelectedStockId(intent.targetId);
    }
    if (intent.type === "open-inline-action" && intent.action === "adjust-stock") {
      setFormState((previous) => ({
        ...previous,
        stockId: selectedStockId || previous.stockId,
      }));
    }
  }, [consumeIntent, location.pathname, selectedStockId]);

  const roleFallbackSections = moduleSections(user.role, "inventory").map((route) => route.section);
  const allowedSections = data?.data.allowedSections?.length
    ? data.data.allowedSections
    : roleFallbackSections;
  const firstAllowed = allowedSections[0] ?? "stock";

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to={firstAllowed} replace /> },
    ...allowedSections.map((section) => ({
      path: section,
      element: renderSection(section, data?.data ?? null, selectedStockId, formState, setFormState, execute, setSelectedStockId),
    })),
    { path: "*", element: <Navigate to={firstAllowed} replace /> },
  ]);

  const selectedStock = useMemo(
    () => data?.data.items.find((item) => item.stockId === selectedStockId) ?? null,
    [data, selectedStockId]
  );

  const navSections = toSectionNavItems("inventory", allowedSections);

  return (
    <ModuleFrame module="inventory" user={user} subtitle="Split oversight and operations so each role sees the correct inventory workflow.">
      {loading ? <PageStateLoading label="Loading inventory data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No inventory data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Inventory Decision Surface"
            status={data.status}
            details={[
              `View mode: ${data.data.viewMode}`,
              `Allowed sections: ${allowedSections.join(", ")}`,
            ]}
            kpis={[
              { label: "Stock Records", value: data.data.summary.totalRecords },
              { label: "Critical", value: data.data.summary.criticalCount },
              { label: "Low", value: data.data.summary.lowCount },
              { label: "Normal", value: data.data.summary.normalCount },
            ]}
          />
          <ModuleSectionNav basePath="/inventory" pathname={location.pathname} sections={navSections} />
          {selectedStock ? (
            <Card withBorder radius="md">
              <Text fw={600}>Selected Stock</Text>
              <Text size="sm" c="dimmed">
                {(selectedStock.stock?.displayName ?? selectedStock.stockId) || "Not assigned"} · {(selectedStock.fruit?.displayName ?? selectedStock.fruitId) || "Not assigned"} · {(selectedStock.location?.displayName ?? selectedStock.locationId) || "Not assigned"} · Qty {selectedStock.quantity}
              </Text>
            </Card>
          ) : null}
          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}

function renderSection(
  section: string,
  data: InventoryResponse["data"] | null,
  selectedStockId: string,
  formState: { stockId: string; fruitId: string; quantity: number },
  setFormState: Dispatch<SetStateAction<{ stockId: string; fruitId: string; quantity: number }>>,
  execute: (action: () => Promise<void>, successMessage: string) => Promise<void>,
  setSelectedStockId: (stockId: string) => void
) {
  if (!data) {
    return null;
  }

  if (section === "overview") {
    return (
      <Card withBorder radius="md">
        <Text fw={600}>Network Summary</Text>
        <Text size="sm" c="dimmed">Admin-only perspective of cross-location stock posture.</Text>
      </Card>
    );
  }

  if (section === "network") {
    return (
      <DataTableCard
        title="Cross-location posture"
        columns={networkColumns}
        rows={data.locationSummary}
        emptyText="No location summary records."
        searchPlaceholder="Search locations, type, or stock posture..."
      />
    );
  }

  if (section === "risk") {
    return (
        <DataTableCard
          title="Risk hotspots"
          columns={alertColumns}
          rows={data.alerts}
          emptyText="No inventory hotspots detected."
          searchPlaceholder="Search stock, fruit, location, or risk level..."
        />
    );
  }

  if (section === "stock") {
    return (
      <Card withBorder radius="md">
        <DataTableCard
          title="Operational stock"
          columns={stockColumns}
          rows={data.items}
          emptyText="No stock records available."
          searchPlaceholder="Search stock, fruit, or locations..."
        />
        <Group mt="sm" gap="xs">
          {data.items.map((item) => (
            <Button
              key={item.stockId}
              size="xs"
              variant={selectedStockId === item.stockId ? "filled" : "light"}
              onClick={() => setSelectedStockId(item.stockId)}
            >
              {`Stock ${item.stockId}`}
            </Button>
          ))}
        </Group>
      </Card>
    );
  }

  if (section === "adjustments") {
    return (
      <Card withBorder radius="md">
        <Text fw={600} mb="sm">Inline stock adjustments</Text>
        <Stack gap="sm">
          <TextInput
            label="Stock"
            placeholder="e.g. S001"
            value={formState.stockId}
            onChange={(event) => setFormState((current) => ({ ...current, stockId: event.currentTarget.value }))}
          />
          <TextInput
            label="Fruit"
            placeholder="e.g. F001"
            value={formState.fruitId}
            onChange={(event) => setFormState((current) => ({ ...current, fruitId: event.currentTarget.value }))}
          />
          <NumberInput
            label="Quantity"
            min={1}
            value={formState.quantity}
            onChange={(value) => setFormState((current) => ({ ...current, quantity: Number(value) || 0 }))}
          />
          <Group>
            <Button
              size="xs"
              disabled={!data.capabilities.canAddStock}
              onClick={() => void execute(
                async () => {
                  await addInventoryStock(formState);
                },
                "Stock added."
              )}
            >
              Add
            </Button>
            <Button
              size="xs"
              variant="light"
              disabled={!data.capabilities.canUpdateStock}
              onClick={() => void execute(
                async () => {
                  await updateInventoryStock(formState);
                },
                "Stock updated."
              )}
            >
              Update
            </Button>
            <Button
              size="xs"
              color="red"
              variant="light"
              disabled={!data.capabilities.canDeleteStock || !formState.stockId}
              onClick={() => void execute(
                async () => {
                  await deleteInventoryStock(formState.stockId);
                },
                "Stock deleted."
              )}
            >
              Delete
            </Button>
          </Group>
        </Stack>
      </Card>
    );
  }

  if (section === "alerts") {
    return (
        <DataTableCard
          title="Urgent alerts"
          columns={alertColumns}
          rows={data.alerts}
          emptyText="No urgent alerts."
          searchPlaceholder="Search stock, fruit, location, or risk level..."
        />
    );
  }

  return null;
}
