import type { ColumnDef } from "@tanstack/react-table";

export type AccessorColumnSpec<T> = {
  key: keyof T & string;
  header: string;
};

export function accessorColumns<T>(specs: AccessorColumnSpec<T>[]): ColumnDef<T>[] {
  return specs.map((spec) => ({
    accessorKey: spec.key,
    header: spec.header,
  }));
}

export function computedColumn<T>({
  id,
  header,
  cell,
}: {
  id: string;
  header: string;
  cell: (row: T) => string | number;
}): ColumnDef<T> {
  return {
    id,
    header,
    cell: ({ row }) => cell(row.original),
  };
}

