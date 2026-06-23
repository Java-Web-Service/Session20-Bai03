package com.bai03.service;

import com.bai03.dto.OrderSummaryDTO;
import com.bai03.entity.AppUser;
import com.bai03.entity.OrderStatus;
import com.bai03.entity.PurchaseOrder;
import com.bai03.repository.AppUserRepository;
import com.bai03.repository.PurchaseOrderRepository;
import com.bai03.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    @Transactional(readOnly = true)
    public OrderSummaryDTO getMySummary() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalStateException("User not authenticated");
        }
        Long userId = principal.getId();

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<PurchaseOrder> orders = orderRepository.findAllByUser(user);

        double totalSpent = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct())
                .map(product -> product.getName())
                .distinct()
                .collect(Collectors.toList());

        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}
