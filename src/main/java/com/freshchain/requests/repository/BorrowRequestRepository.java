package com.freshchain.requests.repository;

import com.freshchain.bean.BorrowRequestBean;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface BorrowRequestRepository {
    boolean createBorrowRequest(BorrowRequestBean borrowRequestBean);
    boolean checkBorrowIdExists(String requestId) throws SQLException, IOException;
    boolean processBorrowRequest(String requestId, String shopId, boolean approve);
    List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId);
}
