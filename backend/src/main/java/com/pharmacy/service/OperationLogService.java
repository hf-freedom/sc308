package com.pharmacy.service;

import com.pharmacy.entity.OperationLog;
import com.pharmacy.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OperationLogService {

    @Autowired
    private InMemoryStorage storage;

    public OperationLog createLog(String medicineId, String medicineName, 
                                   String operationType, Integer quantityBefore, 
                                   Integer quantityAfter, String operator, String remark) {
        OperationLog log = new OperationLog();
        log.setId(UUID.randomUUID().toString());
        log.setMedicineId(medicineId);
        log.setMedicineName(medicineName);
        log.setOperationType(operationType);
        log.setQuantityBefore(quantityBefore);
        log.setQuantityAfter(quantityAfter);
        log.setOperator(operator);
        log.setOperationTime(LocalDateTime.now());
        log.setRemark(remark);
        
        storage.operationLogs.put(log.getId(), log);
        return log;
    }

    public List<OperationLog> getAll() {
        return new ArrayList<>(storage.operationLogs.values());
    }

    public List<OperationLog> getByMedicineId(String medicineId) {
        List<OperationLog> result = new ArrayList<>();
        for (OperationLog log : storage.operationLogs.values()) {
            if (medicineId.equals(log.getMedicineId())) {
                result.add(log);
            }
        }
        return result;
    }
}
