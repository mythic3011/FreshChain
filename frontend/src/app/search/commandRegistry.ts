import type { CommandIntent } from "@app/intent/CommandIntentStore";
import {
  findRouteByModuleSection,
  isAppRole,
  type AppRole,
  type ModuleKey,
  type ModuleRoutePath,
} from "@shared/routing";

type CommandActionTemplate = {
  id: string;
  module: ModuleKey;
  section: string;
  title: string;
  keywords: ReadonlyArray<string>;
  roleGuard: ReadonlyArray<AppRole>;
  intentPayload: CommandIntent;
};

export type CommandActionItem = {
  id: string;
  title: string;
  subtitle: string;
  keywords: ReadonlyArray<string>;
  targetRoute: ModuleRoutePath;
  roleGuard: ReadonlyArray<AppRole>;
  intentPayload: CommandIntent;
};

const ACTION_TEMPLATES: ReadonlyArray<CommandActionTemplate> = [
  {
    id: "action:create-country",
    module: "admin",
    section: "catalog/countries",
    title: "Create country",
    keywords: ["country", "catalog", "create", "admin"],
    roleGuard: ["Admin"],
    intentPayload: {
      type: "open-inline-action",
      module: "admin",
      section: "catalog/countries",
      action: "create-country",
    },
  },
  {
    id: "action:create-city",
    module: "admin",
    section: "catalog/cities",
    title: "Create city",
    keywords: ["city", "catalog", "create", "admin"],
    roleGuard: ["Admin"],
    intentPayload: {
      type: "open-inline-action",
      module: "admin",
      section: "catalog/cities",
      action: "create-city",
    },
  },
  {
    id: "action:adjust-stock",
    module: "inventory",
    section: "adjustments",
    title: "Adjust stock",
    keywords: ["stock", "adjust", "inventory", "update"],
    roleGuard: ["StoreStaff"],
    intentPayload: {
      type: "open-inline-action",
      module: "inventory",
      section: "adjustments",
      action: "adjust-stock",
    },
  },
  {
    id: "action:start-delivery",
    module: "delivery",
    section: "start",
    title: "Start delivery",
    keywords: ["delivery", "start", "borrow", "reserve"],
    roleGuard: ["WarehouseStaff"],
    intentPayload: {
      type: "open-inline-action",
      module: "delivery",
      section: "start",
      action: "start-delivery",
    },
  },
  {
    id: "action:finish-delivery",
    module: "delivery",
    section: "finish",
    title: "Finish delivery",
    keywords: ["delivery", "finish", "complete"],
    roleGuard: ["WarehouseStaff"],
    intentPayload: {
      type: "open-inline-action",
      module: "delivery",
      section: "finish",
      action: "finish-delivery",
    },
  },
  {
    id: "action:approve-borrow",
    module: "requests",
    section: "inbox",
    title: "Approve borrow request",
    keywords: ["request", "borrow", "approve", "inbox"],
    roleGuard: ["StoreStaff"],
    intentPayload: {
      type: "open-inline-action",
      module: "requests",
      section: "inbox",
      action: "approve-borrow",
    },
  },
  {
    id: "action:create-borrow",
    module: "requests",
    section: "create",
    title: "Create borrow request",
    keywords: ["request", "borrow", "create", "outbound"],
    roleGuard: ["StoreStaff"],
    intentPayload: {
      type: "open-inline-action",
      module: "requests",
      section: "create",
      action: "create-borrow",
    },
  },
  {
    id: "action:open-forecast",
    module: "reporting",
    section: "forecast",
    title: "Open forecast",
    keywords: ["reporting", "forecast", "insight", "risk"],
    roleGuard: ["Admin", "StoreStaff", "WarehouseStaff"],
    intentPayload: {
      type: "open-insight",
      module: "reporting",
      section: "forecast",
      action: "open-forecast",
    },
  },
];

export function buildCommandActionItems(role: string): ReadonlyArray<CommandActionItem> {
  if (!isAppRole(role)) {
    return [];
  }

  return ACTION_TEMPLATES
    .filter((template) => template.roleGuard.includes(role))
    .flatMap((template) => {
      const route = findRouteByModuleSection(template.module, template.section);
      if (!route) {
        return [];
      }
      return [{
        id: template.id,
        title: template.title,
        subtitle: `Run · ${route.breadcrumbLabel}`,
        keywords: template.keywords,
        targetRoute: route.route,
        roleGuard: template.roleGuard,
        intentPayload: template.intentPayload,
      }];
    });
}
