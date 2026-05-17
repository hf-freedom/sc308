package com.pharmacy.service;

import com.pharmacy.entity.InventoryBatch;
import com.pharmacy.storage.InMemoryStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduledTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private InMemoryStorage storage;

    @Autowired
    private InventoryService inventoryService;

    @Scheduled(cron = "0 0 8 * * ?")
    public void scanInventory() {
        logger.info("开始扫描库存状态...");
        
        List<String> alerts = new ArrayList<>();

        List<InventoryBatch> expiringBatches = inventoryService.getExpiringBatches(30);
        if (!expiringBatches.isEmpty()) {
            logger.info("发现 {} 个临期批次", expiringBatches.size());
            alerts.add("临期药品: " + expiringBatches.size() + " 个批次");
            for (InventoryBatch batch : expiringBatches) {
                batch.setStatus("PROMOTION");
            }
        }

        List<InventoryBatch> expiredBatches = inventoryService.getExpiredBatches();
        if (!expiredBatches.isEmpty()) {
            logger.info("发现 {} 个过期批次", expiredBatches.size());
            alerts.add("过期药品: " + expiredBatches.size() + " 个批次");
            for (InventoryBatch batch : expiredBatches) {
                batch.setStatus("EXPIRED");
            }
        }

        List<InventoryBatch> lowStockBatches = inventoryService.getLowStockBatches(10);
        if (!lowStockBatches.isEmpty()) {
            logger.info("发现 {} 个低库存批次", lowStockBatches.size());
            alerts.add("低库存药品: " + lowStockBatches.size() + " 个批次");
        }

        storage.alerts.put(LocalDate.now().toString(), alerts);
        logger.info("库存扫描完成");
    }

    public List<String> getCurrentAlerts() {
        List<String> result = new ArrayList<>();
        for (List<String> alerts : storage.alerts.values()) {
            result.addAll(alerts);
        }
        return result;
    }
}
