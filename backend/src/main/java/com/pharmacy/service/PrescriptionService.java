package com.pharmacy.service;

import com.pharmacy.entity.Prescription;
import com.pharmacy.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionService {

    @Autowired
    private InMemoryStorage storage;

    public Prescription create(Prescription prescription) {
        prescription.setId(UUID.randomUUID().toString());
        prescription.setStatus("PENDING");
        prescription.setIssueTime(LocalDateTime.now());
        storage.prescriptions.put(prescription.getId(), prescription);
        return prescription;
    }

    public Prescription verify(String id) {
        Prescription prescription = storage.prescriptions.get(id);
        if (prescription == null) {
            throw new RuntimeException("处方不存在");
        }
        prescription.setStatus("VERIFIED");
        prescription.setVerifyTime(LocalDateTime.now());
        return prescription;
    }

    public Prescription getById(String id) {
        return storage.prescriptions.get(id);
    }

    public List<Prescription> getAll() {
        return new ArrayList<>(storage.prescriptions.values());
    }

    public void invalidate(String id) {
        Prescription prescription = storage.prescriptions.get(id);
        if (prescription != null) {
            prescription.setStatus("INVALIDATED");
        }
    }
}
