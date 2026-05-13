import { Button, Group, Modal, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { useState } from "react";

export function ReportingActionsPage({
  onApply,
  onExport,
  initialFilterType,
  initialFilterValue,
}: {
  onApply: (filterType: "shop" | "city" | "country", filterValue: string) => void;
  onExport: () => Promise<void>;
  initialFilterType: "shop" | "city" | "country";
  initialFilterValue: string;
}) {
  const [filterOpen, filterHandlers] = useDisclosure(false);
  const [exportOpen, exportHandlers] = useDisclosure(false);
  const [filterType, setFilterType] = useState<"shop" | "city" | "country">(initialFilterType);
  const [filterValue, setFilterValue] = useState(initialFilterValue);

  return (
    <Stack gap="md">
      <ManagementActionCard title="Reporting Actions" description="Open filter and export dialogs for reporting operations.">
        <Group>
          <Button onClick={filterHandlers.open}>Apply Filter</Button>
          <Button variant="light" onClick={exportHandlers.open}>Export CSV</Button>
        </Group>
      </ManagementActionCard>

      <Modal opened={filterOpen} onClose={filterHandlers.close} title="Apply Reporting Filter" centered>
        <Stack>
          <Select
            label="Filter Type"
            data={[{ value: "shop", label: "Shop" }, { value: "city", label: "City" }, { value: "country", label: "Country" }]}
            value={filterType}
            onChange={(value) => setFilterType((value as "shop" | "city" | "country") ?? "shop")}
          />
          <TextInput label="Filter Value" value={filterValue} onChange={(e) => setFilterValue(e.currentTarget.value)} />
          <Group justify="flex-end">
            <Button onClick={() => {
              onApply(filterType, filterValue);
              filterHandlers.close();
            }}>Apply</Button>
          </Group>
        </Stack>
      </Modal>

      <Modal opened={exportOpen} onClose={exportHandlers.close} title="Export Reserve Needs CSV" centered>
        <Stack>
          <Button onClick={() => void onExport()}>Export</Button>
        </Stack>
      </Modal>
    </Stack>
  );
}
