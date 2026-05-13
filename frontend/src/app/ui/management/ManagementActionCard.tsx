import { Button, Card, Group, Stack, Text } from "@mantine/core";
import type { ReactNode } from "react";

export function ManagementActionCard({
  title,
  description,
  children,
  submitLabel,
  onSubmit,
  submitting = false,
}: {
  title: string;
  description?: string;
  children: ReactNode;
  submitLabel?: string;
  onSubmit?: () => void;
  submitting?: boolean;
}) {
  return (
    <Card withBorder radius="md">
      <Stack gap="sm">
        <Text fw={600}>{title}</Text>
        {description ? <Text size="sm" c="dimmed">{description}</Text> : null}
        {children}
        {submitLabel && onSubmit ? (
          <Group justify="flex-end">
            <Button loading={submitting} onClick={onSubmit}>
              {submitLabel}
            </Button>
          </Group>
        ) : null}
      </Stack>
    </Card>
  );
}
