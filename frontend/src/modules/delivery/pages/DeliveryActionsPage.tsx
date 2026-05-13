import { Autocomplete, Button, Modal, Select, Stack } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { finishDelivery, startDelivery } from "@modules/delivery/api";
import { useEffect, useState } from "react";

export function DeliveryActionsPage({
  referenceOptions,
  runAction,
}: {
  referenceOptions: string[];
  runAction: (fn: () => Promise<unknown>, success: string) => Promise<void>;
}) {
  const [startOpen, startHandlers] = useDisclosure(false);
  const [finishOpen, finishHandlers] = useDisclosure(false);
  const [deliveryType, setDeliveryType] = useState<"reserve" | "borrow">("reserve");
  const [referenceId, setReferenceId] = useState("");

  useEffect(() => {
    setReferenceId("");
  }, [deliveryType]);

  return (
    <Stack gap="md">
      <ManagementActionCard title="Delivery Actions" description="Start and finish delivery jobs through dialogs.">
        <Button onClick={startHandlers.open}>Start</Button>
        <Button variant="light" onClick={finishHandlers.open}>Finish</Button>
      </ManagementActionCard>

      <Modal opened={startOpen} onClose={startHandlers.close} title="Start Delivery" centered>
        <Stack>
          <Select label="Delivery Type" data={[{ value: "reserve", label: "Reserve" }, { value: "borrow", label: "Borrow" }]} value={deliveryType} onChange={(value) => setDeliveryType((value as "reserve" | "borrow") ?? "reserve")} />
          <Autocomplete label="Reference ID" data={referenceOptions} value={referenceId} onChange={setReferenceId} />
          <Button onClick={() => void runAction(() => startDelivery({ type: deliveryType, referenceId }), "Delivery started.")}>Start</Button>
        </Stack>
      </Modal>

      <Modal opened={finishOpen} onClose={finishHandlers.close} title="Finish Delivery" centered>
        <Stack>
          <Select label="Delivery Type" data={[{ value: "reserve", label: "Reserve" }, { value: "borrow", label: "Borrow" }]} value={deliveryType} onChange={(value) => setDeliveryType((value as "reserve" | "borrow") ?? "reserve")} />
          <Autocomplete label="Reference ID" data={referenceOptions} value={referenceId} onChange={setReferenceId} />
          <Button onClick={() => void runAction(() => finishDelivery({ type: deliveryType, referenceId }), "Delivery finished.")}>Finish</Button>
        </Stack>
      </Modal>
    </Stack>
  );
}
