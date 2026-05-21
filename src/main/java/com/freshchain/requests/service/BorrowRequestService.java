package com.freshchain.requests.service;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.requests.repository.BorrowRequestRepository;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BorrowRequestService {
    private final BorrowRequestRepository repository;

    public BorrowRequestService(BorrowRequestRepository repository) {
        this.repository = repository;
    }

    public boolean createBorrowRequest(String fromShopId, String toShopId, String fruitId, int quantity) throws SQLException, IOException {
        String requestId = generateUniqueBorrowId();
        BorrowRequestBean requestBean = new BorrowRequestBean();
        requestBean.setRequestId(requestId);
        requestBean.setFromShopId(fromShopId);
        requestBean.setToShopId(toShopId);
        requestBean.setFruitId(fruitId);
        requestBean.setQuantity(quantity);
        return repository.createBorrowRequest(requestBean);
    }

    public boolean processBorrowRequest(String requestId, String shopId, boolean approve) {
        return repository.processBorrowRequest(requestId, shopId, approve);
    }

    public boolean cancelBorrowRequest(String requestId, String shopId) {
        return repository.cancelBorrowRequest(requestId, shopId);
    }

    public BorrowRequestView getBorrowRequestsForShop(String shopId) {
        List<BorrowRequestBean> requests = repository.getBorrowRequestsByShopId(shopId);
        List<BorrowRequestBean> sent = new ArrayList<>();
        List<BorrowRequestBean> received = new ArrayList<>();
        for (BorrowRequestBean request : requests) {
            if (shopId.equals(request.getFromShopId())) {
                sent.add(request);
            } else {
                received.add(request);
            }
        }
        return new BorrowRequestView(sent, received);
    }

    public List<BorrowRequestBean> getAllBorrowRequests() {
        return repository.getAllBorrowRequests();
    }

    private String generateUniqueBorrowId() throws SQLException, IOException {
        String id;
        int attempts = 0;
        do {
            UUID uuid = UUID.randomUUID();
            int number = Math.abs(uuid.hashCode()) % 10000;
            id = String.format("B%04d", number);
            attempts++;
            if (attempts > 10000) {
                throw new IllegalStateException("Unable to generate unique borrow ID after 10000 attempts");
            }
        } while (repository.checkBorrowIdExists(id));
        return id;
    }

    public record BorrowRequestView(List<BorrowRequestBean> sent, List<BorrowRequestBean> received) {
    }
}
