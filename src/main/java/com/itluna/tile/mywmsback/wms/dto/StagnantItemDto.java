// ...new file...
package com.itluna.tile.mywmsback.wms.dto;

import java.time.LocalDateTime;

public class StagnantItemDto {
    private Long id;
    private Long itemId;
    private String sku;
    private LocalDateTime lastInTime;
    private LocalDateTime lastOutTime;
    private LocalDateTime lastInvTime;
    private LocalDateTime lastActivity;
    private Integer daysIdle;
    private Integer status;
    private LocalDateTime detectedAt;
    private LocalDateTime updatedAt;

    // getters/setters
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
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updateAt) {
        this.updatedAt = updateAt;
    }
}
