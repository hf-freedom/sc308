package com.pharmacy.controller;

import com.pharmacy.dto.Result;
import com.pharmacy.entity.Prescription;
import com.pharmacy.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescription")
@CrossOrigin
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @PostMapping
    public Result<Prescription> create(@RequestBody Prescription prescription) {
        return Result.success(prescriptionService.create(prescription));
    }

    @PostMapping("/{id}/verify")
    public Result<Prescription> verify(@PathVariable String id) {
        return Result.success(prescriptionService.verify(id));
    }

    @GetMapping("/{id}")
    public Result<Prescription> getById(@PathVariable String id) {
        return Result.success(prescriptionService.getById(id));
    }

    @GetMapping
    public Result<List<Prescription>> getAll() {
        return Result.success(prescriptionService.getAll());
    }
}
