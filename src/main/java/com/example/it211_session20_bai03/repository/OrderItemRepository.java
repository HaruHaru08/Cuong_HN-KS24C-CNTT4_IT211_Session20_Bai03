package com.example.it211_session20_bai03.repository;

import com.example.it211_session20_bai03.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
