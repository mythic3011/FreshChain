import { Button, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import type { AdminManagementActionRequest, CountryItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { buildNamedOptions } from "@modules/admin/displayHelpers";
import { useMemo, useState } from "react";

export function CountryManagementPage({
  countries,
  runAction,
}: {
  countries: CountryItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedCountryId, setSelectedCountryId] = useState<string | null>(null);
  const [countryName, setCountryName] = useState("");

  const countryOptions = useMemo(
    () => buildNamedOptions(countries, (country) => country.countryId, (country) => country.countryName),
    [countries]
  );

  async function createCountry() {
    if (!countryName.trim()) return;
    const countryId = generateEntityId("C", countries.map((it) => it.countryId));
    await runAction({ entity: "country", action: "create", countryId, countryName: countryName.trim() }, `Country created (${countryId}).`);
    createHandlers.close();
    setCountryName("");
  }

  async function updateCountry() {
    if (!selectedCountryId || !countryName.trim()) return;
    await runAction({ entity: "country", action: "update", countryId: selectedCountryId, countryName: countryName.trim() }, "Country updated.");
    editHandlers.close();
  }

  async function deleteCountry() {
    if (!selectedCountryId) return;
    await runAction({ entity: "country", action: "delete", countryId: selectedCountryId }, "Country deleted.");
    deleteHandlers.close();
    setSelectedCountryId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="Country Management" description="Use dialogs to create, edit, or delete countries.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable
        headers={["Country"]}
        searchPlaceholder="Search countries..."
        rows={countries.map((it) => ({
          cells: [
            <IdNameCell
              entity={{
                id: it.countryId,
                name: it.countryName,
                type: "country",
              }}
            />,
          ],
          searchText: `${it.countryId} ${it.countryName}`,
        }))}
      />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create Country" centered>
        <Stack>
          <TextInput label="Country Name" value={countryName} onChange={(e) => setCountryName(e.currentTarget.value)} />
          <Group justify="flex-end"><Button onClick={() => void createCountry()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit Country" centered>
        <Stack>
          <Select
            label="Country"
            searchable
            data={countryOptions}
            value={selectedCountryId}
            onChange={(value) => {
              setSelectedCountryId(value);
              setCountryName(countries.find((it) => it.countryId === value)?.countryName ?? "");
            }}
          />
          <TextInput label="Country Name" value={countryName} onChange={(e) => setCountryName(e.currentTarget.value)} />
          <Group justify="flex-end"><Button onClick={() => void updateCountry()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete Country" centered>
        <Stack>
          <Select label="Country" searchable data={countryOptions} value={selectedCountryId} onChange={setSelectedCountryId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteCountry()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
