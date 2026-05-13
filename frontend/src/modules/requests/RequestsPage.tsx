import { Stack, Text } from "@mantine/core";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback } from "react";
import { Navigate, useLocation, useRoutes } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { ManagementActionFeedback } from "@app/ui/management/ManagementActionFeedback";
import { useModuleData } from "@app/ui/management/useModuleData";
import { useManagementAction } from "@app/ui/management/useManagementAction";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { accessorColumns } from "@app/ui/tableColumns";
import { PageStateEmpty } from "@app/ui/PageStateEmpty";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import type { SessionUser } from "@shared/api";
import { getRequestsStatus, type RequestsResponse } from "./api";
import { RequestsActionsPage } from "./pages/RequestsActionsPage";
import { RequestsRecordsPage } from "./pages/RequestsRecordsPage";

type BorrowRow = RequestsResponse["data"]["borrow"]["sent"][number];
type ReservationRow = RequestsResponse["data"]["reservations"][number];

const sentBorrowColumns: ColumnDef<BorrowRow>[] = accessorColumns<BorrowRow>([
  { key: "requestId", header: "Request" },
  { key: "fruitId", header: "Fruit" },
  { key: "toShopId", header: "To Shop" },
  { key: "quantity", header: "Qty" },
  { key: "status", header: "Status" },
]);

const receivedBorrowColumns: ColumnDef<BorrowRow>[] = accessorColumns<BorrowRow>([
  { key: "requestId", header: "Request" },
  { key: "fruitId", header: "Fruit" },
  { key: "fromShopId", header: "From Shop" },
  { key: "quantity", header: "Qty" },
  { key: "status", header: "Status" },
]);

const reservationColumns: ColumnDef<ReservationRow>[] = accessorColumns<ReservationRow>([
  { key: "reservationId", header: "Reservation" },
  { key: "fruitId", header: "Fruit" },
  { key: "shopId", header: "Shop" },
  { key: "quantity", header: "Qty" },
  { key: "status", header: "Status" },
  { key: "reserveDate", header: "Date" },
]);

const EMPTY_REQUESTS_DATA: RequestsResponse["data"] = {
  borrow: {
    sent: [],
    received: [],
  },
  reservations: [],
};

export function RequestsPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadRequests = useCallback(async () => getRequestsStatus(), []);
  const { loading, data, error, reload } = useModuleData<RequestsResponse>(loadRequests);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const requestsData = data?.data ?? EMPTY_REQUESTS_DATA;

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="records" replace /> },
    {
      path: "records",
      element: data ? <RequestsRecordsPage data={{ ...data, data: requestsData }} sentBorrowColumns={sentBorrowColumns} receivedBorrowColumns={receivedBorrowColumns} reservationColumns={reservationColumns} /> : null,
    },
    {
      path: "actions",
      element: data ? <RequestsActionsPage data={{ ...data, data: requestsData }} runAction={(fn, success) => execute(fn, success)} /> : null,
    },
    { path: "*", element: <Navigate to="records" replace /> },
  ]);

  return (
    <ModuleFrame module="requests" user={user} subtitle="Handle borrow and reservation workflow with queue-state clarity.">
      {loading ? <PageStateLoading label="Loading requests data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No requests data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Requests Overview"
            status={data.status}
            kpis={[
              { label: "Sent Borrow", value: requestsData.borrow.sent.length },
              { label: "Received Borrow", value: requestsData.borrow.received.length },
              { label: "Reservations", value: requestsData.reservations.length },
            ]}
          />
          <ModuleSectionNav
            basePath="/requests"
            pathname={location.pathname}
            sections={[
              { key: "records", label: "Records" },
              { key: "actions", label: "Actions" },
            ]}
          />

          <ManagementActionFeedback state={actionState} message={actionMessage} />
          <Text size="sm" c="dimmed">Cancel is not available yet because the backend does not expose a cancel endpoint for borrow/reservation records.</Text>
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}
