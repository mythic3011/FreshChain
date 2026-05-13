package com.freshchain.shared.web;

public final class DomainTypes {
    private DomainTypes() {
    }

    public static final class Delivery {
        public static final String BORROW = "borrow";
        public static final String RESERVE = "reserve";

        private Delivery() {
        }
    }

    public static final class FlowStep {
        public static final String CITY = "city";
        public static final String CITY_DETAILS = "cityDetails";
        public static final String COUNTRY = "country";
        public static final String LOCATION = "location";

        private FlowStep() {
        }
    }

    public static final class Location {
        public static final String SHOP = "Shop";
        public static final String WAREHOUSE = "Warehouse";

        private Location() {
        }
    }

    public static final class Role {
        public static final String ADMIN = "Admin";
        public static final String STORE_STAFF = "StoreStaff";
        public static final String WAREHOUSE_STAFF = "WarehouseStaff";

        private Role() {
        }
    }
}
