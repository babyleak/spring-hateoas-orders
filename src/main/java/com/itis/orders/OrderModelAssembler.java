package com.itis.orders;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.LinkRelation;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class OrderModelAssembler implements RepresentationModelAssembler<Order, EntityModel<Order>> {

    public static final LinkRelation ORDERS = LinkRelation.of("orders");
    public static final LinkRelation PAY = LinkRelation.of("pay");
    public static final LinkRelation CANCEL = LinkRelation.of("cancel");
    public static final LinkRelation PACK = LinkRelation.of("pack");
    public static final LinkRelation SHIP = LinkRelation.of("ship");
    public static final LinkRelation DELIVER = LinkRelation.of("deliver");

    @Override
    public EntityModel<Order> toModel(Order order) {
        EntityModel<Order> model = EntityModel.of(order,
                linkTo(methodOn(OrderController.class).getOne(order.getId())).withSelfRel(),
                linkTo(methodOn(OrderController.class).getAll(null)).withRel(ORDERS));

        switch (order.getStatus()) {
            case NEW -> {
                model.add(linkTo(methodOn(OrderController.class).pay(order.getId())).withRel(PAY));
                model.add(linkTo(methodOn(OrderController.class).cancel(order.getId())).withRel(CANCEL));
            }
            case PAID -> {
                model.add(linkTo(methodOn(OrderController.class).pack(order.getId())).withRel(PACK));
                model.add(linkTo(methodOn(OrderController.class).cancel(order.getId())).withRel(CANCEL));
            }
            case PACKED -> model.add(linkTo(methodOn(OrderController.class).ship(order.getId())).withRel(SHIP));
            case SHIPPED -> model.add(linkTo(methodOn(OrderController.class).deliver(order.getId())).withRel(DELIVER));
            default -> {}
        }
        return model;
    }
}
