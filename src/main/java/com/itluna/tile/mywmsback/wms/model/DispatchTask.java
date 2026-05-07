package com.itluna.tile.mywmsback.wms.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("dispatch_task")
public class DispatchTask {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("task_no")
    private String taskNo;

    private String type;
    private Integer priority;
    private String status;

    @TableField("related_order_no")
    private String relatedOrderNo;

    @TableField("location_from")
    private String locationFrom;

    @TableField("location_to")
    private String locationTo;

    @TableField("assigned_to")
    private String assignedTo;

    @TableField("created_at")
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRelatedOrderNo() { return relatedOrderNo; }
    public void setRelatedOrderNo(String relatedOrderNo) { this.relatedOrderNo = relatedOrderNo; }
    public String getLocationFrom() { return locationFrom; }
    public void setLocationFrom(String locationFrom) { this.locationFrom = locationFrom; }
    public String getLocationTo() { return locationTo; }
    public void setLocationTo(String locationTo) { this.locationTo = locationTo; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
