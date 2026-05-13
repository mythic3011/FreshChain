package com.freshchain.requests.repository;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.db.StockDB;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcBorrowRequestRepository implements BorrowRequestRepository {
    private final StockDB stockDb;

    public JdbcBorrowRequestRepository(StockDB stockDb) {
        this.stockDb = stockDb;
    }

    @Override
    public boolean createBorrowRequest(BorrowRequestBean borrowRequestBean) {
        return stockDb.createBorrowRequest(borrowRequestBean);
    }

    @Override
    public boolean checkBorrowIdExists(String requestId) throws SQLException, IOException {
        return stockDb.checkBorrowIdExists(requestId);
    }

    @Override
    public boolean processBorrowRequest(String requestId, String shopId, boolean approve) {
        return stockDb.processBorrowRequest(requestId, shopId, approve);
    }

    @Override
    public List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId) {
        return new ArrayList<>(stockDb.getBorrowRequestsByShopId(shopId));
    }
}
