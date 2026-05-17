package com.pharmacy.service;

import com.pharmacy.entity.InventoryBatch;
import com.pharmacy.entity.ReturnRecord;
import com.pharmacy.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReturnService {

    @Autowired
    private InMemoryStorage storage;

    @Autowired
    private InventoryService inventoryService;

    public ReturnRecord createReturn(ReturnRecord record) {
        record.setId(UUID.randomUUID().toString());
        record.setReturnTime(LocalDateTime.now());
        record.setStatus("PENDING");
        
        boolean canRestock = checkCanRestock(record);
        record.setCanRestock(canRestock);
        
        storage.returnRecords.put(record.getId(), record);
        return record;
    }

    private boolean checkCanRestock(ReturnRecord record) {
        if ("质量问题".equals(record.getReturnReason()) 
            || "包装破损".equals(record.getReturnReason())) {
            return false;
        }
        
        for (InventoryBatch batch : storage.inventoryBatches.values()) {
            if (batch.getBatchNo().equals(record.getBatchNo()) 
                && batch.getMedicineId().equals(record.getMedicineId())) {
                if (batch.getExpiryDate().isBefore(LocalDate.now()) 
                    || batch.getExpiryDate().isBefore(LocalDate.now().plusDays(7))) {
                    return false;
                }
                break;
            }
        }
        
        return true;
    }

    public ReturnRecord processReturn(String id, boolean restock) {
        ReturnRecord record = storage.returnRecords.get(id);
        if (record == null) {
            throw new RuntimeException("退货记录不存在");
        }
        
        if (restock && !record.getCanRestock()) {
            throw new RuntimeException("该药品不可重新入库");
        }
        
        if (restock) {
            for (InventoryBatch batch : storage.inventoryBatches.values()) {
                if (batch.getBatchNo().equals(record.getBatchNo()) 
                    && batch.getMedicineId().equals(record.getMedicineId())) {
                    batch.setAvailableQuantity(batch.getAvailableQuantity() + record.getQuantity());
                    break;
                }
            }
            record.setStatus("RESTOCKED");
        } else {
            record.setStatus("REJECTED");
        }
        
        return record;
    }

    public List<ReturnRecord> getAll() {
        return new ArrayList<>(storage.returnRecords.values());
    }
}
