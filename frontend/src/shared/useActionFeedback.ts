import { useState } from "react";
import { toUserErrorMessage } from "./errors";

type ActionState = "idle" | "success" | "error";

export function useActionFeedback(onSuccess?: () => Promise<void> | void) {
  const [actionState, setActionState] = useState<ActionState>("idle");
  const [actionMessage, setActionMessage] = useState("");

  async function runAction(fn: () => Promise<unknown>, okMessage: string) {
    try {
      await fn();
      setActionState("success");
      setActionMessage(okMessage);
      if (onSuccess) {
        await onSuccess();
      }
    } catch (err) {
      setActionState("error");
      setActionMessage(toUserErrorMessage(err));
    }
  }

  return {
    actionState,
    actionMessage,
    runAction,
  };
}

