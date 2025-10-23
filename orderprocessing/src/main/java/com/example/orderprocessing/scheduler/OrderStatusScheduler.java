package com.example.orderprocessing.scheduler;

import com.example.orderprocessing.model.OrderStatus;
import com.example.orderprocessing.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStatusScheduler {
    private final OrderService orderService;

    // run every 5 minutes
    @Scheduled(fixedRate = 120_000, initialDelay = 10_000)
    public void promotePendingOrders() {
        int updated = orderService.promotePendingToProcessing();
        if (updated > 0) {
            log.info("Scheduler promoted {} PENDING orders to PROCESSING.", updated);
        } else {
            log.debug("Scheduler found no PENDING orders to promote.");
        }
    }

    @Scheduled(fixedRate = 120_000, initialDelay = 70_000)
    public void promoteProcessingToShipped() {
        var orders = orderService.listOrders(OrderStatus.PROCESSING);
        for (var o : orders) orderService.updateStatus(o.getId(), OrderStatus.SHIPPED);
        if (!orders.isEmpty())
            log.info("Promoted {} PROCESSING orders to SHIPPED.", orders.size());
    }

    // SHIPPED → DELIVERED every 15 min
    @Scheduled(fixedRate = 120_000, initialDelay = 130_000)
    public void promoteShippedToDelivered() {
        var orders = orderService.listOrders(OrderStatus.SHIPPED);
        for (var o : orders) orderService.updateStatus(o.getId(), OrderStatus.DELIVERED);
        if (!orders.isEmpty())
            log.info("Promoted {} SHIPPED orders to DELIVERED.", orders.size());
    }

}
