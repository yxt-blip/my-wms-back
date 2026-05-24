package com.itluna.tile.mywmsback.wms.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("stagnant_items")
public class StagnantItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("item_id")
    private Long itemId;

    private String sku;

    @TableField("last_in_time")
    private LocalDateTime lastInTime;

    @TableField("last_out_time")
    private LocalDateTime lastOutTime;

    @TableField("last_inv_time")
    private LocalDateTime lastInvTime;

    @TableField("last_activity")
    private LocalDateTime lastActivity;

    @TableField("days_idle")
    private Integer daysIdle;

    private Integer status;

    @TableField("detected_at")
    private LocalDateTime detectedAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    private String remark;

    public StagnantItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public LocalDateTime getLastInTime() { return lastInTime; }
    public void setLastInTime(LocalDateTime lastInTime) { this.lastInTime = lastInTime; }
    public LocalDateTime getLastOutTime() { return lastOutTime; }
    public void setLastOutTime(LocalDateTime lastOutTime) { this.lastOutTime = lastOutTime; }
    public LocalDateTime getLastInvTime() { return lastInvTime; }
    public void setLastInvTime(LocalDateTime lastInvTime) { this.lastInvTime = lastInvTime; }
    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
    public Integer getDaysIdle() { return daysIdle; }
    public void setDaysIdle(Integer daysIdle) { this.daysIdle = daysIdle; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
