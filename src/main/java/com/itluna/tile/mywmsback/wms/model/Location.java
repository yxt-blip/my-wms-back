package com.itluna.tile.mywmsback.wms.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("location")
public class Location {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("location_code")
    private String locationCode;

    private String zone;
    private Integer capacity;
    private Integer used;
    private String status;

    @TableField("last_inventory_at")
    private LocalDateTime lastInventoryAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLocationCode() { return locationCode; }
    public void setLocationCode(String locationCode) { this.locationCode = locationCode; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Integer getUsed() { return used; }
    public void setUsed(Integer used) { this.used = used; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getLastInventoryAt() { return lastInventoryAt; }
    public void setLastInventoryAt(LocalDateTime lastInventoryAt) { this.lastInventoryAt = lastInventoryAt; }
}
