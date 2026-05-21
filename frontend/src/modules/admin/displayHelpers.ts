export function createIdNameMap<T>(
  items: ReadonlyArray<T>,
  idSelector: (item: T) => string,
  nameSelector: (item: T) => string
): Readonly<Record<string, string>> {
  const map: Record<string, string> = {};
  for (const item of items) {
    const id = idSelector(item);
    if (!id) {
      continue;
    }
    map[id] = nameSelector(item);
  }
  return map;
}

export function resolveNameFromId(id: string, idNameMap: Readonly<Record<string, string>>): string {
  if (!id) {
    return "N/A";
  }
  return idNameMap[id] ?? id;
}

export function buildNamedOptions<T>(
  items: ReadonlyArray<T>,
  idSelector: (item: T) => string,
  nameSelector: (item: T) => string
): Array<{ value: string; label: string }> {
  return items.map((item) => {
    const id = idSelector(item);
    const name = nameSelector(item);
    if (!id) {
      return { value: "", label: name };
    }
    if (!name || name === id) {
      return { value: id, label: id };
    }
    return { value: id, label: `${name} (${id})` };
  });
}
