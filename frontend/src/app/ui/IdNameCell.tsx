import { Stack, Text } from "@mantine/core";
import type { EntityIdentity } from "@shared/entityIdentity";

export type IdNameCellProps = {
  entity?: EntityIdentity | null;
  emptyLabel?: string;
  compact?: boolean;
};

export function IdNameCell({
  entity,
  emptyLabel = "Not assigned",
  compact = false,
}: IdNameCellProps) {
  const id = normalize(entity?.id);
  const name = normalize(entity?.name);
  const displayName = normalize(entity?.displayName);
  const explicitContext = normalize(entity?.displayContext);
  const type = normalizeType(entity?.type);
  const city = normalize(entity?.city);
  const country = normalize(entity?.country);

  const primary = displayName ?? name ?? id;
  if (!primary) {
    return <Text size="sm" c="dimmed">{emptyLabel}</Text>;
  }

  const secondary = explicitContext ?? composeSecondary(primary, id, type, city, country);

  if (compact) {
    if (!secondary) {
      return <Text size="sm" truncate>{primary}</Text>;
    }
    return <Text size="sm" truncate>{`${primary} · ${secondary}`}</Text>;
  }

  return (
    <Stack gap={0}>
      <Text size="sm" fw={500} truncate>{primary}</Text>
      {secondary ? (
        <Text size="xs" c="dimmed" truncate>{secondary}</Text>
      ) : null}
    </Stack>
  );
}

function composeSecondary(
  primary: string,
  id?: string | null,
  type?: string | null,
  city?: string | null,
  country?: string | null
): string | null {
  const geo = joinNonBlank(city, country);
  if (isLocationLike(type) && !geo) {
    return id ? "Context unavailable" : null;
  }

  const parts: string[] = [];
  if (id && id !== primary) {
    parts.push(id);
  }
  if (type && isLocationLike(type) && geo) {
    parts.push(typeLabel(type));
  }
  if (geo) {
    parts.push(geo);
  }
  if (parts.length > 0) {
    return parts.join(" · ");
  }
  if (id) {
    return "Context unavailable";
  }
  return null;
}

function isLocationLike(type?: string | null): boolean {
  return type === "shop" || type === "warehouse" || type === "location";
}

function joinNonBlank(first?: string | null, second?: string | null): string | null {
  if (!first && !second) {
    return null;
  }
  if (!first) {
    return second ?? null;
  }
  if (!second) {
    return first;
  }
  return `${first}, ${second}`;
}

function typeLabel(type: string): string {
  const normalized = type.toLowerCase();
  if (normalized === "shop") {
    return "Shop";
  }
  if (normalized === "warehouse") {
    return "Warehouse";
  }
  if (normalized === "fruit") {
    return "Fruit";
  }
  if (normalized === "reference") {
    return "Reference";
  }
  if (normalized === "delivery") {
    return "Delivery";
  }
  return normalized.charAt(0).toUpperCase() + normalized.slice(1);
}

function normalizeType(value?: string | null): string | null {
  const normalized = normalize(value);
  if (!normalized) {
    return null;
  }
  if (normalized.toLowerCase() === "reservation" || normalized.toLowerCase() === "reserve") {
    return "reserve";
  }
  return normalized.toLowerCase();
}

function normalize(value?: string | null): string | null {
  if (value == null) {
    return null;
  }
  const trimmed = value.trim();
  if (!trimmed || trimmed === "N/A") {
    return null;
  }
  return trimmed;
}
