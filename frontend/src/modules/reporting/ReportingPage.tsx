import { Badge, Button, Card, Group, Select, Stack, Text, TextInput } from "@mantine/core";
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
import { StatsBarChart } from "@app/ui/StatsBarChart";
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
  exportReporting,
  getReportingStatus,
  queryReportingSection,
  type ConsumptionPayload,
  type DemandPayload,
  type ForecastPayload,
  type ReportingQueryResponse,
  type ReportingResponse,
} from "./api";

type ReportScopeType = "none" | "shop" | "city" | "country";

const demandColumns: ColumnDef<DemandPayload["reserveNeeds"][number]>[] = [
  {
    id: "reservation",
    header: "Reservation",
    accessorFn: (row) => `${row.reservation?.displayName ?? row.reservationId} ${row.reservation?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.reservation} />,
  },
  {
    id: "fruit",
    header: "Fruit",
    accessorFn: (row) => `${row.fruit?.displayName ?? row.fruitId} ${row.fruit?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fruit} />,
  },
  {
    id: "shop",
    header: "Shop",
    accessorFn: (row) => `${row.shop?.displayName ?? row.shopId} ${row.shop?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.shop} />,
  },
  { accessorKey: "quantity", header: "Qty" },
  {
    accessorKey: "status",
    header: "Status",
    cell: ({ getValue }) => <StatusBadge value={String(getValue() ?? "")} />,
  },
];

const consumptionColumns: ColumnDef<ConsumptionPayload["deliveries"][number]>[] = [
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
    id: "toLocation",
    header: "To",
    accessorFn: (row) => `${row.toLocationIdentity?.displayName ?? row.toLocation} ${row.toLocationIdentity?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.toLocationIdentity} />,
  },
];

