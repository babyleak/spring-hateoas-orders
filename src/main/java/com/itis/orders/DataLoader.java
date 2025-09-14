package com.itis.orders;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner init(OrderRepository repo) {
        return args -> {
            Order o1 = new Order(null,
                    List.of(new OrderItem("BK-001", 1, new BigDecimal("19.99"))),
                    new BigDecimal("19.99"),
                    "USD",
                    "cust-100",
                    "Istanbul, TR",
                    Instant.now(),
                    OrderStatus.NEW
            );
            repo.save(o1);

            Order o2 = new Order(null,
                    List.of(new OrderItem("FD-201", 2, new BigDecimal("5.50"))),
                    new BigDecimal("11.00"),
                    "USD",
                    "cust-101",
                    "Kazan, RU",
                    Instant.now(),
                    OrderStatus.PAID
            );
            repo.save(o2);

            Order o3 = new Order(null,
                    List.of(new OrderItem("EL-777", 1, new BigDecimal("129.00"))),
                    new BigDecimal("129.00"),
                    "USD",
                    "cust-102",
                    "Ankara, TR",
                    Instant.now(),
                    OrderStatus.SHIPPED
            );
            repo.save(o3);
        };
    }
}
