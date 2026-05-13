import { Stack, Text } from "@mantine/core";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import type { getRequestsStatus } from "@modules/requests/api";

export function DeliveryQueuePage({
  requestsStatus,
}: {
  requestsStatus: Awaited<ReturnType<typeof getRequestsStatus>>;
}) {
  return (
    <Stack gap="md">
      <Text size="sm" c="dimmed">Use these references when starting or finishing delivery flows.</Text>
      <AdminDataTable
        headers={["Borrow Request ID", "Fruit", "From", "To", "Qty", "Status"]}
        rows={requestsStatus.data.borrow.received.map((item) => [item.requestId, item.fruitId, item.fromShopId, item.toShopId, String(item.quantity), item.status])}
      />
      <AdminDataTable
        headers={["Reservation ID", "Fruit", "Shop", "Qty", "Status", "Date"]}
        rows={requestsStatus.data.reservations.map((item) => [item.reservationId, item.fruitId, item.shopId, String(item.quantity), item.status, item.reserveDate])}
      />
    </Stack>
  );
}
