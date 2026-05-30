package com.example.kafka.consumer;

import com.example.kafka.model.Order;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class OrderConsumer {

    // In-memory store of received orders (use a DB in production)
    private final List<Order> receivedOrders = Collections.synchronizedList(new ArrayList<>());

    @KafkaListener(
            topics = "${kafka.topic.name}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "3"
    )
    public void consume(
            @Payload Order order,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received order | Topic: {} | Partition: {} | Offset: {} | Order: {}",
                topic, partition, offset, order);

        processOrder(order);
        receivedOrders.add(order);
    }

    private void processOrder(Order order) {
        // Simulate order processing logic
        log.info("Processing order | OrderId: {} | Product: {} | Qty: {} | Price: ${}",
                order.getOrderId(),
                order.getProductName(),
                order.getQuantity(),
                order.getPrice());
    }

    public List<Order> getReceivedOrders() {
        return Collections.unmodifiableList(receivedOrders);
    }
}
