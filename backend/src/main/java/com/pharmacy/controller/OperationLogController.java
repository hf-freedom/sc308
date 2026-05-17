package com.pharmacy.controller;

import com.pharmacy.dto.Result;
import com.pharmacy.entity.OperationLog;
import com.pharmacy.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/log")
@CrossOrigin
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public Result<List<OperationLog>> getAll() {
        return Result.success(operationLogService.getAll());
    }

    @GetMapping("/medicine/{medicineId}")
    public Result<List<OperationLog>> getByMedicineId(@PathVariable String medicineId) {
        return Result.success(operationLogService.getByMedicineId(medicineId));
    }
}
