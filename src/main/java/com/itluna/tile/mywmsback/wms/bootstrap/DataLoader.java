package com.itluna.tile.mywmsback.wms.bootstrap;

import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import com.itluna.tile.mywmsback.wms.repo.memory.InventoryMemoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataLoader implements ApplicationRunner {

    private final InventoryMemoryRepository inventoryRepo;

    public DataLoader(InventoryMemoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    @Override
    public void run(ApplicationArguments args) {
        // insert some mock inventory
        inventoryRepo.save(new InventoryItem(null, "电阻 AA-100", "AA-100", "电子", 500, 12L, "BATCH-20260501", LocalDateTime.now()));
        inventoryRepo.save(new InventoryItem(null, "电容 CC-200", "CC-200", "电子", 300, 14L, "BATCH-20260502", LocalDateTime.now()));
        inventoryRepo.save(new InventoryItem(null, "螺丝 M4", "SCREW-M4", "五金", 2000, 21L, "BATCH-20260430", LocalDateTime.now()));
    }
}
