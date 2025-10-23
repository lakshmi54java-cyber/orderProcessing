package com.example.orderprocessing.service;


import com.example.orderprocessing.dto.CreateOrderRequest;
import com.example.orderprocessing.model.Order;
import com.example.orderprocessing.model.OrderStatus;
import com.example.orderprocessing.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.orderprocessing.exception.BadRequestException;
import com.example.orderprocessing.exception.NotFoundException;


import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repo;


    public Order createOrder(CreateOrderRequest req) {
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new BadRequestException("Order must contain at least one item.");
        }
        Order order = Order.create(req.getCustomerId(), req.getItems());
        return repo.save(order);
    }


    public Order getOrder(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Order not found: " + id));
    }


    public List<Order> listOrders(OrderStatus status) {
        return status == null ? repo.findAll() : repo.findByStatus(status);
    }


    public Order updateStatus(String id, OrderStatus newStatus) {
        Order order = getOrder(id);
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot change status of delivered or cancelled order.");
        }
        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());
        return repo.save(order);
    }


    public void cancelOrder(String id) {
        Order order = getOrder(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BadRequestException("Only PENDING orders can be cancelled.");
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(Instant.now());
        repo.save(order);
    }


    public int promotePendingToProcessing() {
        List<Order> pending = repo.findByStatus(OrderStatus.PENDING);
        Instant now = Instant.now();
        for (Order o : pending) {
            o.setStatus(OrderStatus.PROCESSING);
            o.setUpdatedAt(now);
            repo.save(o);
        }
        return pending.size();
    }


}
