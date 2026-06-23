package com.bai03.config;

import com.bai03.entity.*;
import com.bai03.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Data already seeded
        }

        // 1. Seed User
        AppUser user = AppUser.builder()
                .username("testuser")
                .password(passwordEncoder.encode("password123"))
                .email("testuser@example.com")
                .build();
        userRepository.save(user);

        // 2. Seed Products
        Product laptop = Product.builder().name("Laptop").price(1000.0).build();
        Product mouse = Product.builder().name("Mouse").price(50.0).build();
        Product keyboard = Product.builder().name("Keyboard").price(100.0).build();

        productRepository.saveAll(Arrays.asList(laptop, mouse, keyboard));

        // 3. Seed PurchaseOrders and OrderItems
        
        // Order 1 (COMPLETED)
        PurchaseOrder order1 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now().minusDays(3))
                .status(OrderStatus.COMPLETED)
                .user(user)
                .build();
        
        OrderItem item1_1 = OrderItem.builder()
                .order(order1)
                .product(laptop)
                .quantity(1)
                .unitPrice(1000.0)
                .build();
        
        OrderItem item1_2 = OrderItem.builder()
                .order(order1)
                .product(mouse)
                .quantity(2)
                .unitPrice(50.0)
                .build();
        
        order1.setOrderItems(Arrays.asList(item1_1, item1_2));
        orderRepository.save(order1);

        // Order 2 (COMPLETED)
        PurchaseOrder order2 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now().minusDays(2))
                .status(OrderStatus.COMPLETED)
                .user(user)
                .build();
        
        OrderItem item2_1 = OrderItem.builder()
                .order(order2)
                .product(mouse)
                .quantity(1)
                .unitPrice(50.0)
                .build();
        
        OrderItem item2_2 = OrderItem.builder()
                .order(order2)
                .product(keyboard)
                .quantity(1)
                .unitPrice(100.0)
                .build();
        
        order2.setOrderItems(Arrays.asList(item2_1, item2_2));
        orderRepository.save(order2);

        // Order 3 (PENDING)
        PurchaseOrder order3 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now().minusDays(1))
                .status(OrderStatus.PENDING)
                .user(user)
                .build();
        
        OrderItem item3_1 = OrderItem.builder()
                .order(order3)
                .product(laptop)
                .quantity(1)
                .unitPrice(1000.0)
                .build();
        
        order3.setOrderItems(Collections.singletonList(item3_1));
        orderRepository.save(order3);

        // Order 4 (CANCELED)
        PurchaseOrder order4 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.CANCELED)
                .user(user)
                .build();
        
        OrderItem item4_1 = OrderItem.builder()
                .order(order4)
                .product(keyboard)
                .quantity(2)
                .unitPrice(100.0)
                .build();
        
        order4.setOrderItems(Collections.singletonList(item4_1));
        orderRepository.save(order4);
    }
}
