package com.example.it211_session20_bai03.service;

import com.example.it211_session20_bai03.dto.OrderSummaryDTO;
import com.example.it211_session20_bai03.entity.PurchaseOrder;
import com.example.it211_session20_bai03.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public OrderSummaryDTO getMySummary(Long userId) {
        List<PurchaseOrder> orders = purchaseOrderRepository.findByUserIdWithItems(userId);

        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == PurchaseOrder.OrderStatus.COMPLETED)
                .collect(Collectors.toList());

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
