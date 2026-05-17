package com.pharmacy.service;

import com.pharmacy.entity.Medicine;
import com.pharmacy.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MedicineService {

    @Autowired
    private InMemoryStorage storage;

    public Medicine create(Medicine medicine) {
        medicine.setId(UUID.randomUUID().toString());
        medicine.setCreateTime(LocalDateTime.now());
        medicine.setUpdateTime(LocalDateTime.now());
        storage.medicines.put(medicine.getId(), medicine);
        return medicine;
    }

    public Medicine update(String id, Medicine medicine) {
        Medicine existing = storage.medicines.get(id);
        if (existing == null) {
            throw new RuntimeException("药品不存在");
        }
        medicine.setId(id);
        medicine.setCreateTime(existing.getCreateTime());
        medicine.setUpdateTime(LocalDateTime.now());
        storage.medicines.put(id, medicine);
        return medicine;
    }

    public void delete(String id) {
        storage.medicines.remove(id);
    }

    public Medicine getById(String id) {
        return storage.medicines.get(id);
    }

    public List<Medicine> getAll() {
        return new ArrayList<>(storage.medicines.values());
    }
}