const forecastColumns: ColumnDef<ForecastPayload["recommendations"][number]>[] = [
  {
    id: "recommendation",
    header: "Recommendation",
    accessorFn: (row) => `${row.title} ${row.id}`.trim(),
    cell: ({ row }) => (
      <IdNameCell
        entity={{
          id: row.original.id,
          name: row.original.title,
          type: "recommendation",
        }}
      />
    ),
  },
  { accessorKey: "action", header: "Action" },
  {
    accessorKey: "severity",
    header: "Severity",
    cell: ({ getValue }) => (
      <Badge color={severityColor(String(getValue() ?? ""))} variant="light">
        {toTitleLabel(String(getValue() ?? "")) || "Unknown"}
      </Badge>
    ),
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

function severityColor(value: string): "red" | "yellow" | "blue" | "gray" {
  const normalized = value.trim().toLowerCase();
  if (normalized === "high") {
    return "red";
  }
  if (normalized === "medium") {
    return "yellow";
  }
  if (normalized === "low") {
    return "blue";
  }
  return "gray";
}


function toTitleLabel(value: string): string {
  const normalized = value.trim();
  if (!normalized) {
    return "";
  }
  return normalized.charAt(0).toUpperCase() + normalized.slice(1).toLowerCase();
}

export function ReportingPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadReporting = useCallback(async () => getReportingStatus(), []);
  const { loading, data, error, reload } = useModuleData<ReportingResponse>(loadReporting);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const registerFindItems = useRegisterFindItems("reporting");
  const consumeIntent = useConsumeCommandIntent();
  const [scopeType, setScopeType] = useState<ReportScopeType>("none");
  const [scopeValue, setScopeValue] = useState("");
  const [queryResults, setQueryResults] = useState<Partial<Record<"demand" | "consumption" | "forecast", ReportingQueryResponse>>>();
  const [exportType, setExportType] = useState<"reserve-needs-csv" | "demand-summary-csv" | "forecast-csv">("reserve-needs-csv");

  useModuleRefresh("reporting", () => reload());

  useEffect(() => {
    if (!data) {
      registerFindItems([]);
      return;
    }
    const insightItems = data.data.insights.map((insight) => ({
      id: insight.id,
      module: "reporting" as const,
      section: "overview",
      title: insight.title,
      subtitle: insight.recommendedAction,
      keywords: [insight.title, insight.whatChanged, insight.whyItMatters, insight.recommendedAction],
      targetRoute: "/reporting/overview" as const,
      roleGuard: ["Admin", "StoreStaff", "WarehouseStaff"] as const,
    }));
    registerFindItems(insightItems);
  }, [data, registerFindItems]);

  useEffect(() => {
    const intent = consumeIntent("reporting");
    if (!intent) {
      return;
    }
    if (intent.action === "open-forecast") {
      setScopeType("none");
      setScopeValue("");
    }
  }, [consumeIntent, location.pathname]);

  const roleFallbackSections = moduleSections(user.role, "reporting").map((route) => route.section);
  const allowedSections = data?.data.allowedSections?.length
    ? data.data.allowedSections
    : roleFallbackSections;
  const firstAllowed = allowedSections[0] ?? "overview";

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to={firstAllowed} replace /> },
    ...allowedSections.map((section) => ({
      path: section,
      element: renderSection(
        section,
        data?.data ?? null,
        queryResults,
        scopeType,
        scopeValue,
        setScopeType,
        setScopeValue,
        setQueryResults,
        execute,
        exportType,
        setExportType
      ),
    })),
    { path: "*", element: <Navigate to={firstAllowed} replace /> },
  ]);

  const navSections = toSectionNavItems("reporting", allowedSections);

  return (
    <ModuleFrame module="reporting" user={user} subtitle="Use deterministic insight cards and section queries to support actual planning decisions.">
      {loading ? <PageStateLoading label="Loading reporting data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No reporting data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Reporting Decision Cockpit"
            status={data.status}
            details={[
              `View mode: ${data.data.viewMode}`,
              `Scope: ${data.data.activeFilters.scopeType || "none"} ${data.data.activeFilters.scopeValue || ""}`.trim(),
            ]}
            kpis={[
              { label: "Reserve Records", value: data.data.summary.reserveRecordCount },
              { label: "Aggregated Needs", value: data.data.summary.aggregatedItemCount },
              { label: "High Risk Fruit", value: data.data.summary.highRiskFruitCount },
              { label: "Forecast Hotspots", value: data.data.summary.forecastHotspotCount },
            ]}
          />
          <ModuleSectionNav basePath="/reporting" pathname={location.pathname} sections={navSections} />
          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}

function renderSection(
  section: string,
  data: ReportingResponse["data"] | null,
  queryResults: Partial<Record<"demand" | "consumption" | "forecast", ReportingQueryResponse>> | undefined,
  scopeType: ReportScopeType,
  scopeValue: string,
  setScopeType: (value: ReportScopeType) => void,
  setScopeValue: (value: string) => void,
  setQueryResults: Dispatch<SetStateAction<Partial<Record<"demand" | "consumption" | "forecast", ReportingQueryResponse>> | undefined>>,
  execute: (action: () => Promise<void>, successMessage: string) => Promise<void>,
  exportType: "reserve-needs-csv" | "demand-summary-csv" | "forecast-csv",
  setExportType: (value: "reserve-needs-csv" | "demand-summary-csv" | "forecast-csv") => void
) {
  if (!data) {
    return null;
  }

  if (section === "overview") {
    return (
      <Stack gap="sm">
        <Text fw={600}>Top insights</Text>
        {data.insights.map((insight) => (
          <Card key={insight.id} withBorder radius="md">
            <Group justify="space-between" mb="xs">
              <Text fw={600}>{insight.title}</Text>
              <Badge color={insight.severity === "high" ? "red" : insight.severity === "medium" ? "yellow" : "blue"}>
                {toTitleLabel(insight.severity)}
              </Badge>
            </Group>
            <Text size="sm"><strong>What changed:</strong> {insight.whatChanged}</Text>
            <Text size="sm"><strong>Why it matters:</strong> {insight.whyItMatters}</Text>
            <Text size="sm"><strong>Action:</strong> {insight.recommendedAction}</Text>
          </Card>
        ))}
      </Stack>
    );
  }

  if (section === "demand") {
    const payload = (queryResults?.demand?.data.payload as DemandPayload | undefined) ?? data.demand;
    return (
      <Stack gap="sm">
        <ScopePanel
          section="demand"
          scopeType={scopeType}
          scopeValue={scopeValue}
          setScopeType={setScopeType}
          setScopeValue={setScopeValue}
          setQueryResults={setQueryResults}
          execute={execute}
        />
        <Text size="sm"><strong>What changed:</strong> Demand concentration shifted by status and location.</Text>
        <Text size="sm"><strong>Why it matters:</strong> Reserve backlog can starve high-turnover fruits.</Text>
        <Text size="sm"><strong>Action:</strong> Prioritize high-volume pending statuses by location.</Text>
        <StatsBarChart
          title="Demand by status"
          data={payload.byStatus.map((item) => ({ label: item.status, value: item.count }))}
        />
        <DataTableCard
          title="Reserve demand"
          columns={demandColumns}
          rows={payload.reserveNeeds}
          emptyText="No reserve demand records."
          searchPlaceholder="Search reservations, shops, fruit, or status..."
        />
      </Stack>
    );
  }

  if (section === "consumption") {
    const payload = (queryResults?.consumption?.data.payload as ConsumptionPayload | undefined) ?? data.consumption;
    return (
      <Stack gap="sm">
        <ScopePanel
          section="consumption"
          scopeType={scopeType}
          scopeValue={scopeValue}
          setScopeType={setScopeType}
          setScopeValue={setScopeValue}
          setQueryResults={setQueryResults}
          execute={execute}
        />
        <Text size="sm"><strong>What changed:</strong> Throughput and seasonality shifted in recent delivery flow.</Text>
        <Text size="sm"><strong>Why it matters:</strong> Slow cycles increase stock pressure and reserve delay.</Text>
        <Text size="sm"><strong>Action:</strong> Route constrained fruits through faster warehouse lanes.</Text>
        <StatsBarChart
          title="Seasonality"
          data={payload.seasonality.map((item) => ({ label: item.season, value: item.count }))}
        />
        <DataTableCard
          title="Delivery throughput records"
          columns={consumptionColumns}
          rows={payload.deliveries}
          emptyText="No delivery throughput records."
          searchPlaceholder="Search deliveries, references, fruit, or locations..."
        />
      </Stack>
    );
  }

  if (section === "forecast") {
    const payload = (queryResults?.forecast?.data.payload as ForecastPayload | undefined) ?? data.forecast;
    return (
      <Stack gap="sm">
        <ScopePanel
          section="forecast"
          scopeType={scopeType}
          scopeValue={scopeValue}
          setScopeType={setScopeType}
          setScopeValue={setScopeValue}
          setQueryResults={setQueryResults}
          execute={execute}
        />
        <Text size="sm"><strong>What changed:</strong> Forecast pressure increased for selected fruits.</Text>
        <Text size="sm"><strong>Why it matters:</strong> Lead-time spikes can block fulfillment windows.</Text>
        <Text size="sm"><strong>Action:</strong> Execute recommendation queue by highest pressure first.</Text>
        <StatsBarChart
          title="SKU pressure"
          data={payload.skuPressure.map((item) => ({ label: item.fruit?.displayName || item.fruitId, value: item.pressure }))}
        />
        <DataTableCard
          title="Recommendations"
          columns={forecastColumns}
          rows={payload.recommendations}
          emptyText="No forecast recommendations."
          searchPlaceholder="Search recommendations, actions, or severity..."
        />
      </Stack>
    );
  }

  if (section === "export") {
    return (
      <Card withBorder radius="md">
        <Stack gap="sm">
          <Text fw={600}>Export workflow</Text>
          <Select
            label="Export type"
            data={[
              { value: "reserve-needs-csv", label: "Reserve needs CSV" },
              { value: "demand-summary-csv", label: "Demand summary CSV" },
              { value: "forecast-csv", label: "Forecast CSV" },
            ]}
            value={exportType}
            onChange={(value) => setExportType((value as "reserve-needs-csv" | "demand-summary-csv" | "forecast-csv") ?? "reserve-needs-csv")}
          />
          <Select
            label="Scope type"
            data={[
              { value: "none", label: "No scope" },
              { value: "shop", label: "Shop" },
              { value: "city", label: "City" },
              { value: "country", label: "Country" },
            ]}
            value={scopeType}
            onChange={(value) => setScopeType((value as ReportScopeType) ?? "none")}
          />
          <TextInput
            label="Scope value"
            placeholder="Optional"
            value={scopeValue}
            onChange={(event) => setScopeValue(event.currentTarget.value)}
          />
          <Button
            size="xs"
            onClick={() => void execute(
              async () => {
                await exportReporting({
                  exportType,
                  scopeType,
                  scopeValue: scopeValue.trim() || undefined,
                  filters: {},
                });
              },
              "Reporting export queued."
            )}
          >
            Export
          </Button>
        </Stack>
      </Card>
    );
  }

  return null;
}

function ScopePanel({
  section,
  scopeType,
  scopeValue,
  setScopeType,
  setScopeValue,
  setQueryResults,
  execute,
}: {
  section: "demand" | "consumption" | "forecast";
  scopeType: ReportScopeType;
  scopeValue: string;
  setScopeType: (value: ReportScopeType) => void;
  setScopeValue: (value: string) => void;
  setQueryResults: Dispatch<SetStateAction<Partial<Record<"demand" | "consumption" | "forecast", ReportingQueryResponse>> | undefined>>;
  execute: (action: () => Promise<void>, successMessage: string) => Promise<void>;
}) {
  return (
    <Card withBorder radius="md">
      <Group align="end">
        <Select
          label="Scope type"
          data={[
            { value: "none", label: "No scope" },
            { value: "shop", label: "Shop" },
            { value: "city", label: "City" },
            { value: "country", label: "Country" },
          ]}
          value={scopeType}
          onChange={(value) => setScopeType((value as ReportScopeType) ?? "none")}
        />
        <TextInput
          label="Scope value"
          value={scopeValue}
          onChange={(event) => setScopeValue(event.currentTarget.value)}
        />
        <Button
          size="xs"
          onClick={() => void execute(
            async () => {
              const response = await queryReportingSection({
                section,
                scopeType,
                scopeValue: scopeValue.trim() || undefined,
                filters: {},
              });
              setQueryResults((previous) => ({
                ...previous,
                [section]: response,
              }));
            },
            `${section} query refreshed.`
          )}
        >
          Run query
        </Button>
      </Group>
    </Card>
  );
}
