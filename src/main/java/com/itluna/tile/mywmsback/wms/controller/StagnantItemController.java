package com.itluna.tile.mywmsback.wms.controller;

import com.itluna.tile.mywmsback.wms.dto.StagnantItemDto;
import com.itluna.tile.mywmsback.wms.model.StagnantItem;
import com.itluna.tile.mywmsback.wms.service.StagnantItemService;
import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/stagnant-items")
public class StagnantItemController {

    @Autowired
    private StagnantItemService service;

    @GetMapping
    public ApiResponse<List<StagnantItemDto>> list() {
        List<StagnantItem> list = service.queryAll();
        List<StagnantItemDto> res = new ArrayList<>();
        for (StagnantItem it : list) {
            StagnantItemDto d = new StagnantItemDto();
            BeanUtils.copyProperties(it, d);
            res.add(d);
        }
        return ApiResponse.ok(res);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv() throws Exception {
        List<StagnantItem> list = service.queryAll();
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter w = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        // header
        w.write("sku,last_activity,days_idle,detected_at\n");
        for (StagnantItem it : list) {
            String lastAct = it.getLastActivity() == null ? "" : df.format(it.getLastActivity());
            String detected = it.getDetectedAt() == null ? "" : df.format(it.getDetectedAt());
            w.write(String.format("%s,%s,%d,%s\n", it.getSku(), lastAct, it.getDaysIdle() == null ? 0 : it.getDaysIdle(), detected));
        }
        w.flush();
        byte[] data = baos.toByteArray();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=stagnant_items.csv");
        return ResponseEntity.ok().headers(headers).body(data);
    }

    @PostMapping("/refresh")
    public ApiResponse<Void> refresh(@RequestParam(value = "days", required = false) Integer days) {
        int idleDays = (days == null ? 180 : days);
        service.refreshStagnantItems(idleDays);
        return ApiResponse.ok(null);
    }
}
