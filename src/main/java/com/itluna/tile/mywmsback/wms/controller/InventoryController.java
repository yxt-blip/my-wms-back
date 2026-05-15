package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import com.itluna.tile.mywmsback.wms.repo.InventoryMapper;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/inventory")
public class InventoryController {

    private final InventoryService service;
    private final InventoryMapper mapper;

    public InventoryController(InventoryService service, InventoryMapper mapper) {
        this.service = service;
        this.mapper = mapper;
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

    @GetMapping("/{id}")
    public ApiResponse<InventoryItem> getById(@PathVariable Long id) {
        InventoryItem it = mapper.selectById(id);
        if (it == null) return ApiResponse.error(404, "not found");
        // 设置状态
        it.setStatus(it.getQuantity() <= 10 ? "低库存" : "正常");
        return ApiResponse.ok(it);
    }

    @PostMapping
    public ApiResponse<InventoryItem> create(@RequestBody InventoryItem req) {
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        // 更新缓存：先写 DB，再刷新低库存缓存
        service.refreshLowStockCache();
        return ApiResponse.ok(req);
    }

    @PutMapping("/{id}")
    public ApiResponse<InventoryItem> update(@PathVariable Long id, @RequestBody InventoryItem req) {
        InventoryItem exist = mapper.selectById(id);
        if (exist == null) return ApiResponse.error(404, "not found");
        req.setId(id);
        mapper.updateById(req);
        // 更新缓存
        service.refreshLowStockCache();
        InventoryItem updated = mapper.selectById(id);
        return ApiResponse.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        int r = mapper.deleteById(id);
        if (r <= 0) return ApiResponse.error(404, "not found");
        // 更新缓存
        service.refreshLowStockCache();
        return ApiResponse.ok(null);
    }
}
