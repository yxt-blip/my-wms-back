package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.OutboundOrder;
import com.itluna.tile.mywmsback.wms.repo.OutboundOrderMapper;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/outbound-orders")
public class OutboundOrderController {

    private final OutboundOrderMapper mapper;
    private final InventoryService inventoryService;

    public OutboundOrderController(OutboundOrderMapper mapper, InventoryService inventoryService) {
        this.mapper = mapper;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResponse<List<OutboundOrder>> list(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        List<OutboundOrder> all = mapper.selectList(null);
        int from = Math.max(0, page * size);
        int to = Math.min(all.size(), from + size);
        List<OutboundOrder> sub = from >= all.size() ? List.of() : all.subList(from, to);
        long total = all.size();
        PageInfo p = new PageInfo(page, size, total, (int) ((total + size - 1) / size));
        return ApiResponse.ok(sub, p);
    }

    @GetMapping("/{id}")
    public ApiResponse<OutboundOrder> getById(@PathVariable Long id) {
        OutboundOrder o = mapper.selectById(id);
        if (o == null) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(o);
    }

    @PostMapping
    public ApiResponse<OutboundOrder> create(@RequestBody OutboundOrder req) {
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        // 可能影响库存，刷新低库存缓存
        inventoryService.refreshLowStockCache();
        return ApiResponse.ok(req);
    }

    @PutMapping("/{id}")
    public ApiResponse<OutboundOrder> update(@PathVariable Long id, @RequestBody OutboundOrder req) {
        OutboundOrder exist = mapper.selectById(id);
        if (exist == null) return ApiResponse.error(404, "not found");
        req.setId(id);
        mapper.updateById(req);
        // 刷新缓存
        inventoryService.refreshLowStockCache();
        OutboundOrder updated = mapper.selectById(id);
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
