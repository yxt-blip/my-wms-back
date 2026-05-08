package com.itluna.tile.mywmsback.wms.repo;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itluna.tile.mywmsback.wms.model.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
