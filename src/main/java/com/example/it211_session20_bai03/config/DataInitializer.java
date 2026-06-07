package com.example.it211_session20_bai03.config;

import com.example.it211_session20_bai03.entity.*;
import com.example.it211_session20_bai03.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (appUserRepository.count() > 0) return;

        AppUser user = new AppUser(null, "john_doe", passwordEncoder.encode("password123"), "john@example.com");
        user = appUserRepository.save(user);

        AppUser user2 = new AppUser(null, "jane_doe", passwordEncoder.encode("password456"), "jane@example.com");
        user2 = appUserRepository.save(user2);

        Product laptop = productRepository.save(new Product(null, "Laptop", 1500.0));
        Product mouse = productRepository.save(new Product(null, "Mouse", 25.0));
        Product keyboard = productRepository.save(new Product(null, "Keyboard", 75.0));
        Product monitor = productRepository.save(new Product(null, "Monitor", 300.0));
        Product headphone = productRepository.save(new Product(null, "Headphone", 100.0));

        PurchaseOrder order1 = new PurchaseOrder();
        order1.setOrderDate(LocalDate.of(2025, 1, 15));
        order1.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
        order1.setUser(user);
        purchaseOrderRepository.save(order1);

        OrderItem item1 = new OrderItem(null, order1, laptop, 1, 1500.0);
        OrderItem item2 = new OrderItem(null, order1, mouse, 2, 25.0);
        order1.setItems(List.of(item1, item2));
        purchaseOrderRepository.save(order1);

        PurchaseOrder order2 = new PurchaseOrder();
        order2.setOrderDate(LocalDate.of(2025, 2, 20));
        order2.setStatus(PurchaseOrder.OrderStatus.COMPLETED);
        order2.setUser(user);
        purchaseOrderRepository.save(order2);

        OrderItem item3 = new OrderItem(null, order2, keyboard, 1, 75.0);
        OrderItem item4 = new OrderItem(null, order2, monitor, 1, 300.0);
        order2.setItems(List.of(item3, item4));
        purchaseOrderRepository.save(order2);

        PurchaseOrder order3 = new PurchaseOrder();
        order3.setOrderDate(LocalDate.of(2025, 3, 10));
        order3.setStatus(PurchaseOrder.OrderStatus.PENDING);
        order3.setUser(user);
        purchaseOrderRepository.save(order3);

        OrderItem item5 = new OrderItem(null, order3, headphone, 1, 100.0);
        order3.setItems(List.of(item5));
        purchaseOrderRepository.save(order3);

        PurchaseOrder order4 = new PurchaseOrder();
        order4.setOrderDate(LocalDate.of(2025, 4, 5));
        order4.setStatus(PurchaseOrder.OrderStatus.CANCELED);
        order4.setUser(user);
        purchaseOrderRepository.save(order4);

        OrderItem item6 = new OrderItem(null, order4, laptop, 1, 1500.0);
        order4.setItems(List.of(item6));
        purchaseOrderRepository.save(order4);
    }
}
