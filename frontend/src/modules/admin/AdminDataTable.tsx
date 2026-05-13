import { Table, Text } from "@mantine/core";

export function AdminDataTable({ headers, rows }: { headers: string[]; rows: string[][] }) {
  if (rows.length === 0) {
    return <Text size="sm" c="dimmed">No records.</Text>;
  }

  return (
    <Table striped withTableBorder>
      <Table.Thead>
        <Table.Tr>
          {headers.map((header) => (
            <Table.Th key={header}>{header}</Table.Th>
          ))}
        </Table.Tr>
      </Table.Thead>
      <Table.Tbody>
        {rows.map((row, idx) => (
          <Table.Tr key={`${idx}-${row.join("|")}`}>
            {row.map((cell, cellIdx) => (
              <Table.Td key={`${idx}-${cellIdx}`}>{cell}</Table.Td>
            ))}
          </Table.Tr>
        ))}
      </Table.Tbody>
    </Table>
  );
}
