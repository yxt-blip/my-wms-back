package com.itluna.tile.mywmsback.wms.repo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itluna.tile.mywmsback.wms.model.InventoryItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryMapper extends BaseMapper<InventoryItem> {
    // 以内置 BaseMapper 为主，复杂查询在 Service 层使用 QueryWrapper
}
