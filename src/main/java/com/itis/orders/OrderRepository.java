package com.itis.orders;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class OrderRepository {
    private final Map<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Order> findByStatus(OrderStatus status) {
        return store.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(seq.incrementAndGet());
        }
        store.put(order.getId(), order);
        return order;
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public boolean existsById(Long id) { return store.containsKey(id); }
}
