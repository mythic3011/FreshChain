import { requireModulePayload } from "@shared/apiContracts";
import { API_PATH } from "@shared/apiPaths";
import { jsonRequest, requestJson } from "@shared/http";

export type ModuleStatusResponse = {
  module: string;
  status: string;
  data: AdminData;
};

export type CountryItem = {
  countryId: string;
  countryName: string;
};

export type CityItem = {
  cityId: string;
  cityName: string;
  countryId: string;
};

export type ShopItem = {
  shopId: string;
  shopName: string;
  cityId: string;
};

export type WarehouseItem = {
  warehouseId: string;
  warehouseName: string;
  countryId: string;
  cityId: string;
  central: boolean;
};

export type FruitItem = {
  fruitId: string;
  fruitName: string;
  sourceCityId: string;
};

export type AdminData = {
  countries: CountryItem[];
  cities: CityItem[];
  shops: ShopItem[];
  warehouses: WarehouseItem[];
  fruits: FruitItem[];
  users: UserItem[];
};

export type UserItem = {
  userId: string;
  username: string;
  role: string;
  storeId: string;
  warehouseId: string;
  shopName: string;
  warehouseName: string;
  cityName: string;
  countryName: string;
};

export type AdminManagementActionRequest = {
  entity: "country" | "city" | "shop" | "warehouse" | "fruit" | "user";
  action: "create" | "update" | "delete";
  countryId?: string;
  countryName?: string;
  cityId?: string;
  cityName?: string;
  shopId?: string;
  shopName?: string;
  warehouseId?: string;
  warehouseName?: string;
  fruitId?: string;
  fruitName?: string;
  sourceCityId?: string;
  central?: boolean;
  userId?: string;
  username?: string;
  password?: string;
  role?: string;
  storeId?: string;
};

export async function getAdminStatus(): Promise<ModuleStatusResponse> {
  const response = await requestJson<unknown>(API_PATH.admin, {
    method: "GET",
    credentials: "same-origin",
  });
  return requireModulePayload<AdminData>(response, "admin");
}

export async function mutateAdminEntity(payload: AdminManagementActionRequest): Promise<ModuleStatusResponse> {
  const session = await requestJson<{ csrfToken?: string }>(API_PATH.authSession, {
    method: "GET",
    credentials: "same-origin",
  });
  const response = await requestJson<unknown>(API_PATH.admin, {
    method: "POST",
    credentials: "same-origin",
    ...jsonRequest(payload, { csrfToken: session.csrfToken ?? "" }),
  });
  return requireModulePayload<AdminData>(response, "admin");
}
