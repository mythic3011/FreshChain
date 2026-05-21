import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from "react";
import type { ModuleKey } from "@shared/routing";
import type { DynamicFindItem } from "./commandSearch";

type SearchRegistryContextValue = {
  setModuleFindItems: (module: ModuleKey, items: ReadonlyArray<DynamicFindItem>) => void;
  getAllFindItems: () => ReadonlyArray<DynamicFindItem>;
};

const SearchRegistryContext = createContext<SearchRegistryContextValue | null>(null);

export function SearchIndexProvider({ children }: { children: ReactNode }) {
  const [moduleItems, setModuleItems] = useState<Record<ModuleKey, ReadonlyArray<DynamicFindItem>>>({
    admin: [],
    inventory: [],
    delivery: [],
    requests: [],
    reporting: [],
  });

  const setModuleFindItems = useCallback((module: ModuleKey, items: ReadonlyArray<DynamicFindItem>) => {
    setModuleItems((previous) => {
      if (previous[module] === items) {
        return previous;
      }
      return {
        ...previous,
        [module]: items,
      };
    });
  }, []);

  const getAllFindItems = useCallback(() => {
    return Object.values(moduleItems).flatMap((items) => items);
  }, [moduleItems]);

  const value = useMemo<SearchRegistryContextValue>(() => ({
    setModuleFindItems,
    getAllFindItems,
  }), [setModuleFindItems, getAllFindItems]);

  return <SearchRegistryContext.Provider value={value}>{children}</SearchRegistryContext.Provider>;
}

function useSearchRegistryContext() {
  const context = useContext(SearchRegistryContext);
  if (!context) {
    throw new Error("SearchIndexStore is unavailable outside SearchIndexProvider.");
  }
  return context;
}

export function useRegisterFindItems(module: ModuleKey) {
  const { setModuleFindItems } = useSearchRegistryContext();
  return useCallback(
    (items: ReadonlyArray<DynamicFindItem>) => {
      setModuleFindItems(module, items);
    },
    [module, setModuleFindItems]
  );
}

export function useGetFindItems() {
  return useSearchRegistryContext().getAllFindItems;
}
