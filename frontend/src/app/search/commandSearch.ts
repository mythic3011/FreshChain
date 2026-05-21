import {
  allowedRoutesForRole,
  moduleTitle,
  type AppRole,
  type ModuleKey,
  type ModuleRoutePath,
  type RouteMeta,
} from "@shared/routing";
import type { CommandIntent } from "@app/intent/CommandIntentStore";
import { buildCommandActionItems } from "./commandRegistry";

export type CommandSearchKind = "go-to" | "run" | "find";

export type CommandSearchItem = {
  id: string;
  kind: CommandSearchKind;
  title: string;
  subtitle: string;
  keywords: ReadonlyArray<string>;
  targetRoute: ModuleRoutePath;
  roleGuard: ReadonlyArray<AppRole>;
  intentPayload?: CommandIntent;
};

export type DynamicFindItem = {
  id: string;
  module: ModuleKey;
  section: string;
  title: string;
  subtitle: string;
  keywords: ReadonlyArray<string>;
  targetRoute: ModuleRoutePath;
  targetId?: string;
  roleGuard: ReadonlyArray<AppRole>;
};

export function buildCommandSearchItems(
  role: string,
  dynamicItems: ReadonlyArray<DynamicFindItem>
): ReadonlyArray<CommandSearchItem> {
  const routeItems = allowedRoutesForRole(role).map(routeToSearchItem);
  const actionItems = buildCommandActionItems(role)
    .map<CommandSearchItem>((action) => ({
      id: action.id,
      kind: "run",
      title: action.title,
      subtitle: action.subtitle,
      keywords: action.keywords,
      targetRoute: action.targetRoute,
      roleGuard: action.roleGuard,
      intentPayload: action.intentPayload,
    }));

  const findItems = dynamicItems
    .filter((item) => item.roleGuard.includes(role as AppRole))
    .map<CommandSearchItem>((item) => ({
      id: `find:${item.id}`,
      kind: "find",
      title: item.title,
      subtitle: item.subtitle,
      keywords: item.keywords,
      targetRoute: item.targetRoute,
      roleGuard: item.roleGuard,
      intentPayload: {
        type: "focus-row",
        module: item.module,
        section: item.section,
        action: "focus-row",
        targetId: item.targetId,
      },
    }));

  return [...routeItems, ...actionItems, ...findItems];
}

export function searchCommandItems(
  query: string,
  items: ReadonlyArray<CommandSearchItem>,
  max = 24
): ReadonlyArray<CommandSearchItem> {
  const keyword = query.trim().toLowerCase();
  if (!keyword) {
    return items.slice(0, max);
  }

  const ranked = items
    .map((item) => ({ item, rank: rankSearchItem(keyword, item) }))
    .filter((entry) => entry.rank > 0)
    .sort((a, b) => b.rank - a.rank || a.item.title.localeCompare(b.item.title))
    .slice(0, max)
    .map((entry) => entry.item);

  return ranked;
}

function routeToSearchItem(route: RouteMeta): CommandSearchItem {
  return {
    id: `route:${route.route}`,
    kind: "go-to",
    title: `${moduleTitle(route.module)} · ${route.label}`,
    subtitle: `Go to · ${route.breadcrumbLabel}`,
    keywords: route.searchKeywords,
    targetRoute: route.route,
    roleGuard: route.roleGuards,
  };
}

function rankSearchItem(query: string, item: CommandSearchItem): number {
  const haystack = [item.title, item.subtitle, ...item.keywords]
    .map((value) => value.toLowerCase())
    .join(" ");
  if (!haystack.includes(query)) {
    return 0;
  }

  const words = haystack.split(/[\s/._-]+/).filter(Boolean);
  const exactPrefix = item.title.toLowerCase().startsWith(query) || item.keywords.some((value) => value.toLowerCase().startsWith(query));
  if (exactPrefix) {
    return 400 + kindPriority(item.kind);
  }

  const wordStart = words.some((word) => word.startsWith(query));
  if (wordStart) {
    return 300 + kindPriority(item.kind);
  }

  return 200 + kindPriority(item.kind);
}

function kindPriority(kind: CommandSearchKind): number {
  if (kind === "go-to") {
    return 30;
  }
  if (kind === "run") {
    return 20;
  }
  return 10;
}
