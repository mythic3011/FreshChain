import { Alert, Text } from "@mantine/core";

export function ActionFeedback({
  state,
  message,
}: {
  state: "idle" | "success" | "error";
  message?: string;
}) {
  if (state === "idle" || !message) {
    return null;
  }

  return (
    <Alert color={state === "success" ? "green" : "red"}>
      <Text size="sm">{message}</Text>
    </Alert>
  );
}
