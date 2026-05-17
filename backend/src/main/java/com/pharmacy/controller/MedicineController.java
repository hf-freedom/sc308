package com.pharmacy.controller;

import com.pharmacy.dto.Result;
import com.pharmacy.entity.Medicine;
import com.pharmacy.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicine")
@CrossOrigin
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @PostMapping
    public Result<Medicine> create(@RequestBody Medicine medicine) {
        return Result.success(medicineService.create(medicine));
    }

    @PutMapping("/{id}")
    public Result<Medicine> update(@PathVariable String id, @RequestBody Medicine medicine) {
        return Result.success(medicineService.update(id, medicine));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id) {
        medicineService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Medicine> getById(@PathVariable String id) {
        return Result.success(medicineService.getById(id));
    }

    @GetMapping
    public Result<List<Medicine>> getAll() {
        return Result.success(medicineService.getAll());
    }
}
