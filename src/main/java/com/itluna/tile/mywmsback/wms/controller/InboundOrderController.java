package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.InboundOrder;
import com.itluna.tile.mywmsback.wms.repo.InboundOrderMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/inbound-orders")
public class InboundOrderController {

    private final InboundOrderMapper mapper;

    public InboundOrderController(InboundOrderMapper mapper) {
        this.mapper = mapper;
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

    @PostMapping
    public ApiResponse<InboundOrder> create(@RequestBody InboundOrder req) {
//        if (req.getOrderNo() == null || req.getOrderNo().isBlank()) {
//            return ApiResponse.error(400, "orderNo required");
//        }
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        return ApiResponse.ok(req);
    }
}
