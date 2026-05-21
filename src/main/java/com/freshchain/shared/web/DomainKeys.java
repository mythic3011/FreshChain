package com.freshchain.shared.web;

public final class DomainKeys {
    private static final String TEMPLATE_EDIT_KEY = "edit%s";
    private static final String TEMPLATE_EDIT_ID = "edit%sId";
    private static final String TEMPLATE_NEW_KEY = "new%s";
    private static final String TEMPLATE_NEW_ID = "new%sId";

    private DomainKeys() {
    }

    public static final class Session {
        public static final String EDIT_CITY_COUNTRY_ID = editKey("CityCountryId");
        public static final String EDIT_CITY_ID = editIdKey("City");
        public static final String EDIT_CITY_NAME = editKey("CityName");
        public static final String EDIT_USER_CITY_ID = editKey("UserCityId");
        public static final String EDIT_USER_COUNTRY_ID = editKey("UserCountryId");
        public static final String EDIT_USER_PASSWORD = editKey("UserPassword");
        public static final String EDIT_USER_ROLE = editKey("UserRole");
        public static final String EDIT_USER_USERNAME = editKey("UserUsername");
        public static final String NEW_CITY_COUNTRY_ID = newKey("CityCountryId");
        public static final String NEW_USER_CITY_ID = newKey("UserCityId");
        public static final String NEW_USER_COUNTRY_ID = newKey("UserCountryId");
        public static final String NEW_USER_PASSWORD = newKey("UserPassword");
        public static final String NEW_USER_ROLE = newKey("UserRole");
        public static final String NEW_USER_USERNAME = newKey("UserUsername");
        public static final String SHOP_ID = "shopId";
        public static final String USER = "user";

        private Session() {
        }
    }

    public static final class Param {
        public static final String ACTION = "action";
        public static final String CITY_ID = "cityId";
        public static final String CITY_NAME = "cityName";
        public static final String COUNTRY_ID = "countryId";
        public static final String COUNTRY_NAME = "countryName";
        public static final String FILTER_COUNTRY_ID = "filterCountryId";
        public static final String FILTER_TYPE = "filterType";
        public static final String FILTER_VALUE = "filterValue";
        public static final String FRUIT_ID = "fruitId";
        public static final String FRUIT_NAME = "fruitName";
        public static final String FROM_SHOP_ID = "fromShopId";
        public static final String TO_SHOP_ID = "toShopId";
        public static final String ID = "id";
        public static final String IS_CENTRAL = "isCentral";
        public static final String IS_EDIT = "isEdit";
        public static final String LOCATION_ID = "locationId";
        public static final String LOCATION_TYPE = "locationType";
        public static final String PASSWORD = "password";
        public static final String QUANTITY = "quantity";
        public static final String REFERENCE_ID = "referenceId";
        public static final String REQUEST_ID = "requestId";
        public static final String RESERVATION_ID = "reservationId";
        public static final String RESERVE_DATE = "reserveDate";
        public static final String ROLE = "role";
        public static final String SEARCH = "search";
        public static final String SEARCH_QUERY = "searchQuery";
        public static final String SEASON = "season";
        public static final String SHOP_ID = "shopId";
        public static final String SHOP_NAME = "shopName";
        public static final String SOURCE_CITY_ID = "sourceCityId";
        public static final String SOURCE_COUNTRY_ID = "sourceCountryId";
        public static final String STATUS = "status";
        public static final String STOCK_ID = "stockId";
        public static final String TYPE = "type";
        public static final String USERNAME = "username";
        public static final String WAREHOUSE_ID = "warehouseId";
        public static final String WAREHOUSE_NAME = "warehouseName";

        private Param() {
        }
    }

