package com.itluna.tile.mywmsback.wms.service.impl;

import com.itluna.tile.mywmsback.wms.model.AuditLog;
import com.itluna.tile.mywmsback.wms.repo.AuditLogMapper;
import com.itluna.tile.mywmsback.wms.service.AuditService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogMapper mapper;

    public AuditServiceImpl(AuditLogMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    @Async
    public void record(AuditLog log) {
        try {
            mapper.insert(log);
        } catch (Exception ex) {
            // 记录失败不要影响主业务
            ex.printStackTrace();
        }
    }
}
