package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.model.Location;
import com.itluna.tile.mywmsback.wms.repo.LocationMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/wms/locations")
public class LocationController {

    private final LocationMapper mapper;

    public LocationController(LocationMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping
    public ApiResponse<List<Location>> list() {
        List<Location> all = mapper.selectList(null);
        return ApiResponse.ok(all);
    }

    @GetMapping("/{id}")
    public ApiResponse<Location> getById(@PathVariable Long id) {
        Location loc = mapper.selectById(id);
        if (loc == null) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(loc);
    }

    @PostMapping
    public ApiResponse<Location> create(@RequestBody Location req) {
        // 可在此填充默认值
        if (req.getLastInventoryAt() == null) req.setLastInventoryAt(LocalDateTime.now());
        mapper.insert(req);
        return ApiResponse.ok(req);
    }

    @PutMapping("/{id}")
    public ApiResponse<Location> update(@PathVariable Long id, @RequestBody Location req) {
        Location exist = mapper.selectById(id);
        if (exist == null) return ApiResponse.error(404, "not found");
        req.setId(id);
        mapper.updateById(req);
        Location updated = mapper.selectById(id);
        return ApiResponse.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        int r = mapper.deleteById(id);
        if (r <= 0) return ApiResponse.error(404, "not found");
        return ApiResponse.ok(null);
    }
}
