package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.InboundOrder;
import com.itluna.tile.mywmsback.wms.repo.InboundOrderMapper;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/inbound-orders")
public class InboundOrderController {

    private final InboundOrderMapper mapper;
    private final InventoryService inventoryService;

    public InboundOrderController(InboundOrderMapper mapper, InventoryService inventoryService) {
        this.mapper = mapper;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResponse<List<InboundOrder>> list(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        List<InboundOrder> all = mapper.selectList(null);
        int from = Math.max(0, page * size);
        int to = Math.min(all.size(), from + size);
        List<InboundOrder> sub = from >= all.size() ? List.of() : all.subList(from, to);
        long total = all.size();
        PageInfo p = new PageInfo(page, size, total, (int) ((total + size - 1) / size));
        return ApiResponse.ok(sub, p);
    }

    @GetMapping("/{id}")
    public ApiResponse<InboundOrder> getById(@PathVariable Long id) {
        InboundOrder o = mapper.selectById(id);
        if (o == null) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(o);
    }

    @PostMapping
    public ApiResponse<InboundOrder> create(@RequestBody InboundOrder req) {
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        // 可能会影响库存，刷新低库存缓存
        inventoryService.refreshLowStockCache();
        return ApiResponse.ok(req);
    }

    @PutMapping("/{id}")
    public ApiResponse<InboundOrder> update(@PathVariable Long id, @RequestBody InboundOrder req) {
        InboundOrder exist = mapper.selectById(id);
        if (exist == null) return ApiResponse.error(404, "not found");
        req.setId(id);
        mapper.updateById(req);
        // 刷新缓存
        inventoryService.refreshLowStockCache();
        InboundOrder updated = mapper.selectById(id);
        return ApiResponse.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        int r = mapper.deleteById(id);
        if (r <= 0) return ApiResponse.error(404, "not found");
        // 刷新缓存
        inventoryService.refreshLowStockCache();
        return ApiResponse.ok(null);
    }
}
