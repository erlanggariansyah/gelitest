package com.geli.test.adapter.web.controller;

import com.geli.test.adapter.web.dto.request.ItemRequest;
import com.geli.test.adapter.web.dto.request.SellRequest;
import com.geli.test.adapter.web.dto.response.ItemResponse;
import com.geli.test.adapter.web.mapper.CreateItemCommandMapper;
import com.geli.test.adapter.web.mapper.ItemResponseMapper;
import com.geli.test.adapter.web.mapper.SellItemCommandMapper;
import com.geli.test.application.usecase.item.CreateItemUseCase;
import com.geli.test.application.usecase.item.DeleteItemUseCase;
import com.geli.test.application.usecase.item.GetAllItemsUseCase;
import com.geli.test.application.usecase.item.GetItemUseCase;
import com.geli.test.application.usecase.item.SellItemUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/items")
public class ItemController {
    private final CreateItemUseCase createItemUseCase;
    private final GetItemUseCase getItemUseCase;
    private final GetAllItemsUseCase getAllItemsUseCase;
    private final DeleteItemUseCase deleteItemUseCase;
    private final SellItemUseCase sellItemUseCase;

    private final CreateItemCommandMapper createItemCommandMapper;
    private final ItemResponseMapper itemResponseMapper;
    private final SellItemCommandMapper sellItemCommandMapper;

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
        var command = createItemCommandMapper.fromItemRequest(request);
        String itemId = createItemUseCase.execute(command);
        
        var item = getItemUseCase.execute(itemId);
        var response = itemResponseMapper.toItemResponse(item);
        
        return ResponseEntity.created(URI.create("/api/items/" + itemId)).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItem(@PathVariable String id) {
        var item = getItemUseCase.execute(id);
        var response = itemResponseMapper.toItemResponse(item);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ItemResponse>> getAllItems() {
        var items = getAllItemsUseCase.execute();
        var responses = items
                .stream()
                .map(itemResponseMapper::toItemResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable String id) {
        deleteItemUseCase.execute(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sell")
    public ResponseEntity<Void> sellItem(@PathVariable String id, @Valid @RequestBody SellRequest request) {
        var command = sellItemCommandMapper.fromSellRequest(request);
        sellItemUseCase.execute(id, command);

        return ResponseEntity.ok().build();
    }
}
