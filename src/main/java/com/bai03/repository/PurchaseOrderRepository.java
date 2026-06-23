package com.bai03.repository;

import com.bai03.entity.AppUser;
import com.bai03.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product"})
    List<PurchaseOrder> findAllByUser(AppUser user);
}
