package com.pharmacy.storage;

import com.pharmacy.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryStorage {
    public final Map<String, Medicine> medicines = new ConcurrentHashMap<>();
    public final Map<String, InventoryBatch> inventoryBatches = new ConcurrentHashMap<>();
    public final Map<String, Prescription> prescriptions = new ConcurrentHashMap<>();
    public final Map<String, OperationLog> operationLogs = new ConcurrentHashMap<>();
    public final Map<String, ReturnRecord> returnRecords = new ConcurrentHashMap<>();
    public final Map<String, List<String>> alerts = new ConcurrentHashMap<>();
}
