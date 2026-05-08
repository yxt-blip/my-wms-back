package com.itluna.tile.mywmsback.wms.service;

import com.itluna.tile.mywmsback.wms.model.AuditLog;

public interface AuditService {
    void record(AuditLog log);
}
