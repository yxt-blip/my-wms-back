package com.itluna.tile.mywmsback.wms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.AuditLog;
import com.itluna.tile.mywmsback.wms.repo.AuditLogMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms")
public class AuditLogController {

    private final AuditLogMapper mapper;

    public AuditLogController(AuditLogMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLog>> list(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort
    ) {
        if (page < 0 || size <= 0) return ApiResponse.error(1001, "Invalid pagination parameters");
        QueryWrapper<AuditLog> qw = new QueryWrapper<>();
        if (action != null && !action.isBlank()) qw.eq("action", action);
        if (username != null && !username.isBlank()) qw.eq("username", username);
        if (from != null) qw.ge("created_at", from);
        if (to != null) qw.le("created_at", to);
        Page<AuditLog> pg = new Page<>(Math.max(1, page + 1), size);
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String field = parts[0];
            boolean asc = parts.length < 2 || "asc".equalsIgnoreCase(parts[1]);
            if (asc) pg.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.asc(field));
            else pg.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.desc(field));
        } else {
            pg.addOrder(com.baomidou.mybatisplus.core.metadata.OrderItem.desc("created_at"));
        }
        Page<AuditLog> res = mapper.selectPage(pg, qw);
        List<AuditLog> records = res.getRecords();
        PageInfo p = new PageInfo(page, size, res.getTotal(), (int) res.getPages());
        return ApiResponse.ok(records, p);
    }
}
