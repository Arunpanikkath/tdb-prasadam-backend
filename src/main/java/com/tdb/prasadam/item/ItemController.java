package com.tdb.prasadam.item;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/temples/{templeId}/items")
@Tag(name = "Items")
class ItemController {

    private final ItemService service;

    ItemController(ItemService service) {
        this.service = service;
    }

    @ResponseStatus(HttpStatus.CREATED) // read by Swagger
    @PostMapping
    @Operation(summary = "Add a prasadam item to a temple")
    ResponseEntity<ItemResponse> create(@PathVariable long templeId, @Valid @RequestBody ItemRequest request) {
        ItemResponse item = service.create(templeId, request);
        return ResponseEntity.created(URI.create("/api/v1/temples/" + templeId + "/items/" + item.id()))
                .body(item);
    }

    @GetMapping
    @Operation(summary = "List a temple's items, active and inactive")
    List<ItemResponse> list(@PathVariable long templeId) {
        return service.list(templeId);
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "Get one item")
    ItemResponse get(@PathVariable long templeId, @PathVariable long itemId) {
        return service.get(templeId, itemId);
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Replace an item", description = "Existing orders keep the price they were placed at.")
    ItemResponse replace(
            @PathVariable long templeId, @PathVariable long itemId, @Valid @RequestBody ItemRequest request) {
        return service.replace(templeId, itemId, request);
    }
}
