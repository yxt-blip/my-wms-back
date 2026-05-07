package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.model.Location;
import com.itluna.tile.mywmsback.wms.repo.LocationMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
