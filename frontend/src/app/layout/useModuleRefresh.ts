import { useEffect } from "react";
import type { ModuleKey } from "@shared/routing";

type RefreshEventDetail = {
  module: ModuleKey | null;
};

export function useModuleRefresh(module: ModuleKey, onRefresh: () => void | Promise<void>) {
  useEffect(() => {
    function handleRefresh(event: Event) {
      const customEvent = event as CustomEvent<RefreshEventDetail>;
      if (!customEvent.detail || customEvent.detail.module !== module) {
        return;
      }
      void onRefresh();
    }

    window.addEventListener("freshchain:module-refresh", handleRefresh as EventListener);
    return () => {
      window.removeEventListener("freshchain:module-refresh", handleRefresh as EventListener);
    };
  }, [module, onRefresh]);
}
