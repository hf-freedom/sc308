package com.pharmacy.service;

import com.pharmacy.entity.*;
import com.pharmacy.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @Autowired
    private InMemoryStorage storage;

    @Autowired
    private OperationLogService logService;

    public InventoryBatch inbound(InventoryBatch batch) {
        batch.setId(UUID.randomUUID().toString());
        batch.setInboundTime(LocalDateTime.now());
        batch.setAvailableQuantity(batch.getQuantity());
        batch.setStatus("NORMAL");
        
        storage.inventoryBatches.put(batch.getId(), batch);
        
        Medicine medicine = storage.medicines.get(batch.getMedicineId());
        if (medicine != null && medicine.getIsHighRisk()) {
            logService.createLog(batch.getMedicineId(), batch.getMedicineName(), 
                "INBOUND", 0, batch.getQuantity(), "system", "高风险药品入库");
        }
        
        return batch;
    }

    public Map<String, Object> outbound(String medicineId, Integer quantity, String prescriptionId, String operator) {
        Medicine medicine = storage.medicines.get(medicineId);
        if (medicine == null) {
            throw new RuntimeException("药品不存在");
        }

        if (medicine.getIsPrescription()) {
            if (prescriptionId == null || !verifyPrescription(prescriptionId, medicineId, quantity)) {
                throw new RuntimeException("处方药需要有效处方");
            }
        }

        int totalAvailable = getTotalAvailableQuantity(medicineId);
        if (totalAvailable < quantity) {
            throw new RuntimeException("库存不足，可用数量: " + totalAvailable);
        }

        List<InventoryBatch> allBatches = storage.inventoryBatches.values().stream()
            .filter(b -> b.getMedicineId().equals(medicineId) && b.getAvailableQuantity() > 0)
            .sorted(Comparator.comparing(InventoryBatch::getExpiryDate))
            .collect(Collectors.toList());

        List<Map<String, Object>> usedBatches = new ArrayList<>();
        List<Map<String, Object>> blockedBatches = new ArrayList<>();
        int remainingQuantity = quantity;

        for (InventoryBatch batch : allBatches) {
            if (remainingQuantity <= 0) break;

            LocalDate expiryDate = batch.getExpiryDate();
            String status = batch.getStatus();

            if (expiryDate.isBefore(LocalDate.now())) {
                Map<String, Object> blockedInfo = new HashMap<>();
                blockedInfo.put("batchNo", batch.getBatchNo());
                blockedInfo.put("expiryDate", batch.getExpiryDate());
                blockedInfo.put("availableQuantity", batch.getAvailableQuantity());
                blockedInfo.put("blockReason", "已过期，禁止销售，需报损处理");
                blockedBatches.add(blockedInfo);
                continue;
            }

            if (!"NORMAL".equals(status) && !"PROMOTION".equals(status)) {
                Map<String, Object> blockedInfo = new HashMap<>();
                blockedInfo.put("batchNo", batch.getBatchNo());
                blockedInfo.put("expiryDate", batch.getExpiryDate());
                blockedInfo.put("availableQuantity", batch.getAvailableQuantity());
                String reason = "OFFSHELF".equals(status) ? "已下架" : 
                               "EXPIRED".equals(status) ? "已过期" :
                               "DAMAGED".equals(status) ? "已报损" : "状态异常";
                blockedInfo.put("blockReason", reason + "，禁止销售");
                blockedBatches.add(blockedInfo);
                continue;
            }

            int useQuantity = Math.min(remainingQuantity, batch.getAvailableQuantity());
            batch.setAvailableQuantity(batch.getAvailableQuantity() - useQuantity);
            
            Map<String, Object> batchInfo = new HashMap<>();
            batchInfo.put("batchNo", batch.getBatchNo());
            batchInfo.put("expiryDate", batch.getExpiryDate());
            batchInfo.put("usedQuantity", useQuantity);
            batchInfo.put("status", status);
            usedBatches.add(batchInfo);

            remainingQuantity -= useQuantity;
        }

        if (remainingQuantity > 0) {
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("medicineId", medicineId);
            errorInfo.put("medicineName", medicine.getName());
            errorInfo.put("requestedQuantity", quantity);
            errorInfo.put("availableQuantity", totalAvailable);
            errorInfo.put("blockedBatches", blockedBatches);
            errorInfo.put("usedBatches", usedBatches);
            
            String message = "库存不足或部分批次被拦截。请求: " + quantity + ", 可用: " + totalAvailable;
            if (!blockedBatches.isEmpty()) {
                message += "，有 " + blockedBatches.size() + " 个批次因状态/过期被拦截";
            }
            throw new RuntimeException(message);
        }

        if (medicine.getIsHighRisk()) {
            logService.createLog(medicineId, medicine.getName(), 
                "OUTBOUND", totalAvailable, totalAvailable - quantity, operator, 
                "高风险药品出库，数量: " + quantity);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("medicineId", medicineId);
        result.put("medicineName", medicine.getName());
        result.put("totalQuantity", quantity);
        result.put("usedBatches", usedBatches);
        result.put("blockedBatches", blockedBatches);
        return result;
    }

    public int getTotalAvailableQuantity(String medicineId) {
        return storage.inventoryBatches.values().stream()
            .filter(b -> b.getMedicineId().equals(medicineId) 
                && ("NORMAL".equals(b.getStatus()) || "PROMOTION".equals(b.getStatus())))
            .mapToInt(InventoryBatch::getAvailableQuantity)
            .sum();
    }

    private boolean verifyPrescription(String prescriptionId, String medicineId, Integer quantity) {
        Prescription prescription = storage.prescriptions.get(prescriptionId);
        if (prescription == null || !"VERIFIED".equals(prescription.getStatus())) {
            return false;
        }
        return prescription.getItems().stream()
            .anyMatch(item -> item.getMedicineId().equals(medicineId) && item.getQuantity() >= quantity);
    }

    public List<InventoryBatch> getExpiringBatches(int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        return storage.inventoryBatches.values().stream()
            .filter(b -> b.getAvailableQuantity() > 0 
                && !b.getExpiryDate().isBefore(LocalDate.now())
                && !b.getExpiryDate().isAfter(threshold))
            .sorted(Comparator.comparing(InventoryBatch::getExpiryDate))
            .collect(Collectors.toList());
    }

    public List<InventoryBatch> getExpiredBatches() {
        return storage.inventoryBatches.values().stream()
            .filter(b -> b.getAvailableQuantity() > 0 
                && b.getExpiryDate().isBefore(LocalDate.now()))
            .collect(Collectors.toList());
    }

    public List<InventoryBatch> getLowStockBatches(int threshold) {
        return storage.inventoryBatches.values().stream()
            .filter(b -> b.getAvailableQuantity() <= threshold && b.getAvailableQuantity() > 0)
            .collect(Collectors.toList());
    }

    public List<InventoryBatch> getAllBatches() {
        return new ArrayList<>(storage.inventoryBatches.values());
    }

    public void updateBatchStatus(String batchId, String status) {
        InventoryBatch batch = storage.inventoryBatches.get(batchId);
        if (batch != null) {
            batch.setStatus(status);
        }
    }
}
