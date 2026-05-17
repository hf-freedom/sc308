package com.pharmacy.controller;

import com.pharmacy.dto.Result;
import com.pharmacy.entity.InventoryBatch;
import com.pharmacy.service.InventoryService;
import com.pharmacy.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @PostMapping("/inbound")
    public Result<InventoryBatch> inbound(@RequestBody InventoryBatch batch) {
        return Result.success(inventoryService.inbound(batch));
    }

    @PostMapping("/outbound")
    public Result<Map<String, Object>> outbound(@RequestBody Map<String, Object> request) {
        String medicineId = (String) request.get("medicineId");
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        String prescriptionId = (String) request.get("prescriptionId");
        String operator = (String) request.getOrDefault("operator", "system");
        
        return Result.success(inventoryService.outbound(medicineId, quantity, prescriptionId, operator));
    }

    @GetMapping("/batch")
    public Result<List<InventoryBatch>> getAllBatches() {
        return Result.success(inventoryService.getAllBatches());
    }

    @GetMapping("/expiring/{days}")
    public Result<List<InventoryBatch>> getExpiringBatches(@PathVariable int days) {
        return Result.success(inventoryService.getExpiringBatches(days));
    }

    @GetMapping("/expired")
    public Result<List<InventoryBatch>> getExpiredBatches() {
        return Result.success(inventoryService.getExpiredBatches());
    }

    @GetMapping("/lowstock/{threshold}")
    public Result<List<InventoryBatch>> getLowStockBatches(@PathVariable int threshold) {
        return Result.success(inventoryService.getLowStockBatches(threshold));
    }

    @PutMapping("/batch/{id}/status")
    public Result<Void> updateBatchStatus(@PathVariable String id, @RequestBody Map<String, String> request) {
        inventoryService.updateBatchStatus(id, request.get("status"));
        return Result.success();
    }

    @GetMapping("/stock/{medicineId}")
    public Result<Map<String, Object>> getStock(@PathVariable String medicineId) {
        Map<String, Object> result = new HashMap<>();
        result.put("medicineId", medicineId);
        result.put("totalQuantity", inventoryService.getTotalAvailableQuantity(medicineId));
        return Result.success(result);
    }

    @GetMapping("/alerts")
    public Result<List<String>> getAlerts() {
        scheduledTaskService.scanInventory();
        return Result.success(scheduledTaskService.getCurrentAlerts());
    }
}
