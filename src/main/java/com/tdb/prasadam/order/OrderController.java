package com.tdb.prasadam.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Orders")
class OrderController {

    private final OrderService service;

    OrderController(OrderService service) {
        this.service = service;
    }

    @ResponseStatus(HttpStatus.CREATED) // read by Swagger
    @PostMapping("/temples/{templeId}/orders")
    @Operation(
            summary = "Place an order",
            description = "The server calculates the total from current item prices. "
                    + "409 DAILY_LIMIT_EXCEEDED if any item would go over its daily limit; nothing is ordered then.")
    ResponseEntity<OrderResponse> place(@PathVariable long templeId, @Valid @RequestBody OrderRequest request) {
        OrderResponse order = service.place(templeId, request);
        return ResponseEntity.created(URI.create("/api/v1/orders/" + order.id()))
                .body(order);
    }

    @GetMapping("/temples/{templeId}/orders")
    @Operation(summary = "Search a temple's orders", description = "Newest first. All filters are optional.")
    OrderPage search(@PathVariable long templeId, @Valid @ParameterObject OrderSearch search) {
        return service.search(templeId, search);
    }

    @PostMapping("/orders/{orderId}/cancel")
    @Operation(
            summary = "Cancel an order",
            description = "Frees its daily limit. 409 ORDER_ALREADY_CANCELLED if it was cancelled before.")
    OrderResponse cancel(@PathVariable long orderId) {
        return service.cancel(orderId);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get an order by id")
    OrderResponse get(@PathVariable long orderId) {
        return service.get(orderId);
    }
}
