package com.agrolink.order.repository;

import com.agrolink.order.entity.OrderRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRequestRepository extends JpaRepository<OrderRequest, Long> {
    List<OrderRequest> findAllByFarmer_IdOrderByCreatedAtDesc(Long farmerId);
    List<OrderRequest> findAllByProvider_IdOrderByCreatedAtDesc(Long providerId);
}
