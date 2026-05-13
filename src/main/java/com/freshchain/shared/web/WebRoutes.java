package com.freshchain.shared.web;

public final class WebRoutes {
    private WebRoutes() {
    }

    public static final class Jsp {
        public static final String LOGIN = "/auth/login.jsp";
        public static final String STORE_STOCK = "/store/storeStock.jsp";
        public static final String WAREHOUSE_MAIN = "/warehouse/WarehouseStaffMain.jsp";
        public static final String DELIVERY_VIEW = "/delivery/ViewDeliveries.jsp";
        public static final String WAREHOUSE_DELIVERY = "/delivery/WarehouseDelivery.jsp";
        public static final String RESERVE_NEEDS = "/reports/reserveNeeds.jsp";
        public static final String CONSUMPTION_REPORT = "/reports/consumptionReport.jsp";
        public static final String RESERVATION_VIEW = "/requests/viewReservation.jsp";
        public static final String RESERVATION_CREATE = "/requests/createReservation.jsp";
        public static final String BORROW_REQUESTS_MANAGE = "/requests/manageBorrowRequests.jsp";
        public static final String ADD_CITY = "/admin/addCity.jsp";
        public static final String EDIT_CITY = "/admin/editCity.jsp";
        public static final String CITY_MANAGEMENT = "/admin/cityManagement.jsp";
        public static final String ADD_COUNTRY = "/admin/addCountry.jsp";
        public static final String EDIT_COUNTRY = "/admin/editCountry.jsp";
        public static final String COUNTRY_MANAGEMENT = "/admin/countryManagement.jsp";
        public static final String USER_MANAGEMENT = "/admin/userManagement.jsp";
        public static final String ADD_USER = "/admin/addUser.jsp";
        public static final String EDIT_USER = "/admin/editUser.jsp";
        public static final String ADMIN_FRUIT = "/admin/adminFruit.jsp";
        public static final String SHOP_MANAGEMENT = "/store/shopManagement.jsp";
        public static final String ADD_SHOP = "/store/addShop.jsp";
        public static final String EDIT_SHOP = "/store/editShop.jsp";
        public static final String VIEW_OTHER_SHOP_STOCKS = "/store/viewOtherShopStocks.jsp";
        public static final String WAREHOUSE_MANAGEMENT = "/warehouse/warehouseManagement.jsp";
        public static final String ADD_WAREHOUSE = "/warehouse/addWarehouse.jsp";
        public static final String EDIT_WAREHOUSE = "/warehouse/editWarehouse.jsp";
        public static final String FRUIT_LOCATION = "fruitLocation.jsp";

        private Jsp() {
        }
    }

    public static final class Endpoint {
        public static final String STOCK = "/stock";
        public static final String CITY = "/city";
        public static final String COUNTRY = "/country";
        public static final String USER = "/user";
        public static final String SHOP = "/shop";
        public static final String WAREHOUSE = "/warehouse";
        public static final String DELIVERY = "/Delivery";
        public static final String WAREHOUSE_DELIVERY = "/WarehouseDelivery";
        public static final String ADMIN_FRUIT = "/adminFruit";
        public static final String FRUIT_LOCATION = "/fruitLocation";
        public static final String CREATE_BORROW_REQUEST = "/createBorrowRequest";
        public static final String PROCESS_BORROW_REQUEST = "/processBorrowRequest";
        public static final String OTHER_SHOP_STOCKS = "/viewOtherShopStocks";
        public static final String VIEW_ALL_BORROW_REQUESTS = "/viewAllBorrowRequests";
        public static final String RESERVE = "/reserve";
        public static final String RESERVE_NEEDS = "/reserveNeeds";
        public static final String CONSUMPTION_REPORT = "/consumptionReport";
        public static final String LOGIN = "/login";

        private Endpoint() {
        }
    }
}
