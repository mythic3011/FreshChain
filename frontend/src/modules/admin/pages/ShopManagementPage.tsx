import { Button, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import type { AdminManagementActionRequest, CityItem, ShopItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { buildNamedOptions, createIdNameMap, resolveNameFromId } from "@modules/admin/displayHelpers";
import { useMemo, useState } from "react";

export function ShopManagementPage({
  shops,
  cities,
  runAction,
}: {
  shops: ShopItem[];
  cities: CityItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedShopId, setSelectedShopId] = useState<string | null>(null);
  const [shopName, setShopName] = useState("");
  const [cityId, setCityId] = useState<string | null>(null);

  const cityOptions = useMemo(
    () => buildNamedOptions(cities, (city) => city.cityId, (city) => city.cityName),
    [cities]
  );
  const shopOptions = useMemo(
    () => buildNamedOptions(shops, (shop) => shop.shopId, (shop) => shop.shopName),
    [shops]
  );
  const cityNamesById = useMemo(
    () => createIdNameMap(cities, (city) => city.cityId, (city) => city.cityName),
    [cities]
  );

  async function createShop() {
    if (!shopName.trim() || !cityId) return;
    const shopId = generateEntityId("S", shops.map((it) => it.shopId));
    await runAction({ entity: "shop", action: "create", shopId, shopName: shopName.trim(), cityId }, `Shop created (${shopId}).`);
    createHandlers.close();
  }

  async function updateShop() {
    if (!selectedShopId || !shopName.trim() || !cityId) return;
    await runAction({ entity: "shop", action: "update", shopId: selectedShopId, shopName: shopName.trim(), cityId }, "Shop updated.");
    editHandlers.close();
  }

  async function deleteShop() {
    if (!selectedShopId) return;
    await runAction({ entity: "shop", action: "delete", shopId: selectedShopId }, "Shop deleted.");
    deleteHandlers.close();
    setSelectedShopId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="Shop Management" description="Use action dialogs instead of manual ID forms.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable
        headers={["Shop", "City"]}
        searchPlaceholder="Search shops or cities..."
        rows={shops.map((it) => {
          const cityName = resolveNameFromId(it.cityId, cityNamesById);
          return {
            cells: [
              <IdNameCell
                entity={{
                  id: it.shopId,
                  name: it.shopName,
                  type: "shop",
                  city: cityName,
                }}
              />,
              cityName,
            ],
            searchText: `${it.shopId} ${it.shopName} ${cityName}`,
          };
        })}
      />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create Shop" centered>
        <Stack>
          <TextInput label="Shop" value={shopName} onChange={(e) => setShopName(e.currentTarget.value)} />
          <Select label="City" searchable data={cityOptions} value={cityId} onChange={setCityId} />
          <Group justify="flex-end"><Button onClick={() => void createShop()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit Shop" centered>
        <Stack>
          <Select label="Shop" searchable data={shopOptions} value={selectedShopId} onChange={(value) => {
            setSelectedShopId(value);
            const selected = shops.find((it) => it.shopId === value);
            setShopName(selected?.shopName ?? "");
            setCityId(selected?.cityId ?? null);
          }} />
          <TextInput label="Shop" value={shopName} onChange={(e) => setShopName(e.currentTarget.value)} />
          <Select label="City" searchable data={cityOptions} value={cityId} onChange={setCityId} />
          <Group justify="flex-end"><Button onClick={() => void updateShop()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete Shop" centered>
        <Stack>
          <Select label="Shop" searchable data={shopOptions} value={selectedShopId} onChange={setSelectedShopId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteShop()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
