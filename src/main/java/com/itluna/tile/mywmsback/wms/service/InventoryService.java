package com.itluna.tile.mywmsback.wms.service;

import com.itluna.tile.mywmsback.wms.model.InventoryItem;

import java.util.List;

public interface InventoryService {
    List<InventoryItem> search(String keyword, String category, int page, int size, String sort);
    long count(String keyword, String category);
    long lowStockCount();

    // 刷新低库存缓存（计算并写入 Redis）
    void refreshLowStockCache();
}
