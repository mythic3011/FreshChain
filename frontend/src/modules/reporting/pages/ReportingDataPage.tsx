import type { ColumnDef } from "@tanstack/react-table";
import { Stack } from "@mantine/core";
import { DataTableCard } from "@app/ui/DataTableCard";
import { StatsBarChart } from "@app/ui/StatsBarChart";
import type { ReportingResponse } from "@modules/reporting/api";

type AggregatedRow = ReportingResponse["data"]["aggregatedNeeds"][number];
type ReserveNeedRow = ReportingResponse["data"]["reserveNeeds"][number];

export function ReportingDataPage({
  data,
  aggregatedColumns,
  reserveNeedColumns,
}: {
  data: ReportingResponse;
  aggregatedColumns: ColumnDef<AggregatedRow>[];
  reserveNeedColumns: ColumnDef<ReserveNeedRow>[];
}) {
  return (
    <Stack gap="md">
      <StatsBarChart
        title="Top Aggregated Needs"
        data={data.data.aggregatedNeeds
          .slice(0, 8)
          .map((item) => ({ label: item.fruitId, value: item.totalQuantity }))}
      />
      <DataTableCard title="Aggregated Needs" columns={aggregatedColumns} rows={data.data.aggregatedNeeds} />
      <DataTableCard title="Reserve Need Records" columns={reserveNeedColumns} rows={data.data.reserveNeeds} />
    </Stack>
  );
}
