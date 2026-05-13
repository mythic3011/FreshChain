import { useActionFeedback } from "@shared/useActionFeedback";

export function useManagementAction(onAfterSuccess?: () => Promise<void> | void) {
  const { actionState, actionMessage, runAction } = useActionFeedback(onAfterSuccess);

  async function execute(action: () => Promise<unknown> | unknown, successMessage: string) {
    await runAction(async () => {
      await action();
    }, successMessage);
  }

  return {
    actionState,
    actionMessage,
    execute,
  };
}
