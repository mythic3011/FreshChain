import { Card, Group, Table, Text, TextInput } from "@mantine/core";
import {
  type ColumnFiltersState,
  type ColumnDef,
  flexRender,
  getCoreRowModel,
  getFilteredRowModel,
  getSortedRowModel,
  type SortingState,
  useReactTable,
} from "@tanstack/react-table";
import { IconSearch, IconSelector } from "@tabler/icons-react";
import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";

const filterSchema = z.object({
  search: z.string().max(120),
});

type FilterForm = z.infer<typeof filterSchema>;

export function DataTableCard<T>({
  title,
  columns,
  rows,
  emptyText = "No records available.",
  searchPlaceholder = "Search...",
}: {
  title: string;
  columns: ColumnDef<T>[];
  rows: T[];
  emptyText?: string;
  searchPlaceholder?: string;
}) {
  const [sorting, setSorting] = useState<SortingState>([]);
  const [globalFilter, setGlobalFilter] = useState("");
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const form = useForm<FilterForm>({
    resolver: zodResolver(filterSchema),
    defaultValues: { search: "" },
  });
  const search = form.watch("search");

  useEffect(() => {
    setGlobalFilter(search ?? "");
  }, [search]);

  const table = useReactTable({
    data: rows,
    columns,
    state: {
      sorting,
      globalFilter,
      columnFilters,
    },
    onSortingChange: setSorting,
    onGlobalFilterChange: setGlobalFilter,
    onColumnFiltersChange: setColumnFilters,
    getCoreRowModel: getCoreRowModel(),
    getSortedRowModel: getSortedRowModel(),
    getFilteredRowModel: getFilteredRowModel(),
  });

  return (
    <Card withBorder radius="md">
      <Group justify="space-between" align="end" mb="sm">
        <Text fw={600}>{title}</Text>
        <TextInput
          leftSection={<IconSearch size={14} />}
          placeholder={searchPlaceholder}
          {...form.register("search")}
          w={280}
          size="xs"
        />
      </Group>
      <Table striped withTableBorder>
        <Table.Thead>
          {table.getHeaderGroups().map((headerGroup) => (
            <Table.Tr key={headerGroup.id}>
              {headerGroup.headers.map((header) => (
                <Table.Th key={header.id} scope="col">
                  {/* Keep native table semantics for accessibility. */}
                  {header.isPlaceholder ? null : (
                    <Group
                      gap={4}
                      justify="flex-start"
                      style={{ cursor: header.column.getCanSort() ? "pointer" : "default" }}
                      onClick={header.column.getToggleSortingHandler()}
                    >
                      <span>{flexRender(header.column.columnDef.header, header.getContext())}</span>
                      {header.column.getCanSort() ? <IconSelector size={12} /> : null}
                    </Group>
                  )}
                </Table.Th>
              ))}
            </Table.Tr>
          ))}
        </Table.Thead>
        <Table.Tbody>
          {table.getRowModel().rows.length === 0 ? (
            <Table.Tr>
              <Table.Td colSpan={columns.length}>
                <Text size="sm" c="dimmed">{emptyText}</Text>
              </Table.Td>
            </Table.Tr>
          ) : (
            table.getRowModel().rows.map((row) => (
              <Table.Tr key={row.id}>
                {row.getVisibleCells().map((cell) => (
                  <Table.Td key={cell.id}>
                    {flexRender(cell.column.columnDef.cell, cell.getContext())}
                  </Table.Td>
                ))}
              </Table.Tr>
            ))
          )}
        </Table.Tbody>
      </Table>
    </Card>
  );
}
