import { Stack } from "@mantine/core";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback, useState } from "react";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useModuleData } from "@app/ui/management/useModuleData";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import type { SessionUser } from "@shared/api";
import { getReportingStatusWithFilter, type ReportingResponse } from "./api";
import { ReportingActionsPage } from "./pages/ReportingActionsPage";
import { ReportingDataPage } from "./pages/ReportingDataPage";

type AggregatedRow = ReportingResponse["data"]["aggregatedNeeds"][number];
type ReserveNeedRow = ReportingResponse["data"]["reserveNeeds"][number];

const aggregatedColumns: ColumnDef<AggregatedRow>[] = [
  { accessorKey: "fruitId", header: "Fruit" },
  { accessorKey: "totalQuantity", header: "Total Quantity" },
];

const reserveNeedColumns: ColumnDef<ReserveNeedRow>[] = [
  { accessorKey: "reservationId", header: "Reservation" },
  { accessorKey: "fruitId", header: "Fruit" },
  { accessorKey: "shopId", header: "Shop" },
  { accessorKey: "quantity", header: "Qty" },
  { accessorKey: "status", header: "Status" },
  { accessorKey: "reserveDate", header: "Date" },
];

export function ReportingPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const [filterType, setFilterType] = useState<"shop" | "city" | "country">("shop");
  const [filterValue, setFilterValue] = useState("");

  const loadReporting = useCallback(async () => {
    return getReportingStatusWithFilter({
      filterType,
      filterValue: filterValue.trim() || undefined,
    });
  }, [filterType, filterValue]);
  const { loading, data, error, reload } = useModuleData<ReportingResponse>(loadReporting);
  const { actionState, actionMessage, execute } = useManagementAction();

  async function exportCsv() {
    if (!data) {
      throw new Error("No reporting data available for export.");
    }
    const header = "reservationId,fruitId,shopId,quantity,status,reserveDate";
    const rows = data.data.reserveNeeds.map((item) =>
      [item.reservationId, item.fruitId, item.shopId, item.quantity, item.status, item.reserveDate]
        .map((v) => `"${String(v).replace(/"/g, "\"\"")}"`)
        .join(",")
    );
    const csv = [header, ...rows].join("\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = "reserve-needs-report.csv";
    link.click();
    URL.revokeObjectURL(link.href);
  }

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="data" replace /> },
    {
      path: "actions",
      element: (
        <ReportingActionsPage
          initialFilterType={filterType}
          initialFilterValue={filterValue}
          onApply={(nextType, nextValue) => {
            setFilterType(nextType);
            setFilterValue(nextValue);
            void reload();
          }}
          onExport={() => execute(exportCsv, "CSV exported.")}
        />
      ),
    },
    {
      path: "data",
      element: data ? <ReportingDataPage data={data} aggregatedColumns={aggregatedColumns} reserveNeedColumns={reserveNeedColumns} /> : null,
    },
    { path: "*", element: <Navigate to="data" replace /> },
  ]);

  return (
    <ModuleFrame module="reporting" user={user} subtitle="Read consumption and reserve-needs trends with actionable summaries.">
      {loading ? <PageStateLoading label="Loading reporting data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No reporting data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Reporting Overview"
            status={data.status}
            details={[`Filter: ${data.data.filters.filterType || "All"} · ${data.data.filters.filterValue || "All"}`]}
            kpis={[
              { label: "Reserve Records", value: data.data.reserveNeeds.length },
              { label: "Aggregated Items", value: data.data.aggregatedNeeds.length },
            ]}
          />
          <ModuleSectionNav
            basePath="/reporting"
            pathname={location.pathname}
            sections={[
              { key: "data", label: "Data" },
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
