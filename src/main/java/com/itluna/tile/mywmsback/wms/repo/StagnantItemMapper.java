package com.itluna.tile.mywmsback.wms.repo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itluna.tile.mywmsback.wms.model.StagnantItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface StagnantItemMapper extends BaseMapper<StagnantItem> {
    // 可在 XML 中添加复杂 upsert 或批量语句
    List<Map<String, Object>> selectStagnantCandidates(Map<String, Object> params);
    int batchUpsert(List<StagnantItem> list);
    int markRecovered(Map<String, Object> params);
}
