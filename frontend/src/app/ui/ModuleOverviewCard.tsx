import { Badge, Card, Group, SimpleGrid, Text } from "@mantine/core";

export type ModuleKpi = {
  label: string;
  value: string | number;
};

export function ModuleOverviewCard({
  title,
  status,
  details = [],
  kpis = [],
}: {
  title: string;
  status: string;
  details?: string[];
  kpis?: ModuleKpi[];
}) {
  return (
    <Card withBorder radius="md">
      <Group justify="space-between">
        <Text fw={600}>{title}</Text>
        <Badge color={status === "ready" ? "green" : "yellow"}>{status}</Badge>
      </Group>

      {details.map((line) => (
        <Text key={line} size="sm" mt="xs">
          {line}
        </Text>
      ))}

      {kpis.length > 0 ? (
        <SimpleGrid cols={{ base: 1, sm: 2, md: 4 }} spacing="sm" mt="md">
          {kpis.map((kpi) => (
            <Card key={kpi.label} withBorder radius="sm" p="sm">
              <Text size="xs" c="dimmed">{kpi.label}</Text>
              <Text fw={700} size="lg">{kpi.value}</Text>
            </Card>
          ))}
        </SimpleGrid>
      ) : null}
    </Card>
  );
}

