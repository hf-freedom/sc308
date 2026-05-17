package com.pharmacy.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class InventoryBatch {
    private String id;
    private String medicineId;
    private String medicineName;
    private String batchNo;
    private LocalDate expiryDate;
    private Integer quantity;
    private Integer availableQuantity;
    private String status;
    private LocalDateTime inboundTime;
    private String inboundRemark;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }
    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getInboundTime() { return inboundTime; }
    public void setInboundTime(LocalDateTime inboundTime) { this.inboundTime = inboundTime; }
    public String getInboundRemark() { return inboundRemark; }
    public void setInboundRemark(String inboundRemark) { this.inboundRemark = inboundRemark; }
}
