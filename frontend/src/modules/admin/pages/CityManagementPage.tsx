import { Button, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import type { AdminManagementActionRequest, CityItem, CountryItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { useState } from "react";

export function CityManagementPage({
  cities,
  countries,
  runAction,
}: {
  cities: CityItem[];
  countries: CountryItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedCityId, setSelectedCityId] = useState<string | null>(null);
  const [cityName, setCityName] = useState("");
  const [countryId, setCountryId] = useState<string | null>(null);

  const cityOptions = cities.map((city) => ({ value: city.cityId, label: `${city.cityId} - ${city.cityName}` }));
  const countryOptions = countries.map((country) => ({ value: country.countryId, label: `${country.countryId} - ${country.countryName}` }));

  async function createCity() {
    if (!cityName.trim() || !countryId) return;
    const cityId = generateEntityId("CITY", cities.map((it) => it.cityId));
    await runAction({ entity: "city", action: "create", cityId, cityName: cityName.trim(), countryId }, `City created (${cityId}).`);
    createHandlers.close();
  }

  async function updateCity() {
    if (!selectedCityId || !cityName.trim() || !countryId) return;
    await runAction({ entity: "city", action: "update", cityId: selectedCityId, cityName: cityName.trim(), countryId }, "City updated.");
    editHandlers.close();
  }

  async function deleteCity() {
    if (!selectedCityId) return;
    await runAction({ entity: "city", action: "delete", cityId: selectedCityId }, "City deleted.");
    deleteHandlers.close();
    setSelectedCityId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="City Management" description="Manage city records with guided action dialogs.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable headers={["City ID", "City Name", "Country ID"]} rows={cities.map((it) => [it.cityId, it.cityName, it.countryId])} />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create City" centered>
        <Stack>
          <TextInput label="City Name" value={cityName} onChange={(e) => setCityName(e.currentTarget.value)} />
          <Select label="Country" searchable data={countryOptions} value={countryId} onChange={setCountryId} />
          <Group justify="flex-end"><Button onClick={() => void createCity()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit City" centered>
        <Stack>
          <Select label="City" searchable data={cityOptions} value={selectedCityId} onChange={(value) => {
            setSelectedCityId(value);
            const selected = cities.find((it) => it.cityId === value);
            setCityName(selected?.cityName ?? "");
            setCountryId(selected?.countryId ?? null);
          }} />
          <TextInput label="City Name" value={cityName} onChange={(e) => setCityName(e.currentTarget.value)} />
          <Select label="Country" searchable data={countryOptions} value={countryId} onChange={setCountryId} />
          <Group justify="flex-end"><Button onClick={() => void updateCity()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete City" centered>
        <Stack>
          <Select label="City" searchable data={cityOptions} value={selectedCityId} onChange={setSelectedCityId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteCity()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
