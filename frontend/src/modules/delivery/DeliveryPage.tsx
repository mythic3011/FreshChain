import { Badge, Button, Card, Group, Select, Stack, Text } from "@mantine/core";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback, useEffect, useMemo, useState } from "react";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { useModuleRefresh } from "@app/layout/useModuleRefresh";
import { DataTableCard } from "@app/ui/DataTableCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import { StatusBadge } from "@app/ui/StatusBadge";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { useModuleData } from "@app/ui/management/useModuleData";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import { useConsumeCommandIntent } from "@app/intent/CommandIntentStore";
import { useRegisterFindItems } from "@app/search/SearchIndexStore";
import { moduleSections, toSectionNavItems } from "@shared/routing";
import type { SessionUser } from "@shared/api";
import {
  finishDelivery,
  getDeliveryStatus,
  startDelivery,
  type DeliveryQueueItem,
  type DeliveryResponse,
} from "./api";

const queueColumns: ColumnDef<DeliveryQueueItem>[] = [
  {
    id: "delivery",
    header: "Delivery",
    accessorFn: (row) => `${row.delivery?.displayName ?? row.deliveryId} ${row.delivery?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.delivery} emptyLabel="Not assigned" />,
  },
  {
    accessorKey: "type",
    header: "Type",
    cell: ({ getValue }) => (
      <Badge color={deliveryTypeColor(String(getValue() ?? ""))} variant="light">
        {formatDeliveryType(String(getValue() ?? ""))}
      </Badge>
    ),
  },
  {
    id: "reference",
    header: "Reference",
    accessorFn: (row) => `${row.reference?.displayName ?? row.referenceId} ${row.reference?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.reference} />,
  },
  {
    id: "fruit",
    header: "Fruit",
    accessorFn: (row) => `${row.fruit?.displayName ?? row.fruitId} ${row.fruit?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fruit} />,
  },
  {
    id: "fromLocation",
    header: "From",
    accessorFn: (row) => `${row.fromLocation?.displayName ?? row.fromLocationId} ${row.fromLocation?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fromLocation} />,
  },
  {
    id: "toLocation",
    header: "To",
    accessorFn: (row) => `${row.toLocation?.displayName ?? row.toLocationId} ${row.toLocation?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.toLocation} />,
  },
  {
    accessorKey: "status",
    header: "Status",
    cell: ({ getValue }) => <StatusBadge value={String(getValue() ?? "")} />,
  },
];

function formatDeliveryType(value: string): string {
  const normalized = value.trim().toLowerCase();
  if (normalized === "borrow") {
    return "Borrow";
  }
  if (normalized === "reserve" || normalized === "reservation") {
    return "Reserve";
  }
  return value || "Unknown";
}

function deliveryTypeColor(value: string): "blue" | "grape" | "gray" {
  const normalized = value.trim().toLowerCase();
  if (normalized === "borrow") {
    return "blue";
  }
  if (normalized === "reserve" || normalized === "reservation") {
    return "grape";
  }
  return "gray";
}

export function DeliveryPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadDelivery = useCallback(async () => getDeliveryStatus(), []);
  const { loading, data, error, reload } = useModuleData<DeliveryResponse>(loadDelivery);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const registerFindItems = useRegisterFindItems("delivery");
  const consumeIntent = useConsumeCommandIntent();
  const [workflowType, setWorkflowType] = useState<"reserve" | "borrow">("reserve");
  const [selectedReferenceId, setSelectedReferenceId] = useState("");

  useModuleRefresh("delivery", () => reload());

  useEffect(() => {
    if (!data) {
      registerFindItems([]);
      return;
    }
    registerFindItems(
      [...data.data.queue, ...data.data.recent].map((item) => ({
        id: item.referenceId,
        module: "delivery",
        section: "queue",
        title: `Delivery ${item.referenceId}`,
        subtitle: `${item.type} · ${item.status}`,
        keywords: [item.referenceId, item.type, item.status, item.fruitId],
        targetRoute: "/delivery/queue",
        targetId: item.referenceId,
        roleGuard: ["Admin", "WarehouseStaff"],
      }))
    );
  }, [data, registerFindItems]);

  useEffect(() => {
    const intent = consumeIntent("delivery");
    if (!intent) {
      return;
    }
    if (intent.action === "start-delivery") {
      setWorkflowType("reserve");
    }
    if (intent.action === "finish-delivery") {
      setWorkflowType("borrow");
    }
  }, [consumeIntent, location.pathname]);

  const roleFallbackSections = moduleSections(user.role, "delivery").map((route) => route.section);
  const allowedSections = data?.data.allowedSections?.length
    ? data.data.allowedSections
    : roleFallbackSections;
  const firstAllowed = allowedSections[0] ?? "queue";

  const referenceOptions = useMemo(() => {
    if (!data) {
      return [];
    }
    if (workflowType === "borrow") {
      return data.data.referenceOptionsByType.borrow;
    }
    return data.data.referenceOptionsByType.reserve;
  }, [data, workflowType]);

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to={firstAllowed} replace /> },
    ...allowedSections.map((section) => ({
      path: section,
      element: renderSection(section, data?.data ?? null, workflowType, selectedReferenceId, referenceOptions, setWorkflowType, setSelectedReferenceId, execute),
    })),
    { path: "*", element: <Navigate to={firstAllowed} replace /> },
  ]);

  const navSections = toSectionNavItems("delivery", allowedSections);

  return (
    <ModuleFrame module="delivery" user={user} subtitle="Keep warehouse execution explicit with separate start and finish flows.">
      {loading ? <PageStateLoading label="Loading delivery data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No delivery data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Delivery Decision Surface"
            status={data.status}
            details={[
              `View mode: ${data.data.viewMode}`,
              `Allowed sections: ${allowedSections.join(", ")}`,
            ]}
            kpis={[
              { label: "Pending", value: data.data.summary.pendingCount },
              { label: "Active", value: data.data.summary.activeCount },
              { label: "Recent Completed", value: data.data.summary.completedRecentCount },
            ]}
          />
          <ModuleSectionNav basePath="/delivery" pathname={location.pathname} sections={navSections} />
          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}

function renderSection(
  section: string,
  data: DeliveryResponse["data"] | null,
  workflowType: "reserve" | "borrow",
  selectedReferenceId: string,
  referenceOptions: ReadonlyArray<{ id?: string | null; displayName?: string | null; displayContext?: string | null }>,
  setWorkflowType: (value: "reserve" | "borrow") => void,
  setSelectedReferenceId: (value: string) => void,
  execute: (action: () => Promise<void>, successMessage: string) => Promise<void>
) {
  if (!data) {
    return null;
  }

  if (section === "overview") {
    return (
      <Card withBorder radius="md">
        <Text fw={600}>Delivery posture</Text>
        <Text size="sm" c="dimmed">
          Use queue and recent outcomes to prioritize workload and unblock delayed references.
        </Text>
      </Card>
    );
  }

  if (section === "queue") {
    return (
      <DataTableCard
        title="Active and pending queue"
        columns={queueColumns}
        rows={data.queue}
        emptyText="No pending delivery work."
        searchPlaceholder="Search deliveries, references, fruit, or locations..."
      />
    );
  }

  if (section === "start" || section === "finish") {
    const label = section === "start" ? "Start" : "Finish";
    const capabilityAllowed = section === "start" ? data.capabilities.canStartDelivery : data.capabilities.canFinishDelivery;
    return (
      <Card withBorder radius="md">
        <Text fw={600} mb="sm">{label} delivery</Text>
        <Stack gap="sm">
          <Select
            label="Reference type"
            data={[
              { value: "reserve", label: "Reserve reference" },
              { value: "borrow", label: "Borrow reference" },
            ]}
            value={workflowType}
            onChange={(value) => setWorkflowType((value as "reserve" | "borrow") ?? "reserve")}
          />
          <Select
            label="Reference"
            searchable
            value={selectedReferenceId}
            data={referenceOptions
              .map((option) => {
                const value = option.id?.trim() ?? "";
                if (!value) {
                  return null;
                }
                const title = option.displayName?.trim() || value;
                const context = option.displayContext?.trim();
                return {
                  value,
                  label: context ? `${title} · ${context}` : title,
                };
              })
              .filter((option): option is { value: string; label: string } => option !== null)}
            onChange={(value) => setSelectedReferenceId(value ?? "")}
          />
          <Group>
            <Button
              size="xs"
              disabled={!capabilityAllowed || !selectedReferenceId}
              onClick={() => void execute(
                async () => {
                  if (section === "start") {
                    await startDelivery({ type: workflowType, referenceId: selectedReferenceId });
                    return;
                  }
                  await finishDelivery({ type: workflowType, referenceId: selectedReferenceId });
                },
                `Delivery ${section} completed.`
              )}
            >
              {label} delivery
            </Button>
          </Group>
        </Stack>
      </Card>
    );
  }

  if (section === "recent") {
    return (
      <DataTableCard
        title="Recent outcomes"
        columns={queueColumns}
        rows={data.recent}
        emptyText="No recent delivery outcomes."
        searchPlaceholder="Search deliveries, references, fruit, or locations..."
      />
    );
  }

  return null;
}
