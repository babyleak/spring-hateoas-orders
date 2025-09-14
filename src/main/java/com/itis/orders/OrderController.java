package com.itis.orders;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping(value="/api/orders", produces = MediaTypes.HAL_JSON_VALUE)
public class OrderController {

    private final OrderRepository repo;
    private final OrderModelAssembler assembler;

    public OrderController(OrderRepository repo, OrderModelAssembler assembler) {
        this.repo = repo;
        this.assembler = assembler;
    }

    @GetMapping
    public CollectionModel<EntityModel<Order>> getAll(@RequestParam(required = false) OrderStatus status) {
        List<Order> list = status == null ? repo.findAll() : repo.findByStatus(status);
        List<EntityModel<Order>> models = list.stream().map(assembler::toModel).collect(Collectors.toList());
        return CollectionModel.of(models,
                linkTo(methodOn(OrderController.class).getAll(status)).withSelfRel(),
                linkTo(methodOn(OrderController.class).create(new Order())).withRel("create"));
    }

    @GetMapping("/{id}")
    public EntityModel<Order> getOne(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        return assembler.toModel(order);
    }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> create(@RequestBody Order body) {
        // compute total if missing
        if (body.getItems() == null || body.getItems().isEmpty()) {
            // allow empty to keep demo simple; real app: validate
        }
        if (body.getTotal() == null && body.getItems() != null) {
            BigDecimal sum = body.getItems().stream()
                    .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQty())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            body.setTotal(sum);
        }
        if (body.getCurrency() == null) body.setCurrency("USD");
        body.setStatus(OrderStatus.NEW);
        body.setCreatedAt(Instant.now());

        Order saved = repo.save(new Order(null, body.getItems(), body.getTotal(), body.getCurrency(),
                body.getCustomerId(), body.getShippingAddress(), body.getCreatedAt(), body.getStatus()));

        EntityModel<Order> model = assembler.toModel(saved);
        URI location = URI.create(model.getRequiredLink(IanaLinkRelations.SELF).getHref());
        return ResponseEntity.created(location).body(model);
    }

    @PatchMapping("/{id}/pay")
    public EntityModel<Order> pay(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.NEW) throw new OrderStateException(id, OrderStatus.NEW, "pay", order.getStatus());
        order.setStatus(OrderStatus.PAID);
        repo.save(order);
        return assembler.toModel(order);
    }

    @PatchMapping("/{id}/cancel")
    public EntityModel<Order> cancel(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.NEW && order.getStatus() != OrderStatus.PAID)
            throw new OrderStateException(id, null, "cancel", order.getStatus());
        order.setStatus(OrderStatus.CANCELED);
        repo.save(order);
        return assembler.toModel(order);
    }

    @PatchMapping("/{id}/pack")
    public EntityModel<Order> pack(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.PAID) throw new OrderStateException(id, OrderStatus.PAID, "pack", order.getStatus());
        order.setStatus(OrderStatus.PACKED);
        repo.save(order);
        return assembler.toModel(order);
    }

    @PatchMapping("/{id}/ship")
    public EntityModel<Order> ship(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.PACKED) throw new OrderStateException(id, OrderStatus.PACKED, "ship", order.getStatus());
        order.setStatus(OrderStatus.SHIPPED);
        repo.save(order);
        return assembler.toModel(order);
    }

    @PatchMapping("/{id}/deliver")
    public EntityModel<Order> deliver(@PathVariable Long id) {
        Order order = repo.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (order.getStatus() != OrderStatus.SHIPPED) throw new OrderStateException(id, OrderStatus.SHIPPED, "deliver", order.getStatus());
        order.setStatus(OrderStatus.DELIVERED);
        repo.save(order);
        return assembler.toModel(order);
    }
}
