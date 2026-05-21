import { Button, Card, Group, NumberInput, Stack, Text, TextInput } from "@mantine/core";
import type { ColumnDef } from "@tanstack/react-table";
import { useCallback, useEffect, useState, type Dispatch, type SetStateAction } from "react";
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
  addReservation,
  approveBorrowRequest,
  cancelBorrowRequest,
  cancelReservation,
  createBorrowRequest,
  getRequestsStatus,
  rejectBorrowRequest,
  type BorrowItem,
  type RequestsResponse,
  type ReservationItem,
} from "./api";

const borrowColumns: ColumnDef<BorrowItem>[] = [
  {
    id: "request",
    header: "Request",
    accessorFn: (row) => `${row.request?.displayName ?? row.requestId} ${row.request?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.request} />,
  },
  {
    id: "fromShop",
    header: "From",
    accessorFn: (row) => `${row.fromShop?.displayName ?? row.fromShopId} ${row.fromShop?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fromShop} />,
  },
  {
    id: "toShop",
    header: "To",
    accessorFn: (row) => `${row.toShop?.displayName ?? row.toShopId} ${row.toShop?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.toShop} />,
  },
  {
    id: "fruit",
    header: "Fruit",
    accessorFn: (row) => `${row.fruit?.displayName ?? row.fruitId} ${row.fruit?.displayContext ?? ""}`.trim(),
    cell: ({ row }) => <IdNameCell entity={row.original.fruit} />,
  },
  { accessorKey: "quantity", header: "Qty" },
  {
    accessorKey: "status",
    header: "Status",
    cell: ({ getValue }) => <StatusBadge value={String(getValue() ?? "")} />,
  },
];

const reservationColumns: ColumnDef<ReservationItem>[] = [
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
  {
    accessorKey: "reserveDate",
    header: "Date",
    cell: ({ getValue }) => <Text>{formatDateValue(String(getValue() ?? ""))}</Text>,
  },
];

function formatDateValue(rawValue: string): string {
  if (!rawValue.trim()) {
    return "N/A";
  }
  const timestamp = Date.parse(rawValue);
  if (Number.isNaN(timestamp)) {
    return rawValue;
  }
  return new Intl.DateTimeFormat(undefined, {
    year: "numeric",
    month: "short",
    day: "2-digit",
  }).format(new Date(timestamp));
}

export function RequestsPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const loadRequests = useCallback(async () => getRequestsStatus(), []);
  const { loading, data, error, reload } = useModuleData<RequestsResponse>(loadRequests);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });
  const registerFindItems = useRegisterFindItems("requests");
  const consumeIntent = useConsumeCommandIntent();
  const [borrowForm, setBorrowForm] = useState({
    toShopId: "",
    fruitId: "",
    quantity: 0,
  });
  const [reservationForm, setReservationForm] = useState({
    reservationId: "",
    fruitId: "",
    quantity: 0,
    reserveDate: "",
  });

  useModuleRefresh("requests", () => reload());

  useEffect(() => {
    if (!data) {
      registerFindItems([]);
      return;
    }
    const borrowItems = [
      ...data.data.borrow.inbox,
      ...data.data.borrow.outbox,
      ...data.data.borrow.network,
    ].map((item) => ({
      id: item.requestId,
      module: "requests" as const,
      section: "inbox",
      title: item.request?.displayName || item.requestId,
      subtitle: `${item.fruit?.displayName ?? item.fruitId} · ${item.status}`,
      keywords: [
        item.requestId,
        item.fruitId,
        item.status,
        item.fromShopId,
        item.toShopId,
        item.request?.displayName ?? "",
        item.fromShop?.displayName ?? "",
        item.toShop?.displayName ?? "",
      ],
      targetRoute: "/requests/inbox" as const,
      targetId: item.requestId,
      roleGuard: ["Admin", "StoreStaff"] as const,
    }));

    const reservationItems = [
      ...data.data.reservations.mine,
      ...data.data.reservations.network,
    ].map((item) => ({
      id: item.reservationId,
      module: "requests" as const,
      section: "reservations",
      title: item.reservation?.displayName || item.reservationId,
      subtitle: `${item.fruit?.displayName ?? item.fruitId} · ${item.status}`,
      keywords: [
        item.reservationId,
        item.fruitId,
        item.status,
        item.shopId,
        item.reservation?.displayName ?? "",
        item.shop?.displayName ?? "",
      ],
      targetRoute: "/requests/reservations" as const,
      targetId: item.reservationId,
      roleGuard: ["Admin", "StoreStaff"] as const,
    }));

    registerFindItems([...borrowItems, ...reservationItems]);
  }, [data, registerFindItems]);

  useEffect(() => {
    const intent = consumeIntent("requests");
    if (!intent) {
      return;
    }
    if (intent.action === "create-borrow") {
      setBorrowForm((current) => ({ ...current, quantity: current.quantity || 1 }));
    }
  }, [consumeIntent, location.pathname]);

  const roleFallbackSections = moduleSections(user.role, "requests").map((route) => route.section);
  const allowedSections = data?.data.allowedSections?.length
    ? data.data.allowedSections
    : roleFallbackSections;
  const firstAllowed = allowedSections[0] ?? "reservations";

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to={firstAllowed} replace /> },
    ...allowedSections.map((section) => ({
      path: section,
      element: renderSection(section, data?.data ?? null, execute, borrowForm, setBorrowForm, reservationForm, setReservationForm),
    })),
    { path: "*", element: <Navigate to={firstAllowed} replace /> },
  ]);

  const navSections = toSectionNavItems("requests", allowedSections);

  return (
    <ModuleFrame module="requests" user={user} subtitle="Separate store operations from admin oversight while keeping reservation visibility shared.">
      {loading ? <PageStateLoading label="Loading requests data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No requests data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Requests Decision Surface"
            status={data.status}
            details={[
              `View mode: ${data.data.viewMode}`,
              `Allowed sections: ${allowedSections.join(", ")}`,
            ]}
            kpis={[
              { label: "Inbox", value: data.data.summary.inboxCount },
              { label: "Outbox", value: data.data.summary.outboxCount },
              { label: "Reservations", value: data.data.summary.reservationCount },
              { label: "Pending Approval", value: data.data.summary.pendingApprovalCount },
            ]}
          />
          <ModuleSectionNav basePath="/requests" pathname={location.pathname} sections={navSections} />
          <ManagementActionFeedback state={actionState} message={actionMessage} />
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}

function renderSection(
  section: string,
  data: RequestsResponse["data"] | null,
  execute: (action: () => Promise<void>, successMessage: string) => Promise<void>,
  borrowForm: { toShopId: string; fruitId: string; quantity: number },
  setBorrowForm: Dispatch<SetStateAction<{ toShopId: string; fruitId: string; quantity: number }>>,
  reservationForm: { reservationId: string; fruitId: string; quantity: number; reserveDate: string },
  setReservationForm: Dispatch<SetStateAction<{ reservationId: string; fruitId: string; quantity: number; reserveDate: string }>>
) {
  if (!data) {
    return null;
  }

  if (section === "overview") {
    return (
      <Card withBorder radius="md">
        <Text fw={600}>Network request posture</Text>
        <Text size="sm" c="dimmed">
          Admin oversight only: use reservations and demand trend to rebalance store allocations.
        </Text>
      </Card>
    );
  }

  if (section === "inbox") {
    return (
      <Stack gap="sm">
        <DataTableCard
          title="Inbox borrow requests"
          columns={borrowColumns}
          rows={data.borrow.inbox}
          emptyText="No inbox requests."
          searchPlaceholder="Search requests, shops, fruit, or status..."
        />
        <Group gap="xs">
          {data.borrow.inbox.map((item) => (
            <Card withBorder radius="sm" key={item.requestId}>
              <Text size="sm" fw={600}>{item.requestId}</Text>
              <Group gap="xs" mt="xs">
                <Button
                  size="xs"
                  disabled={!data.capabilities.canApproveBorrow}
                  onClick={() => void execute(
                    async () => {
                      await approveBorrowRequest(item.requestId);
                    },
                    `Borrow ${item.requestId} approved.`
                  )}
                >
                  Approve
                </Button>
                <Button
                  size="xs"
                  color="red"
                  variant="light"
                  disabled={!data.capabilities.canRejectBorrow}
                  onClick={() => void execute(
                    async () => {
                      await rejectBorrowRequest(item.requestId);
                    },
                    `Borrow ${item.requestId} rejected.`
                  )}
                >
                  Reject
                </Button>
              </Group>
            </Card>
          ))}
        </Group>
      </Stack>
    );
  }

  if (section === "outbox") {
    return (
      <Stack gap="sm">
        <DataTableCard
          title="Outbox borrow requests"
          columns={borrowColumns}
          rows={data.borrow.outbox}
          emptyText="No outbox requests."
          searchPlaceholder="Search requests, shops, fruit, or status..."
        />
        <Group gap="xs">
          {data.borrow.outbox.map((item) => (
            <Button
              key={item.requestId}
              size="xs"
              color="red"
              variant="light"
              disabled={!data.capabilities.canCancelBorrow}
              onClick={() => void execute(
                async () => {
                  await cancelBorrowRequest(item.requestId);
                },
                `Borrow ${item.requestId} cancelled.`
              )}
            >
              {`Cancel request ${item.requestId}`}
            </Button>
          ))}
        </Group>
      </Stack>
    );
  }

  if (section === "reservations") {
    return (
      <Stack gap="sm">
        <DataTableCard
          title="My reservations"
          columns={reservationColumns}
          rows={data.reservations.mine}
          emptyText="No store reservations."
          searchPlaceholder="Search reservations, shops, fruit, or status..."
        />
        <DataTableCard
          title="Network reservations"
          columns={reservationColumns}
          rows={data.reservations.network}
          emptyText="No network reservations."
          searchPlaceholder="Search reservations, shops, fruit, or status..."
        />
        <Group gap="xs">
          {data.reservations.mine.map((item) => (
            <Button
              key={item.reservationId}
              size="xs"
              variant="light"
              color="red"
              disabled={!data.capabilities.canCancelReservation}
              onClick={() => void execute(
                async () => {
                  await cancelReservation(item.reservationId);
                },
                `Reservation ${item.reservationId} cancelled.`
              )}
            >
              {`Cancel reservation ${item.reservationId}`}
            </Button>
          ))}
        </Group>
      </Stack>
    );
  }

  if (section === "create") {
    return (
      <Stack gap="md">
        <Card withBorder radius="md">
          <Text fw={600} mb="sm">Create borrow request</Text>
          <Stack gap="sm">
            <TextInput
              label="To shop"
              placeholder="e.g. S002"
              value={borrowForm.toShopId}
              onChange={(event) => setBorrowForm((current) => ({ ...current, toShopId: event.currentTarget.value }))}
            />
            <TextInput
              label="Fruit"
              placeholder="e.g. F001"
              value={borrowForm.fruitId}
              onChange={(event) => setBorrowForm((current) => ({ ...current, fruitId: event.currentTarget.value }))}
            />
            <NumberInput
              label="Quantity"
              min={1}
              value={borrowForm.quantity}
              onChange={(value) => setBorrowForm((current) => ({ ...current, quantity: Number(value) || 0 }))}
            />
            <Button
              size="xs"
              disabled={!data.capabilities.canCreateBorrow}
              onClick={() => void execute(
                async () => {
                  await createBorrowRequest(borrowForm);
                },
                "Borrow request created."
              )}
            >
              Create borrow request
            </Button>
          </Stack>
        </Card>

        <Card withBorder radius="md">
          <Text fw={600} mb="sm">Create reservation</Text>
          <Stack gap="sm">
            <TextInput
              label="Reservation"
              placeholder="e.g. R001"
              value={reservationForm.reservationId}
              onChange={(event) => setReservationForm((current) => ({ ...current, reservationId: event.currentTarget.value }))}
            />
            <TextInput
              label="Fruit"
              placeholder="e.g. F001"
              value={reservationForm.fruitId}
              onChange={(event) => setReservationForm((current) => ({ ...current, fruitId: event.currentTarget.value }))}
            />
            <NumberInput
              label="Quantity"
              min={1}
              value={reservationForm.quantity}
              onChange={(value) => setReservationForm((current) => ({ ...current, quantity: Number(value) || 0 }))}
            />
            <TextInput
              label="Reserve Date (YYYY-MM-DD)"
              value={reservationForm.reserveDate}
              onChange={(event) => setReservationForm((current) => ({ ...current, reserveDate: event.currentTarget.value }))}
            />
            <Button
              size="xs"
              disabled={!data.capabilities.canCreateReservation}
              onClick={() => void execute(
                async () => {
                  await addReservation(reservationForm);
                },
                "Reservation created."
              )}
            >
              Create reservation
            </Button>
          </Stack>
        </Card>
      </Stack>
    );
  }

  return null;
}
