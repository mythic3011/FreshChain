package com.freshchain.requests.repository;

import com.freshchain.bean.BorrowRequestBean;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface BorrowRequestRepository {
    boolean create(BorrowRequestBean request);
    boolean edit(BorrowRequestBean request);
    List<BorrowRequestBean> list(String shopId);
    boolean cancel(String requestId, String shopId);
    boolean createBorrowRequest(BorrowRequestBean borrowRequestBean);
    boolean checkBorrowIdExists(String requestId) throws SQLException, IOException;
    boolean processBorrowRequest(String requestId, String shopId, boolean approve);
    boolean cancelBorrowRequest(String requestId, String shopId);
    List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId);
    List<BorrowRequestBean> getAllBorrowRequests();
}
