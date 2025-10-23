package com.example.orderprocessing.dto;

import com.example.orderprocessing.model.OrderItem;
import com.example.orderprocessing.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@Builder
public class OrderResponse {

    private String id;
    private String customerId;
    private List<OrderItem> items;
    private OrderStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
