import { Alert, Button, Group, Text } from "@mantine/core";

export function PageStateError({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <Alert color="red" title="Something went wrong">
      <Text size="sm">{message}</Text>
      {onRetry ? (
        <Group mt="sm">
          <Button color="red" variant="light" onClick={onRetry}>
            Retry
          </Button>
        </Group>
      ) : null}
    </Alert>
  );
}
