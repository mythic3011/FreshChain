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
import { getDeliveryStatus } from "@modules/delivery/api";
import { getInventoryStatus } from "@modules/inventory/api";
import { getReportingStatus } from "@modules/reporting/api";

export function WarehouseHomePage({ user }: { user: SessionUser }) {
  const [deliveryQuery, inventoryQuery, reportingQuery] = useQueries({
    queries: [
      { queryKey: ["role-home", "warehouse", "delivery"], queryFn: getDeliveryStatus },
      { queryKey: ["role-home", "warehouse", "inventory"], queryFn: getInventoryStatus },
      { queryKey: ["role-home", "warehouse", "reporting"], queryFn: getReportingStatus },
    ],
  });

  const isLoading = deliveryQuery.isLoading || inventoryQuery.isLoading || reportingQuery.isLoading;
  const firstError = deliveryQuery.error ?? inventoryQuery.error ?? reportingQuery.error;

  async function retryAll() {
    await Promise.all([
      deliveryQuery.refetch(),
      inventoryQuery.refetch(),
      reportingQuery.refetch(),
    ]);
  }

  const deliveryStatus = deliveryQuery.data?.status ?? "unavailable";
  const inventoryStatus = inventoryQuery.data?.status ?? "unavailable";
  const reportingStatus = reportingQuery.data?.status ?? "unavailable";
  const criticalItems = inventoryQuery.data?.data.items.filter((item) => item.level === "critical").length ?? 0;

  return (
    <ModuleFrame module="warehouse" user={user} subtitle="Warehouse operations workspace for delivery execution and stock control.">
      <Stack gap="md">
        {isLoading ? <PageStateLoading label="Loading warehouse workspace..." /> : null}
        {!isLoading && firstError ? (
          <PageStateError
            message={toUserErrorMessage(firstError)}
            onRetry={() => void retryAll()}
          />
        ) : null}
        {!isLoading && !firstError ? (
        <ModuleOverviewCard
          title="Warehouse Staff Workspace"
          status={deliveryStatus}
          details={[
            "Use this page as your operational landing zone.",
            "Delivery and inventory modules are prioritized for warehouse throughput.",
          ]}
          kpis={[
            { label: "Delivery Status", value: deliveryQuery.data?.status ?? "ready" },
            { label: "Stock Records", value: inventoryQuery.data?.data.items.length ?? 0 },
            { label: "Critical Items", value: criticalItems },
            { label: "Reserve Needs", value: reportingQuery.data?.data.reserveNeeds.length ?? 0 },
          ]}
        />
        ) : null}
        {!isLoading && !firstError ? (
          <SimpleGrid cols={{ base: 1, md: 3 }}>
            <RoleNavCard to={APP_PATH.delivery} title="Delivery" status={deliveryStatus} copy="Transfer execution progress and queue health." />
            <RoleNavCard to={APP_PATH.inventory} title="Inventory" status={inventoryStatus} copy="Warehouse stock posture and critical item response." />
            <RoleNavCard to={APP_PATH.reporting} title="Reporting" status={reportingStatus} copy="Reserve pressure and replenishment planning." />
          </SimpleGrid>
        ) : null}
        <Group>
          <Button component={Link} to={APP_PATH.delivery}>Open Delivery</Button>
          <Button component={Link} to={APP_PATH.inventory} variant="light">Open Inventory</Button>
          <Button component={Link} to={APP_PATH.reporting} variant="subtle">Open Reporting</Button>
        </Group>
        <Text size="sm" c="dimmed">Focus on transfer execution health, queue movement, and replenishment timing.</Text>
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
