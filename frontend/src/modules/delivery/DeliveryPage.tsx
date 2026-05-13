import { Stack, Text } from "@mantine/core";
import { ModuleSectionNav } from "@app/ui/ModuleSectionNav";
import { useCallback, useMemo, useState } from "react";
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
import { getDeliveryStatus } from "./api";
import { getRequestsStatus } from "@modules/requests/api";
import { DeliveryActionsPage } from "./pages/DeliveryActionsPage";
import { DeliveryQueuePage } from "./pages/DeliveryQueuePage";

type DeliveryModuleData = {
  deliveryStatus: { module: string; status: string };
  requestsStatus: Awaited<ReturnType<typeof getRequestsStatus>>;
};

export function DeliveryPage({ user }: { user: SessionUser }) {
  const location = useLocation();
  const [deliveryType] = useState<"reserve" | "borrow">("reserve");

  const loadDeliveryModule = useCallback(async (): Promise<DeliveryModuleData> => {
    const [deliveryStatus, requestsStatus] = await Promise.all([getDeliveryStatus(), getRequestsStatus()]);
    return { deliveryStatus, requestsStatus };
  }, []);
  const { loading, data, error, reload } = useModuleData<DeliveryModuleData>(loadDeliveryModule);
  const { actionState, actionMessage, execute } = useManagementAction(async () => {
    await reload();
  });

  const referenceOptions = useMemo(() => {
    if (!data || !data.requestsStatus?.data) {
      return [];
    }
    if (deliveryType === "borrow") {
      return Array.from(new Set(data.requestsStatus.data.borrow.received.map((item) => item.requestId))).sort();
    }
    return Array.from(new Set(data.requestsStatus.data.reservations.map((item) => item.reservationId))).sort();
  }, [data, deliveryType]);

  const sectionRoutes = useRoutes([
    { index: true, element: <Navigate to="actions" replace /> },
    {
      path: "actions",
      element: data ? <DeliveryActionsPage referenceOptions={referenceOptions} runAction={(fn, success) => execute(fn, success)} /> : null,
    },
    { path: "queue", element: data ? <DeliveryQueuePage requestsStatus={data.requestsStatus} /> : null },
    { path: "*", element: <Navigate to="actions" replace /> },
  ]);

  return (
    <ModuleFrame module="delivery" user={user} subtitle="Monitor outbound queues and cross-location transfer execution.">
      {loading ? <PageStateLoading label="Loading delivery data..." /> : null}
      {error ? <PageStateError message={error} onRetry={() => void reload()} /> : null}
      {!loading && !error && !data ? (
        <PageStateEmpty title="No delivery data" description="No information is available right now." onAction={() => void reload()} actionLabel="Reload" />
      ) : null}
      {!loading && !error && data ? (
        <Stack gap="md">
          <ModuleOverviewCard
            title="Delivery Overview"
            status={data.deliveryStatus.status}
            details={[`Workspace: ${data.deliveryStatus.module}`, "Outbound transfer tracking is available."]}
          />
          <ModuleSectionNav
            basePath="/delivery"
            pathname={location.pathname}
            sections={[
              { key: "actions", label: "Actions" },
              { key: "queue", label: "Queue" },
            ]}
          />

          <ManagementActionFeedback state={actionState} message={actionMessage} />
          <Text size="sm" c="dimmed">Use this module to monitor delivery pipeline progression across locations.</Text>
          {sectionRoutes}
        </Stack>
      ) : null}
    </ModuleFrame>
  );
}
