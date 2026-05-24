package com.itluna.tile.mywmsback.wms.service;

import com.itluna.tile.mywmsback.wms.model.StagnantItem;

import java.util.List;

public interface StagnantItemService {
    void refreshStagnantItems(int idleDays);
    List<StagnantItem> queryAll();
}