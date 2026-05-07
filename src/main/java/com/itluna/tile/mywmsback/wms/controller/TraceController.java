package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.model.TraceEvent;
import com.itluna.tile.mywmsback.wms.repo.TraceEventMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wms/traces")
public class TraceController {

    private final TraceEventMapper mapper;

    public TraceController(TraceEventMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/{batchNo}")
    public ApiResponse<List<TraceEvent>> getByBatch(@PathVariable String batchNo) {
        List<TraceEvent> events = mapper.selectList(null).stream()
                .filter(e -> e.getBatchNo() != null && e.getBatchNo().equals(batchNo))
                .sorted((a,b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                .toList();
        if (events.isEmpty()) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(events);
    }
}
