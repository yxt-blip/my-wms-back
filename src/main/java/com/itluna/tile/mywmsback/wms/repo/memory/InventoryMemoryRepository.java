package com.itluna.tile.mywmsback.wms.repo.memory;

import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InventoryMemoryRepository {
    private final Map<Long, InventoryItem> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1000);

    public InventoryMemoryRepository() {
        // empty
    }

    public InventoryItem save(InventoryItem item) {
        if (item.getId() == null) {
            item.setId(seq.incrementAndGet());
        }
        if (item.getCreatedAt() == null) {
            item.setCreatedAt(LocalDateTime.now());
        }
        store.put(item.getId(), item);
        return item;
    }

    public InventoryItem findById(Long id) {
        return store.get(id);
    }

    public List<InventoryItem> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<InventoryItem> search(String keyword, String category) {
        if ((keyword == null || keyword.isBlank()) && (category == null || category.isBlank())) {
            return findAll();
        }
        String kw = keyword == null ? null : keyword.toLowerCase();
        String cat = category == null ? null : category.toLowerCase();
        return store.values().stream().filter(it -> {
            boolean match = true;
            if (kw != null && !kw.isBlank()) {
                match = (it.getName() != null && it.getName().toLowerCase().contains(kw))
                        || (it.getSku() != null && it.getSku().toLowerCase().contains(kw))
                        || (it.getBatchNo() != null && it.getBatchNo().toLowerCase().contains(kw));
            }
            if (match && cat != null && !cat.isBlank()) {
                match = it.getCategory() != null && it.getCategory().toLowerCase().equals(cat);
            }
            return match;
        }).collect(Collectors.toList());
    }
}
