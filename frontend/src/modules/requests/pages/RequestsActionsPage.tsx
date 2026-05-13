import { Button, Group, Modal, NumberInput, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { generateEntityId } from "@modules/admin/adminIds";
import {
  addReservation,
  approveBorrowRequest,
  createBorrowRequest,
  rejectBorrowRequest,
  type RequestsResponse,
} from "@modules/requests/api";
import { useState } from "react";

export function RequestsActionsPage({
  data,
  runAction,
}: {
  data: RequestsResponse;
  runAction: (fn: () => Promise<unknown>, success: string) => Promise<void>;
}) {
  const [borrowCreateOpen, borrowCreateHandlers] = useDisclosure(false);
  const [borrowProcessOpen, borrowProcessHandlers] = useDisclosure(false);
  const [reservationOpen, reservationHandlers] = useDisclosure(false);

  const [toShopId, setToShopId] = useState<string | null>(null);
  const [borrowFruitId, setBorrowFruitId] = useState<string | null>(null);
  const [borrowQuantity, setBorrowQuantity] = useState<number | "">(1);
  const [processRequestId, setProcessRequestId] = useState<string | null>(null);

  const [reservationFruitId, setReservationFruitId] = useState<string | null>(null);
  const [reservationQuantity, setReservationQuantity] = useState<number | "">(1);
  const [reserveDate, setReserveDate] = useState("");

  const borrowRequestOptions = Array.from(new Set(data.data.borrow.received.map((item) => item.requestId)))
    .sort()
    .map((id) => ({ value: id, label: id }));
  const shopIdOptions = Array.from(
    new Set([
      ...data.data.borrow.sent.map((item) => item.toShopId),
      ...data.data.borrow.received.map((item) => item.fromShopId),
      ...data.data.reservations.map((item) => item.shopId),
    ])
  ).sort().map((id) => ({ value: id, label: id }));
  const fruitIdOptions = Array.from(
    new Set([
      ...data.data.borrow.sent.map((item) => item.fruitId),
      ...data.data.borrow.received.map((item) => item.fruitId),
      ...data.data.reservations.map((item) => item.fruitId),
    ])
  ).sort().map((id) => ({ value: id, label: id }));

  return (
    <Stack gap="md">
      <ManagementActionCard title="Requests Actions" description="Use dialogs for borrow and reservation workflows.">
        <Group>
          <Button onClick={borrowCreateHandlers.open}>Create Borrow</Button>
          <Button variant="light" onClick={borrowProcessHandlers.open}>Process Borrow</Button>
          <Button variant="light" onClick={reservationHandlers.open}>Add Reservation</Button>
        </Group>
      </ManagementActionCard>

      <Modal opened={borrowCreateOpen} onClose={borrowCreateHandlers.close} title="Create Borrow Request" centered>
        <Stack>
          <Select label="To Shop ID" data={shopIdOptions} value={toShopId} onChange={setToShopId} />
          <Select label="Fruit ID" data={fruitIdOptions} value={borrowFruitId} onChange={setBorrowFruitId} />
          <NumberInput label="Quantity" min={1} value={borrowQuantity} onChange={(value) => setBorrowQuantity(typeof value === "number" ? value : "")} />
          <Group justify="flex-end">
            <Button
              onClick={() => {
                if (!toShopId || !borrowFruitId) return;
                void runAction(
                  () => createBorrowRequest({ toShopId, fruitId: borrowFruitId, quantity: Number(borrowQuantity || 0) }),
                  "Borrow request created."
                );
              }}
            >
              Create
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal opened={borrowProcessOpen} onClose={borrowProcessHandlers.close} title="Process Borrow Request" centered>
        <Stack>
          <Select label="Request ID" data={borrowRequestOptions} value={processRequestId} onChange={setProcessRequestId} />
          <Group justify="flex-end">
            <Button
              variant="light"
              onClick={() => {
                if (!processRequestId) return;
                void runAction(() => approveBorrowRequest(processRequestId), "Borrow request approved.");
              }}
            >
              Approve
            </Button>
            <Button
              color="red"
              variant="light"
              onClick={() => {
                if (!processRequestId) return;
                void runAction(() => rejectBorrowRequest(processRequestId), "Borrow request rejected.");
              }}
            >
              Reject
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal opened={reservationOpen} onClose={reservationHandlers.close} title="Add Reservation" centered>
        <Stack>
          <Select label="Fruit ID" data={fruitIdOptions} value={reservationFruitId} onChange={setReservationFruitId} />
          <NumberInput label="Quantity" min={1} value={reservationQuantity} onChange={(value) => setReservationQuantity(typeof value === "number" ? value : "")} />
          <TextInput label="Reserve Date (YYYY-MM-DD)" value={reserveDate} onChange={(e) => setReserveDate(e.currentTarget.value)} />
          <Group justify="flex-end">
            <Button
              onClick={() => {
                if (!reservationFruitId) return;
                const reservationId = generateEntityId("R", data.data.reservations.map((item) => item.reservationId));
                void runAction(
                  () => addReservation({ reservationId, fruitId: reservationFruitId, quantity: Number(reservationQuantity || 0), reserveDate }),
                  `Reservation added (${reservationId}).`
                );
              }}
            >
              Add
            </Button>
          </Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
