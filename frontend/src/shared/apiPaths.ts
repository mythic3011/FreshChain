export const API_PATH = {
  authProviders: "/api/v1/auth/providers",
  authLogin: "/api/v1/auth/login",
  authSession: "/api/v1/auth/session",
  authLogout: "/api/v1/auth/logout",
  admin: "/api/v1/admin",
  inventory: "/api/v1/inventory",
  delivery: "/api/v1/delivery",
  requests: "/api/v1/requests",
  reporting: "/api/v1/reporting",
  reportingQuery: "/api/v1/reporting/query",
  reportingExport: "/api/v1/reporting/export",
} as const;

export const DEV_ONLY_API_PATH = {
  openApi: "/api/docs/openapi.json",
} as const;

export const BACKEND_ONLY_API_PATH = {
  me: "/api/v1/me",
} as const;
