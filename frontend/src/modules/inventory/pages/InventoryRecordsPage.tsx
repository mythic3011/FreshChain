import type { ColumnDef } from "@tanstack/react-table";
import { DataTableCard } from "@app/ui/DataTableCard";
import type { InventoryResponse } from "@modules/inventory/api";

type InventoryRow = InventoryResponse["data"]["items"][number];

export function InventoryRecordsPage({
  rows,
  columns,
}: {
  rows: InventoryRow[];
  columns: ColumnDef<InventoryRow>[];
}) {
  return <DataTableCard title="Stock Records" columns={columns} rows={rows} />;
}
