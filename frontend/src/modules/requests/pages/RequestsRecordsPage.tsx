import { Stack } from "@mantine/core";
import type { ColumnDef } from "@tanstack/react-table";
import { DataTableCard } from "@app/ui/DataTableCard";
import type { RequestsResponse } from "@modules/requests/api";

type BorrowRow = RequestsResponse["data"]["borrow"]["sent"][number];
type ReservationRow = RequestsResponse["data"]["reservations"][number];

export function RequestsRecordsPage({
  data,
  sentBorrowColumns,
  receivedBorrowColumns,
  reservationColumns,
}: {
  data: RequestsResponse;
  sentBorrowColumns: ColumnDef<BorrowRow>[];
  receivedBorrowColumns: ColumnDef<BorrowRow>[];
  reservationColumns: ColumnDef<ReservationRow>[];
}) {
  return (
    <Stack gap="md">
      <DataTableCard title="Sent Borrow Requests" columns={sentBorrowColumns} rows={data.data.borrow.sent} />
      <DataTableCard title="Received Borrow Requests" columns={receivedBorrowColumns} rows={data.data.borrow.received} />
      <DataTableCard title="Reservations" columns={reservationColumns} rows={data.data.reservations} />
    </Stack>
  );
}
