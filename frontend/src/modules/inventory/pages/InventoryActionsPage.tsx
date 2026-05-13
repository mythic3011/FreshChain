import { Button, Group, Modal, NumberInput, Select, Stack } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import type { InventoryResponse } from "@modules/inventory/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { addInventoryStock, deleteInventoryStock, updateInventoryStock } from "@modules/inventory/api";
import { useState } from "react";

export function InventoryActionsPage({
  data,
  runAction,
}: {
  data: InventoryResponse;
  runAction: (fn: () => Promise<unknown>, success: string) => Promise<void>;
}) {
  const [addOpen, addHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [removeOpen, removeHandlers] = useDisclosure(false);

  const [editStockId, setEditStockId] = useState<string | null>(null);
  const [createFruitId, setCreateFruitId] = useState<string | null>(null);
  const [editFruitId, setEditFruitId] = useState<string | null>(null);
  const [createQuantity, setCreateQuantity] = useState<number | "">(1);
  const [editQuantity, setEditQuantity] = useState<number | "">(1);
  const [deleteStockId, setDeleteStockId] = useState<string | null>(null);

  const stockOptions = Array.from(new Set(data.data.items.map((item) => item.stockId)))
    .sort()
    .map((id) => ({ value: id, label: id }));
  const fruitOptions = Array.from(new Set(data.data.items.map((item) => item.fruitId)))
    .sort()
    .map((id) => ({ value: id, label: id }));

  return (
    <Stack gap="md">
      <ManagementActionCard title="Inventory Actions" description="Use dialogs to add, edit, and remove stock records.">
        <Group>
          <Button onClick={addHandlers.open}>Add</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={removeHandlers.open}>Remove</Button>
        </Group>
      </ManagementActionCard>

      <Modal opened={addOpen} onClose={addHandlers.close} title="Add Stock" centered>
        <Stack>
          <Select label="Fruit ID" data={fruitOptions} value={createFruitId} onChange={setCreateFruitId} />
          <NumberInput label="Quantity" min={1} value={createQuantity} onChange={(value) => setCreateQuantity(typeof value === "number" ? value : "")} />
          <Group justify="flex-end">
            <Button
              onClick={() => {
                const stockId = generateEntityId("STK", data.data.items.map((item) => item.stockId));
                if (!createFruitId) return;
                void runAction(
                  () => addInventoryStock({ stockId, fruitId: createFruitId, quantity: Number(createQuantity || 0) }),
                  `Stock added (${stockId}).`
                );
              }}
            >
              Submit
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit Stock" centered>
        <Stack>
          <Select
            label="Stock ID"
            data={stockOptions}
            value={editStockId}
            onChange={(value) => {
              setEditStockId(value);
              const selected = data.data.items.find((item) => item.stockId === value);
              setEditFruitId(selected?.fruitId ?? null);
              setEditQuantity(selected?.quantity ?? 1);
            }}
          />
          <Select label="Fruit ID" data={fruitOptions} value={editFruitId} onChange={setEditFruitId} />
          <NumberInput label="Quantity" min={1} value={editQuantity} onChange={(value) => setEditQuantity(typeof value === "number" ? value : "")} />
          <Group justify="flex-end">
            <Button
              onClick={() => {
                if (!editStockId || !editFruitId) return;
                void runAction(
                  () => updateInventoryStock({ stockId: editStockId, fruitId: editFruitId, quantity: Number(editQuantity || 0) }),
                  "Stock updated."
                );
              }}
            >
              Submit
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal opened={removeOpen} onClose={removeHandlers.close} title="Remove Stock" centered>
        <Stack>
          <Select label="Stock ID" data={stockOptions} value={deleteStockId} onChange={setDeleteStockId} />
          <Group justify="flex-end">
            <Button
              color="red"
              onClick={() => {
                if (!deleteStockId) return;
                void runAction(() => deleteInventoryStock(deleteStockId), "Stock removed.");
              }}
            >
              Remove
            </Button>
          </Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
