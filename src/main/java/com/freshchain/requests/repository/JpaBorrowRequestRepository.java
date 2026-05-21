package com.freshchain.requests.repository;

import com.freshchain.bean.BorrowRequestBean;
import com.freshchain.requests.persistence.BorrowRequestEntity;
import com.freshchain.shared.persistence.AbstractJpaRepositorySupport;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public final class JpaBorrowRequestRepository extends AbstractJpaRepositorySupport implements BorrowRequestRepository {

    @Override
    public boolean create(BorrowRequestBean request) {
        return createBorrowRequest(request);
    }

    @Override
    public boolean edit(BorrowRequestBean request) {
        if (request == null || request.getRequestId() == null || request.getToShopId() == null || request.getStatus() == null) {
            return false;
        }
        boolean approve = "Approved".equalsIgnoreCase(request.getStatus());
        boolean reject = "Rejected".equalsIgnoreCase(request.getStatus());
        if (!approve && !reject) {
            return false;
        }
        return processBorrowRequest(request.getRequestId(), request.getToShopId(), approve);
    }

    @Override
    public List<BorrowRequestBean> list(String shopId) {
        return getBorrowRequestsByShopId(shopId);
    }

    @Override
    public boolean cancel(String requestId, String shopId) {
        return cancelBorrowRequest(requestId, shopId);
    }

    @Override
    public boolean createBorrowRequest(BorrowRequestBean borrowRequestBean) {
        try {
            return inTx(em -> {
                BorrowRequestEntity entity = toEntity(borrowRequestBean);
                if (entity.getStatus() == null || entity.getStatus().isBlank()) {
                    entity.setStatus("Pending");
                }
                em.persist(entity);
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean checkBorrowIdExists(String requestId) throws SQLException, IOException {
        return inReadOnly(em -> em.find(BorrowRequestEntity.class, requestId) != null);
    }

    @Override
    public boolean processBorrowRequest(String requestId, String shopId, boolean approve) {
        try {
            return inTx(em -> {
                BorrowRequestEntity entity = em.find(BorrowRequestEntity.class, requestId);
                if (entity == null) {
                    return false;
                }
                if (!shopId.equals(entity.getToShopId())) {
                    return false;
                }
                entity.setStatus(approve ? "Approved" : "Rejected");
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean cancelBorrowRequest(String requestId, String shopId) {
        try {
            return inTx(em -> {
                BorrowRequestEntity entity = em.find(BorrowRequestEntity.class, requestId);
                if (entity == null) {
                    return false;
                }
                boolean canCancel = shopId.equals(entity.getFromShopId()) || shopId.equals(entity.getToShopId());
                if (!canCancel) {
                    return false;
                }
                entity.setStatus("Cancelled");
                return true;
            });
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId) {
        return inReadOnly(em -> em.createQuery(
                        "select b from BorrowRequestEntity b where b.fromShopId = :shopId or b.toShopId = :shopId order by b.createdAt desc",
                        BorrowRequestEntity.class)
                .setParameter("shopId", shopId)
                .getResultList()
                .stream()
                .map(JpaBorrowRequestRepository::toBean)
                .toList());
    }

    @Override
    public List<BorrowRequestBean> getAllBorrowRequests() {
        return inReadOnly(em -> em.createQuery(
                        "select b from BorrowRequestEntity b order by b.createdAt desc",
                        BorrowRequestEntity.class)
                .getResultList()
                .stream()
                .map(JpaBorrowRequestRepository::toBean)
                .toList());
    }

    private static BorrowRequestEntity toEntity(BorrowRequestBean bean) {
        BorrowRequestEntity entity = new BorrowRequestEntity();
        entity.setRequestId(bean.getRequestId());
        entity.setFromShopId(bean.getFromShopId());
        entity.setToShopId(bean.getToShopId());
        entity.setFruitId(bean.getFruitId());
        entity.setQuantity(bean.getQuantity());
        entity.setStatus(bean.getStatus());
        entity.setCreatedAt(bean.getCreatedAt());
        return entity;
    }

    private static BorrowRequestBean toBean(BorrowRequestEntity entity) {
        BorrowRequestBean bean = new BorrowRequestBean();
        bean.setRequestId(entity.getRequestId());
        bean.setFromShopId(entity.getFromShopId());
        bean.setToShopId(entity.getToShopId());
        bean.setFruitId(entity.getFruitId());
        bean.setQuantity(entity.getQuantity());
        bean.setStatus(entity.getStatus());
        bean.setCreatedAt(entity.getCreatedAt());
        return bean;
    }
}
