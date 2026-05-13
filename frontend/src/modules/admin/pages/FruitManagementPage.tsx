import { Button, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import type { AdminManagementActionRequest, CityItem, CountryItem, FruitItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { useMemo, useState } from "react";

export function FruitManagementPage({
  fruits,
  cities,
  countries,
  runAction,
}: {
  fruits: FruitItem[];
  cities: CityItem[];
  countries: CountryItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedFruitId, setSelectedFruitId] = useState<string | null>(null);
  const [fruitName, setFruitName] = useState("");
  const [sourceCountryId, setSourceCountryId] = useState<string | null>(null);
  const [sourceCityId, setSourceCityId] = useState<string | null>(null);

  const countryOptions = countries.map((country) => ({ value: country.countryId, label: `${country.countryId} - ${country.countryName}` }));
  const cityOptions = cities.map((city) => ({ value: city.cityId, label: `${city.cityId} - ${city.cityName}` }));
  const filteredCityOptions = useMemo(() => {
    if (!sourceCountryId) return cityOptions;
    return cities
      .filter((city) => city.countryId === sourceCountryId)
      .map((city) => ({ value: city.cityId, label: `${city.cityId} - ${city.cityName}` }));
  }, [cities, cityOptions, sourceCountryId]);
  const fruitOptions = fruits.map((fruit) => ({ value: fruit.fruitId, label: `${fruit.fruitId} - ${fruit.fruitName}` }));

  function hydrateFromFruit(fruitId: string | null) {
    const selected = fruits.find((it) => it.fruitId === fruitId);
    setFruitName(selected?.fruitName ?? "");
    setSourceCityId(selected?.sourceCityId ?? null);
    const sourceCity = cities.find((it) => it.cityId === selected?.sourceCityId);
    setSourceCountryId(sourceCity?.countryId ?? null);
  }

  async function createFruit() {
    if (!fruitName.trim() || !sourceCityId) return;
    const fruitId = generateEntityId("F", fruits.map((it) => it.fruitId));
    await runAction({ entity: "fruit", action: "create", fruitId, fruitName: fruitName.trim(), sourceCityId }, `Fruit created (${fruitId}).`);
    createHandlers.close();
    setFruitName("");
    setSourceCityId(null);
    setSourceCountryId(null);
  }

  async function updateFruit() {
    if (!selectedFruitId || !fruitName.trim() || !sourceCityId) return;
    await runAction({ entity: "fruit", action: "update", fruitId: selectedFruitId, fruitName: fruitName.trim(), sourceCityId }, "Fruit updated.");
    editHandlers.close();
  }

  async function deleteFruit() {
    if (!selectedFruitId) return;
    await runAction({ entity: "fruit", action: "delete", fruitId: selectedFruitId }, "Fruit deleted.");
    deleteHandlers.close();
    setSelectedFruitId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="Fruit Management" description="Create, edit, or delete fruit records through action dialogs.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable headers={["Fruit ID", "Fruit Name", "Source City ID"]} rows={fruits.map((it) => [it.fruitId, it.fruitName, it.sourceCityId])} />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create Fruit" centered>
        <Stack>
          <TextInput label="Fruit Name" value={fruitName} onChange={(e) => setFruitName(e.currentTarget.value)} />
          <Select label="Source Country" searchable data={countryOptions} value={sourceCountryId} onChange={(value) => {
            setSourceCountryId(value);
            setSourceCityId(null);
          }} />
          <Select label="Source City" searchable data={filteredCityOptions} value={sourceCityId} onChange={setSourceCityId} />
          <Group justify="flex-end"><Button onClick={() => void createFruit()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit Fruit" centered>
        <Stack>
          <Select label="Fruit" searchable data={fruitOptions} value={selectedFruitId} onChange={(value) => {
            setSelectedFruitId(value);
            hydrateFromFruit(value);
          }} />
          <TextInput label="Fruit Name" value={fruitName} onChange={(e) => setFruitName(e.currentTarget.value)} />
          <Select label="Source Country" searchable data={countryOptions} value={sourceCountryId} onChange={(value) => {
            setSourceCountryId(value);
            setSourceCityId(null);
          }} />
          <Select label="Source City" searchable data={filteredCityOptions} value={sourceCityId} onChange={setSourceCityId} />
          <Group justify="flex-end"><Button onClick={() => void updateFruit()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete Fruit" centered>
        <Stack>
          <Select label="Fruit" searchable data={fruitOptions} value={selectedFruitId} onChange={setSelectedFruitId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteFruit()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
