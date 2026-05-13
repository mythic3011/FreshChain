import { Loader, Stack, Text } from "@mantine/core";

export function PageStateLoading({ label = "Loading..." }: { label?: string }) {
  return (
    <Stack align="center" gap="sm" role="status" aria-busy="true" py="xl">
      <Loader size="sm" />
      <Text size="sm" c="dimmed">
        {label}
      </Text>
    </Stack>
  );
}
