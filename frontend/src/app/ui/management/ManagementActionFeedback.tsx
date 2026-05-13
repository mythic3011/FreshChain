import { ActionFeedback } from "@app/ui/ActionFeedback";

export function ManagementActionFeedback({
  state,
  message,
}: {
  state: "idle" | "success" | "error";
  message: string | null;
}) {
  return <ActionFeedback state={state} message={message ?? undefined} />;
}
