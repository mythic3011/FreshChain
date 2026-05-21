import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from "react";
import type { ModuleKey, SearchIntentType } from "@shared/routing";

export type CommandIntent = {
  type: SearchIntentType;
  module: ModuleKey;
  section: string;
  action: string;
  targetId?: string;
  payload?: Record<string, unknown>;
};

type IntentContextValue = {
  setIntent: (intent: CommandIntent | null) => void;
  consumeIntent: (module: ModuleKey, section?: string) => CommandIntent | null;
  peekIntent: () => CommandIntent | null;
};

const IntentContext = createContext<IntentContextValue | null>(null);

export function CommandIntentProvider({ children }: { children: ReactNode }) {
  const [intent, setIntentState] = useState<CommandIntent | null>(null);

  const setIntent = useCallback((next: CommandIntent | null) => {
    setIntentState(next);
  }, []);

  const consumeIntent = useCallback((module: ModuleKey, section?: string) => {
    if (!intent) {
      return null;
    }
    if (intent.module !== module) {
      return null;
    }
    if (section && intent.section !== section) {
      return null;
    }
    setIntentState(null);
    return intent;
  }, [intent]);

  const peekIntent = useCallback(() => intent, [intent]);

  const value = useMemo<IntentContextValue>(() => ({
    setIntent,
    consumeIntent,
    peekIntent,
  }), [setIntent, consumeIntent, peekIntent]);

  return <IntentContext.Provider value={value}>{children}</IntentContext.Provider>;
}

function useIntentContext() {
  const context = useContext(IntentContext);
  if (!context) {
    throw new Error("CommandIntentStore is unavailable outside CommandIntentProvider.");
  }
  return context;
}

export function useSetCommandIntent() {
  return useIntentContext().setIntent;
}

export function useConsumeCommandIntent() {
  return useIntentContext().consumeIntent;
}

export function usePeekCommandIntent() {
  return useIntentContext().peekIntent;
}
