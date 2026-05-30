package com.example.kafka.producer;

import com.example.kafka.consumer.OrderConsumer;
import com.example.kafka.model.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProducer orderProducer;
    private final OrderConsumer orderConsumer;

    // POST /api/orders — publish a new order
    @PostMapping
    public ResponseEntity<Order> publishOrder(@RequestBody Order order) {
        if (order.getOrderId() == null || order.getOrderId().isBlank()) {
            order.setOrderId(UUID.randomUUID().toString());
        }
        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }

        orderProducer.sendOrder(order);
        return ResponseEntity.accepted().body(order);
    }

    // POST /api/orders/bulk — publish multiple orders at once
    @PostMapping("/bulk")
    public ResponseEntity<String> publishBulkOrders(@RequestParam(defaultValue = "5") int count) {
        String[] products = {"Laptop", "Phone", "Tablet", "Monitor", "Keyboard"};
        for (int i = 0; i < count; i++) {
            Order order = Order.builder()
                    .orderId(UUID.randomUUID().toString())
                    .productName(products[i % products.length])
                    .quantity(i + 1)
                    .price(100.0 * (i + 1))
                    .status("PENDING")
                    .createdAt(LocalDateTime.now())
                    .build();
            orderProducer.sendOrder(order);
        }
        return ResponseEntity.accepted().body("Published " + count + " orders to Kafka");
    }

    // GET /api/orders/received — view consumed orders
    @GetMapping("/received")
    public ResponseEntity<List<Order>> getReceivedOrders() {
        return ResponseEntity.ok(orderConsumer.getReceivedOrders());
    }
}
