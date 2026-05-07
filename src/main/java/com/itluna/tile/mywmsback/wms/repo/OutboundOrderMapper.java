package com.itluna.tile.mywmsback.wms.repo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itluna.tile.mywmsback.wms.model.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {
}
