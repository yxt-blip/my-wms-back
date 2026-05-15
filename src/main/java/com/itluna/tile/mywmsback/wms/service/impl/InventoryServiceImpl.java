package com.itluna.tile.mywmsback.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import com.itluna.tile.mywmsback.wms.repo.InventoryMapper;
import com.itluna.tile.mywmsback.wms.service.InventoryService;
import com.itluna.tile.mywmsback.wms.util.CacheKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper mapper;
    private final StringRedisTemplate redisTemplate;

    // 低库存阈值（可根据需求调整或外部化配置）
    private static final int LOW_STOCK_THRESHOLD = 100;

    public InventoryServiceImpl(InventoryMapper mapper, StringRedisTemplate redisTemplate) {
        this.mapper = mapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<InventoryItem> search(String keyword, String category, int page, int size, String sort) {
        QueryWrapper<InventoryItem> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            qw.and(w -> w.like("name", like).or().like("sku", like).or().like("batch_no", like));
        }
        if (category != null && !category.isBlank()) {
            qw.eq("category", category.trim());
        }
        // sorting support: sort=field,asc|desc
        Page<InventoryItem> pg = new Page<>(Math.max(1, page + 1), size);
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String field = parts[0];
            boolean asc = parts.length < 2 || "asc".equalsIgnoreCase(parts[1]);
            String col = field;
            switch (field) {
                case "quantity":
                    col = "quantity";
                    break;
                case "name":
                    col = "name";
                    break;
                default:
                    col = "id";
                    break;
            }
            if (asc) pg.addOrder(OrderItem.asc(col));
            else pg.addOrder(OrderItem.desc(col));
        }
        Page<InventoryItem> res = mapper.selectPage(pg, qw);
        List<InventoryItem> records = res.getRecords();
        // 为每项设置 status（低库存标记）
        for (InventoryItem it : records) {
            if (it != null && it.getQuantity() <= LOW_STOCK_THRESHOLD) {
                it.setStatus("低库存");
            } else {
                it.setStatus("正常");
            }
        }
        return records;
    }

    @Override
    public long count(String keyword, String category) {
        QueryWrapper<InventoryItem> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            qw.and(w -> w.like("name", like).or().like("sku", like).or().like("batch_no", like));
        }
        if (category != null && !category.isBlank()) {
            qw.eq("category", category.trim());
        }
        return mapper.selectCount(qw);
    }

    @Override
    public long lowStockCount() {
        String cached = redisTemplate.opsForValue().get(CacheKeys.LOW_STOCK_COUNT);
        if (cached != null) {
            try {
                return Long.parseLong(cached);
            } catch (NumberFormatException ex) {
                // fall through to recalc
            }
        }
        QueryWrapper<InventoryItem> qw = new QueryWrapper<>();
        qw.le("quantity", LOW_STOCK_THRESHOLD);
        long cnt = mapper.selectCount(qw);
        // write to redis with a TTL (e.g., 5 minutes)
        redisTemplate.opsForValue().set(CacheKeys.LOW_STOCK_COUNT, String.valueOf(cnt), 5, TimeUnit.MINUTES);
        return cnt;
    }

    @Override
    public void refreshLowStockCache() {
        QueryWrapper<InventoryItem> qw = new QueryWrapper<>();
        qw.le("quantity", LOW_STOCK_THRESHOLD);
        long cnt = mapper.selectCount(qw);
        redisTemplate.opsForValue().set(CacheKeys.LOW_STOCK_COUNT, String.valueOf(cnt), 5, TimeUnit.MINUTES);
    }
}
