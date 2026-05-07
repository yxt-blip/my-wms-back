package com.itluna.tile.mywmsback.wms.service;

import java.util.Map;

public interface DashboardService {
    /**
     * 返回用于 dashboard 的聚合数据
     * keys: kpis, trends, categories, progress, lowStockCount
     */
    Map<String, Object> getDashboardData();
}
