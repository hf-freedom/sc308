package com.pharmacy.controller;

import com.pharmacy.dto.Result;
import com.pharmacy.entity.ReturnRecord;
import com.pharmacy.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/return")
@CrossOrigin
public class ReturnController {

    @Autowired
    private ReturnService returnService;

    @PostMapping
    public Result<ReturnRecord> create(@RequestBody ReturnRecord record) {
        return Result.success(returnService.createReturn(record));
    }

    @PostMapping("/{id}/process")
    public Result<ReturnRecord> process(@PathVariable String id, @RequestBody Map<String, Boolean> request) {
        return Result.success(returnService.processReturn(id, request.get("restock")));
    }

    @GetMapping
    public Result<List<ReturnRecord>> getAll() {
        return Result.success(returnService.getAll());
    }
}
