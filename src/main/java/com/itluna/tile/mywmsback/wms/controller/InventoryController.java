package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wms/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<InventoryItem>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        if (page < 0 || size <= 0) {
            return ApiResponse.error(1001, "Invalid pagination parameters");
        }
        List<InventoryItem> data = service.search(keyword, category, page, size, sort);
        long total = service.count(keyword, category);
        int totalPages = (int) ((total + size - 1) / size);
        PageInfo p = new PageInfo(page, size, total, totalPages);
        return ApiResponse.ok(data, p);
    }
}
