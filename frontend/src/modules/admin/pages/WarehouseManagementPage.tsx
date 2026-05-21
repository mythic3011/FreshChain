import { Button, Checkbox, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import type { AdminManagementActionRequest, CityItem, CountryItem, WarehouseItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { buildNamedOptions, createIdNameMap, resolveNameFromId } from "@modules/admin/displayHelpers";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { useMemo, useState } from "react";

export function WarehouseManagementPage({
  warehouses,
  countries,
  cities,
  runAction,
}: {
  warehouses: WarehouseItem[];
  countries: CountryItem[];
  cities: CityItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedWarehouseId, setSelectedWarehouseId] = useState<string | null>(null);
  const [warehouseName, setWarehouseName] = useState("");
  const [countryId, setCountryId] = useState<string | null>(null);
  const [cityId, setCityId] = useState<string | null>(null);
  const [central, setCentral] = useState(false);

  const countryOptions = useMemo(
    () => buildNamedOptions(countries, (country) => country.countryId, (country) => country.countryName),
    [countries]
  );
  const cityOptions = useMemo(
    () => buildNamedOptions(cities, (city) => city.cityId, (city) => city.cityName),
    [cities]
  );
  const warehouseOptions = useMemo(
    () => buildNamedOptions(warehouses, (warehouse) => warehouse.warehouseId, (warehouse) => warehouse.warehouseName),
    [warehouses]
  );
  const countryNamesById = useMemo(
    () => createIdNameMap(countries, (country) => country.countryId, (country) => country.countryName),
    [countries]
  );
  const cityNamesById = useMemo(
    () => createIdNameMap(cities, (city) => city.cityId, (city) => city.cityName),
    [cities]
  );

  const filteredCityOptions = useMemo(() => {
    if (!countryId) return cityOptions;
    return buildNamedOptions(
      cities.filter((city) => city.countryId === countryId),
      (city) => city.cityId,
      (city) => city.cityName
    );
  }, [cities, cityOptions, countryId]);

  async function createWarehouse() {
    if (!warehouseName.trim() || !countryId || !cityId) return;
    const warehouseId = generateEntityId("W", warehouses.map((it) => it.warehouseId));
    await runAction({ entity: "warehouse", action: "create", warehouseId, warehouseName: warehouseName.trim(), countryId, cityId, central }, `Warehouse created (${warehouseId}).`);
    createHandlers.close();
  }

  async function updateWarehouse() {
    if (!selectedWarehouseId || !warehouseName.trim() || !countryId || !cityId) return;
    await runAction({ entity: "warehouse", action: "update", warehouseId: selectedWarehouseId, warehouseName: warehouseName.trim(), countryId, cityId, central }, "Warehouse updated.");
    editHandlers.close();
  }

  async function deleteWarehouse() {
    if (!selectedWarehouseId) return;
    await runAction({ entity: "warehouse", action: "delete", warehouseId: selectedWarehouseId }, "Warehouse deleted.");
    deleteHandlers.close();
    setSelectedWarehouseId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="Warehouse Management" description="Overlay dialogs provide guided warehouse actions.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable
        headers={["Warehouse", "Country", "City", "Central"]}
        searchPlaceholder="Search warehouses, cities, or countries..."
        rows={warehouses.map((it) => {
          const countryName = resolveNameFromId(it.countryId, countryNamesById);
          const cityName = resolveNameFromId(it.cityId, cityNamesById);
          return {
            cells: [
              <IdNameCell
                entity={{
                  id: it.warehouseId,
                  name: it.warehouseName,
                  type: "warehouse",
                  city: cityName,
                  country: countryName,
                  displayContext: `${it.warehouseId} · Warehouse · ${cityName}, ${countryName}`,
                }}
              />,
              countryName,
              cityName,
              it.central ? "Central" : "Regional",
            ],
            searchText: `${it.warehouseId} ${it.warehouseName} ${cityName} ${countryName} ${it.central ? "Central" : "Regional"}`,
          };
        })}
      />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create Warehouse" centered>
        <Stack>
          <TextInput label="Warehouse" value={warehouseName} onChange={(e) => setWarehouseName(e.currentTarget.value)} />
          <Select label="Country" searchable data={countryOptions} value={countryId} onChange={(value) => {
            setCountryId(value);
            setCityId(null);
          }} />
          <Select label="City" searchable data={filteredCityOptions} value={cityId} onChange={setCityId} />
          <Checkbox label="Central warehouse" checked={central} onChange={(e) => setCentral(e.currentTarget.checked)} />
          <Group justify="flex-end"><Button onClick={() => void createWarehouse()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit Warehouse" centered>
        <Stack>
          <Select label="Warehouse" searchable data={warehouseOptions} value={selectedWarehouseId} onChange={(value) => {
            setSelectedWarehouseId(value);
            const selected = warehouses.find((it) => it.warehouseId === value);
            setWarehouseName(selected?.warehouseName ?? "");
            setCountryId(selected?.countryId ?? null);
            setCityId(selected?.cityId ?? null);
            setCentral(Boolean(selected?.central));
          }} />
          <TextInput label="Warehouse" value={warehouseName} onChange={(e) => setWarehouseName(e.currentTarget.value)} />
          <Select label="Country" searchable data={countryOptions} value={countryId} onChange={(value) => {
            setCountryId(value);
            setCityId(null);
          }} />
          <Select label="City" searchable data={filteredCityOptions} value={cityId} onChange={setCityId} />
          <Checkbox label="Central warehouse" checked={central} onChange={(e) => setCentral(e.currentTarget.checked)} />
          <Group justify="flex-end"><Button onClick={() => void updateWarehouse()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete Warehouse" centered>
        <Stack>
          <Select label="Warehouse" searchable data={warehouseOptions} value={selectedWarehouseId} onChange={setSelectedWarehouseId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteWarehouse()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
