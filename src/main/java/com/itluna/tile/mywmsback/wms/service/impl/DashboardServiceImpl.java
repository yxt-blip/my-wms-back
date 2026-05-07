package com.itluna.tile.mywmsback.wms.service.impl;

import com.itluna.tile.mywmsback.wms.repo.DispatchTaskMapper;
import com.itluna.tile.mywmsback.wms.repo.InboundOrderMapper;
import com.itluna.tile.mywmsback.wms.repo.InventoryMapper;
import com.itluna.tile.mywmsback.wms.repo.OutboundOrderMapper;
import com.itluna.tile.mywmsback.wms.repo.TraceEventMapper;
import com.itluna.tile.mywmsback.wms.service.DashboardService;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final InventoryMapper inventoryMapper;
    private final InboundOrderMapper inboundMapper;
    private final OutboundOrderMapper outboundMapper;
    private final DispatchTaskMapper taskMapper;
    private final TraceEventMapper traceMapper;
    private final InventoryService inventoryService;

    public DashboardServiceImpl(InventoryMapper inventoryMapper,
                                InboundOrderMapper inboundMapper,
                                OutboundOrderMapper outboundMapper,
                                DispatchTaskMapper taskMapper,
                                TraceEventMapper traceMapper,
                                InventoryService inventoryService) {
        this.inventoryMapper = inventoryMapper;
        this.inboundMapper = inboundMapper;
        this.outboundMapper = outboundMapper;
        this.taskMapper = taskMapper;
        this.traceMapper = traceMapper;
        this.inventoryService = inventoryService;
    }

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();

        // Kpis: 总库存（件数）、SKU 数、低库存数
        long totalQty = inventoryMapper.selectList(null).stream().mapToLong(it -> it.getQuantity()).sum();
        long skuCount = inventoryMapper.selectList(null).stream().map(it -> it.getSku()).distinct().count();
        long lowStockCount = inventoryService.lowStockCount();
        List<Map<String,Object>> kpis = new ArrayList<>();
        Map<String,Object> k1 = new HashMap<>();
        k1.put("label","总库存"); k1.put("value", String.valueOf(totalQty)); k1.put("unit","件"); k1.put("trend","+0%");
        Map<String,Object> k2 = new HashMap<>();
        k2.put("label","SKU数"); k2.put("value", String.valueOf(skuCount));
        Map<String,Object> k3 = new HashMap<>();
        k3.put("label","低库存"); k3.put("value", String.valueOf(lowStockCount));
        kpis.add(k1); kpis.add(k2); kpis.add(k3);
        data.put("kpis", kpis);

        // Trends: 近7天 的入库/出库/库存快照（使用 createdAt / timestamp 大致估算）
        List<Map<String,Object>> trends = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        for (int i=6;i>=0;i--) {
            LocalDateTime day = now.minusDays(i);
            String label = day.format(fmt);
            long inbound = inboundMapper.selectList(null).stream()
                    .filter(o -> o.getCreatedAt()!=null && o.getCreatedAt().toLocalDate().equals(day.toLocalDate()))
                    .mapToLong(o -> o.getQuantity()==null?0:o.getQuantity()).sum();
            long outbound = outboundMapper.selectList(null).stream()
                    .filter(o -> o.getCreatedAt()!=null && o.getCreatedAt().toLocalDate().equals(day.toLocalDate()))
                    .mapToLong(o -> o.getQuantity()==null?0:o.getQuantity()).sum();
            long inventorySnap = inventoryMapper.selectList(null).stream().mapToLong(it -> it.getQuantity()).sum();
            Map<String,Object> t = new HashMap<>();
            t.put("date", label); t.put("inbound", inbound); t.put("outbound", outbound); t.put("inventory", inventorySnap);
            trends.add(t);
        }
        data.put("trends", trends);

        // Categories: 按 category 聚合库存数量
        Map<String, Long> cat = inventoryMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(it -> it.getCategory()==null?"未知":it.getCategory(), Collectors.summingLong(it -> it.getQuantity())));
        List<Map<String,Object>> categories = new ArrayList<>();
        for (Map.Entry<String, Long> e : cat.entrySet()) {
            Map<String,Object> m = new HashMap<>();
            m.put("name", e.getKey()); m.put("value", e.getValue());
            categories.add(m);
        }
        data.put("categories", categories);

        // Progress: 采购到货进度：已收货入库 / 总入库单
        long totalInboundOrders = inboundMapper.selectCount(null);
        long received = inboundMapper.selectList(null).stream().filter(o -> "RECEIVED".equalsIgnoreCase(o.getStatus())).count();
        int progressPercent = totalInboundOrders == 0 ? 100 : (int) (received * 100 / totalInboundOrders);
        Map<String,Object> prog = new HashMap<>();
        prog.put("name","采购到货"); prog.put("value", progressPercent);
        List<Map<String,Object>> progress = new ArrayList<>();
        progress.add(prog);
        data.put("progress", progress);

        // lowStockCount already in lowStockCount
        data.put("lowStockCount", lowStockCount);
        data.put("alertCount", lowStockCount);

        return data;
    }
}
