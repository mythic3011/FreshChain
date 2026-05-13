import { Button, Stack, Text, Title } from "@mantine/core";

export function PageStateEmpty({
  title,
  description,
  actionLabel,
  onAction,
}: {
  title: string;
  description: string;
  actionLabel?: string;
  onAction?: () => void;
}) {
  return (
    <Stack align="center" gap="xs" py="xl">
      <Title order={4}>{title}</Title>
      <Text c="dimmed">{description}</Text>
      {actionLabel && onAction ? <Button onClick={onAction}>{actionLabel}</Button> : null}
    </Stack>
  );
}
