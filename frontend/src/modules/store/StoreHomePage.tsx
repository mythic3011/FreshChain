import { Badge, Button, Card, Group, SimpleGrid, Stack, Text } from "@mantine/core";
import { useQueries } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { ModuleFrame } from "@app/layout/ModuleFrame";
import { ModuleOverviewCard } from "@app/ui/ModuleOverviewCard";
import { PageStateError } from "@app/ui/PageStateError";
import { PageStateLoading } from "@app/ui/PageStateLoading";
import type { SessionUser } from "@shared/api";
import { toUserErrorMessage } from "@shared/errors";
import { APP_PATH } from "@shared/routing";
import { getInventoryStatus } from "@modules/inventory/api";
import { getRequestsStatus } from "@modules/requests/api";
import { getReportingStatus } from "@modules/reporting/api";

export function StoreHomePage({ user }: { user: SessionUser }) {
  const [inventoryQuery, requestsQuery, reportingQuery] = useQueries({
    queries: [
      { queryKey: ["role-home", "store", "inventory"], queryFn: getInventoryStatus },
      { queryKey: ["role-home", "store", "requests"], queryFn: getRequestsStatus },
      { queryKey: ["role-home", "store", "reporting"], queryFn: getReportingStatus },
    ],
  });

  const isLoading = inventoryQuery.isLoading || requestsQuery.isLoading || reportingQuery.isLoading;
  const firstError = inventoryQuery.error ?? requestsQuery.error ?? reportingQuery.error;

  async function retryAll() {
    await Promise.all([
      inventoryQuery.refetch(),
      requestsQuery.refetch(),
      reportingQuery.refetch(),
    ]);
  }

  const inventoryStatus = inventoryQuery.data?.status ?? "unavailable";
  const requestsStatus = requestsQuery.data?.status ?? "unavailable";
  const reportingStatus = reportingQuery.data?.status ?? "unavailable";
  const lowStockCount = inventoryQuery.data?.data.items.filter((item) => item.level !== "normal").length ?? 0;

  return (
    <ModuleFrame module="store" user={user} subtitle="Store operations workspace for inventory posture, requests, and reporting.">
      <Stack gap="md">
        {isLoading ? <PageStateLoading label="Loading store workspace..." /> : null}
        {!isLoading && firstError ? (
          <PageStateError
            message={toUserErrorMessage(firstError)}
            onRetry={() => void retryAll()}
          />
        ) : null}
        {!isLoading && !firstError ? (
        <ModuleOverviewCard
          title="Store Staff Workspace"
          status="ready"
          details={[
            "Use this page as your daily starting point.",
            "Inventory and requests modules are prioritized for store operations.",
          ]}
          kpis={[
            { label: "Stock Records", value: inventoryQuery.data?.data.items.length ?? 0 },
            { label: "Low/Critical Items", value: lowStockCount },
            { label: "Borrow Sent", value: requestsQuery.data?.data.borrow.sent.length ?? 0 },
            { label: "Reservations", value: requestsQuery.data?.data.reservations.length ?? 0 },
            { label: "Reserve Needs", value: reportingQuery.data?.data.reserveNeeds.length ?? 0 },
          ]}
        />
        ) : null}
        {!isLoading && !firstError ? (
          <SimpleGrid cols={{ base: 1, md: 3 }}>
            <RoleNavCard to={APP_PATH.inventory} title="Inventory" status={inventoryStatus} copy="Stock posture, restock readiness, and item-level alerts." />
            <RoleNavCard to={APP_PATH.requests} title="Requests" status={requestsStatus} copy="Borrow/reservation queue state and pending actions." />
            <RoleNavCard to={APP_PATH.reporting} title="Reporting" status={reportingStatus} copy="Consumption trends and reserve-needs risk." />
          </SimpleGrid>
        ) : null}
        <Group>
          <Button component={Link} to={APP_PATH.inventory}>Open Inventory</Button>
          <Button component={Link} to={APP_PATH.requests} variant="light">Open Requests</Button>
          <Button component={Link} to={APP_PATH.reporting} variant="subtle">Open Reporting</Button>
        </Group>
        <Text size="sm" c="dimmed">Focus on stock visibility, reservation response time, and borrow request completion.</Text>
      </Stack>
    </ModuleFrame>
  );
}

function RoleNavCard({
  to,
  title,
  status,
  copy,
}: {
  to: string;
  title: string;
  status: string;
  copy: string;
}) {
  return (
    <Card withBorder radius="md">
      <Group justify="space-between" mb="xs">
        <Text fw={600}>{title}</Text>
        <Badge color={status === "ready" ? "green" : "yellow"}>{status}</Badge>
      </Group>
      <Text size="sm" c="dimmed" mb="md">{copy}</Text>
      <Button component={Link} to={to} variant="light" fullWidth>Open {title}</Button>
    </Card>
  );
}