    public static final class Attr {
        public static final String AGGREGATED_NEEDS = "aggregatedNeeds";
        public static final String BORROW_REQUESTS = "borrowRequests";
        public static final String CITIES = "cities";
        public static final String CITIES_IN_COUNTRY = "citiesInCountry";
        public static final String CITY_COUNTRY_MAP = "cityCountryMap";
        public static final String CITY_ID = "cityId";
        public static final String CITY_MAP = "cityMap";
        public static final String CONSUMPTION_RECORDS = "consumptionRecords";
        public static final String COUNTRIES = "countries";
        public static final String COUNTRY_MAP = "countryMap";
        public static final String CURRENT_SHOP_ID = "currentShopId";
        public static final String EDIT_CITY = "editCity";
        public static final String EDIT_COUNTRY = "editCountry";
        public static final String EDIT_FRUIT = "editFruit";
        public static final String EDIT_SHOP = "editShop";
        public static final String EDIT_STOCK = "editStock";
        public static final String EDIT_WAREHOUSE = "editWarehouse";
        public static final String ERROR = "error";
        public static final String FILTER_COUNTRY_ID = "filterCountryId";
        public static final String FRUITS = "fruits";
        public static final String FRUIT_LOCATIONS = "fruitLocations";
        public static final String GROUPED_BY_SHOP = "groupedByShop";
        public static final String LOCATIONS = "locations";
        public static final String LOCATION_TYPE = "locationType";
        public static final String MESSAGE = "message";
        public static final String RECEIVED_REQUESTS = "receivedRequests";
        public static final String RESERVATIONS = "reservations";
        public static final String RESERVE_NEEDS = "reserveNeeds";
        public static final String ROLES = "roles";
        public static final String SELECTED_COUNTRY_ID = "selectedCountryId";
        public static final String SENT_REQUESTS = "sentRequests";
        public static final String SEASONAL_CONSUMPTION = "seasonalConsumption";
        public static final String SHOPS = "shops";
        public static final String SHOP_NAME = "shopName";
        public static final String SKU_FORECAST = "skuForecast";
        public static final String STEP = "step";
        public static final String STOCKS = "stocks";
        public static final String ALL_STOCK = "allStock";
        public static final String NEEDS_BY_COUNTRY = "needsByCountry";
        public static final String STOCK_BY_COUNTRY = "stockByCountry";
        public static final String STOCK_LIST = "stockList";
        public static final String TOTAL_FILTERED_FRUITS = "totalFilteredFruits";
        public static final String TOTAL_FRUITS = "totalFruits";
        public static final String TOTAL_ITEMS = "totalItems";
        public static final String TOTAL_SHOPS = "totalShops";
        public static final String USER = "user";
        public static final String USER_LIST = "userList";
        public static final String WAREHOUSES = "warehouses";
        public static final String WAREHOUSE_NAME = "warehouseName";
        public static final String API_REQUEST_ID = "apiRequestId";

        private Attr() {
        }
    }

    public static final class Action {
        public static final String ADD = "add";
        public static final String APPROVE = "approve";
        public static final String REJECT = "reject";
        public static final String CANCEL_BORROW = "cancel-borrow";
        public static final String CANCEL_RESERVATION = "cancel-reservation";
        public static final String AUTHENTICATE = "authenticate";
        public static final String CHECKIN = "checkin";
        public static final String CREATE = "create";
        public static final String CREATE_CITY = "createCity";
        public static final String CREATE_USER = "createUser";
        public static final String DEFAULT = "default";
        public static final String DELETE = "delete";
        public static final String DOWNLOAD_CSV = "downloadCsv";
        public static final String EDIT = "edit";
        public static final String FILTER = "filter";
        public static final String FINISH = "finish";
        public static final String LOGOUT = "logout";
        public static final String SELECT_CITY = "selectCity";
        public static final String SELECT_CITY_EDIT = "selectCity-edit";
        public static final String SELECT_COUNTRY = "selectCountry";
        public static final String SELECT_COUNTRY_EDIT = "selectCountry-edit";
        public static final String SELECT_ROLE = "selectRole";
        public static final String SELECT_ROLE_EDIT = "selectRole-edit";
        public static final String START = "start";
        public static final String UPDATE = "update";
        public static final String UPDATE_CITY = "updateCity";
        public static final String UPDATE_USER = "updateUser";
        public static final String VIEW = "view";

        private Action() {
        }
    }

    public static final class Query {
        public static final String DELIVERY = "delivery";
        public static final String FINISH = "finish";
        public static final String BORROW_REQUEST = "borrowRequest";
        public static final String SUCCESS = "success";
        public static final String FAIL = "fail";

        private Query() {
        }

        public static String resultValue(boolean success) {
            return success ? SUCCESS : FAIL;
        }
    }

    public static String editIdKey(String entityName) {
        return TEMPLATE_EDIT_ID.formatted(entityName);
    }

    public static String newIdKey(String entityName) {
        return TEMPLATE_NEW_ID.formatted(entityName);
    }

    public static String editKey(String token) {
        return TEMPLATE_EDIT_KEY.formatted(token);
    }

    public static String newKey(String token) {
        return TEMPLATE_NEW_KEY.formatted(token);
    }
}
