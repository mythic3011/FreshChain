import { Group, Table, Text, TextInput } from "@mantine/core";
import { IconSearch } from "@tabler/icons-react";
import { useMemo, useState, type ReactNode } from "react";

type AdminDataTableRow = {
  cells: ReactNode[];
  searchText: string;
};

export function AdminDataTable({
  headers,
  rows,
  searchPlaceholder = "Search...",
}: {
  headers: string[];
  rows: AdminDataTableRow[];
  searchPlaceholder?: string;
}) {
  const [search, setSearch] = useState("");

  const filteredRows = useMemo(() => {
    const needle = search.trim().toLowerCase();
    if (!needle) {
      return rows;
    }
    return rows.filter((row) => row.searchText.toLowerCase().includes(needle));
  }, [rows, search]);

  if (rows.length === 0) {
    return <Text size="sm" c="dimmed">No records.</Text>;
  }

  return (
    <>
      <Group justify="flex-end" mb="sm">
        <TextInput
          value={search}
          onChange={(event) => setSearch(event.currentTarget.value)}
          placeholder={searchPlaceholder}
          leftSection={<IconSearch size={14} />}
          size="xs"
          w={320}
        />
      </Group>
      <Table striped withTableBorder>
        <Table.Thead>
          <Table.Tr>
            {headers.map((header) => (
              <Table.Th key={header} scope="col">{header}</Table.Th>
            ))}
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {filteredRows.length === 0 ? (
            <Table.Tr>
              <Table.Td colSpan={headers.length}>
                <Text size="sm" c="dimmed">No matching records.</Text>
              </Table.Td>
            </Table.Tr>
          ) : (
            filteredRows.map((row, idx) => (
              <Table.Tr key={`${idx}-${row.searchText}`}>
                {row.cells.map((cell, cellIdx) => (
                  <Table.Td key={`${idx}-${cellIdx}`}>{cell}</Table.Td>
                ))}
              </Table.Tr>
            ))
          )}
        </Table.Tbody>
      </Table>
    </>
  );
}
