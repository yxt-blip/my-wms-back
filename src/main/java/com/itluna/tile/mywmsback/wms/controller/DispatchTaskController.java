package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.dto.PageInfo;
import com.itluna.tile.mywmsback.wms.model.DispatchTask;
import com.itluna.tile.mywmsback.wms.repo.DispatchTaskMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wms/dispatch-tasks")
public class DispatchTaskController {

    private final DispatchTaskMapper mapper;

    public DispatchTaskController(DispatchTaskMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<List<DispatchTask>> list(@RequestParam(required = false) String type,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        List<DispatchTask> all = mapper.selectList(null);
        List<DispatchTask> filtered = (type == null || type.isBlank()) ? all : all.stream().filter(t -> t.getType()!=null && t.getType().equals(type)).collect(Collectors.toList());
        int from = Math.max(0, page * size);
        int to = Math.min(filtered.size(), from + size);
        List<DispatchTask> sub = from >= filtered.size() ? List.of() : filtered.subList(from, to);
        long total = filtered.size();
        PageInfo p = new PageInfo(page, size, total, (int) ((total + size - 1) / size));
        return ApiResponse.ok(sub, p);
    }

    @GetMapping("/{id}")
    public ApiResponse<DispatchTask> getById(@PathVariable Long id) {
        DispatchTask t = mapper.selectById(id);
        if (t == null) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(t);
    }

    @PostMapping
    public ApiResponse<DispatchTask> create(@RequestBody DispatchTask req) {
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());
        mapper.insert(req);
        return ApiResponse.ok(req);
    }

    @PutMapping("/{id}")
    public ApiResponse<DispatchTask> update(@PathVariable Long id, @RequestBody DispatchTask req) {
        DispatchTask exist = mapper.selectById(id);
        if (exist == null) return ApiResponse.error(404, "not found");
        req.setId(id);
        mapper.updateById(req);
        DispatchTask updated = mapper.selectById(id);
        return ApiResponse.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        int r = mapper.deleteById(id);
        if (r <= 0) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(null);
    }
}
