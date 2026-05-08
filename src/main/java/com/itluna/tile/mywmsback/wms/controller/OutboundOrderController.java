package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.OutboundOrder;
import com.itluna.tile.mywmsback.wms.repo.OutboundOrderMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/outbound-orders")
public class OutboundOrderController {

    private static final Logger logger = LoggerFactory.getLogger(OutboundOrderController.class);

    private final OutboundOrderMapper mapper;

    public OutboundOrderController(OutboundOrderMapper mapper) {
        this.mapper = mapper;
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

    @PostMapping
    public ApiResponse<OutboundOrder> create(@RequestBody OutboundOrder req, HttpServletRequest request) {
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        return ApiResponse.ok(req);
    }
}
