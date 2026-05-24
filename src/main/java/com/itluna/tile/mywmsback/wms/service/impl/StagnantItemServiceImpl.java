package com.itluna.tile.mywmsback.wms.service.impl;

import com.itluna.tile.mywmsback.wms.model.StagnantItem;
import com.itluna.tile.mywmsback.wms.repo.StagnantItemMapper;
import com.itluna.tile.mywmsback.wms.service.StagnantItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StagnantItemServiceImpl implements StagnantItemService {

    @Autowired
    private StagnantItemMapper mapper;

    @Override
    public void refreshStagnantItems(int idleDays) {
        // 1) 查询候选
        Map<String, Object> params = new HashMap<>();
        params.put("idleDays", idleDays);
        List<Map<String, Object>> rows = mapper.selectStagnantCandidates(params);

        // 以下为转换
        List<StagnantItem> toUpsert = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            StagnantItem it = new StagnantItem();
            Object itemId = r.get("item_id");
            if (itemId != null) it.setItemId(((Number)itemId).longValue());
            Object sku = r.get("sku");
            if (sku != null) it.setSku(String.valueOf(sku));
            Object lastIn = r.get("last_in_time");
            if (lastIn != null && lastIn instanceof java.util.Date) {
                java.util.Date d = (java.util.Date) lastIn;
                it.setLastInTime(LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()));
            }
            Object lastOut = r.get("last_out_time");
            if (lastOut != null && lastOut instanceof java.util.Date) {
                java.util.Date d = (java.util.Date) lastOut;
                it.setLastOutTime(LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()));
            }
            Object lastInv = r.get("last_inv_time");
            if (lastInv != null && lastInv instanceof java.util.Date) {
                java.util.Date d = (java.util.Date) lastInv;
                it.setLastInvTime(LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault()));
            }
            Object lastAct = r.get("last_activity");
            if (lastAct != null && lastAct instanceof java.util.Date) {
                java.util.Date d = (java.util.Date) lastAct;
                LocalDateTime lastActivity = LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault());
                it.setLastActivity(lastActivity);
                long days = Duration.between(lastActivity, LocalDateTime.now()).toDays();
                it.setDaysIdle((int) days);
            }
            it.setStatus(1);
            it.setDetectedAt(LocalDateTime.now());
            toUpsert.add(it);
        }

        if (!toUpsert.isEmpty()) {
            mapper.batchUpsert(toUpsert);
        }

        // 2) 标记恢复的记录为非呆滞：对比 stagnant_items.last_activity 与 threshold
        Map<String, Object> recoverParams = new HashMap<>();
        recoverParams.put("idleDays", idleDays);
        mapper.markRecovered(recoverParams);
    }

    @Override
    public List<StagnantItem> queryAll() {
        return mapper.selectList(null);
    }
}
