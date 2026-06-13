package com.example.ERP_MANAGEMENT_SYSTEM.controller;

import com.example.ERP_MANAGEMENT_SYSTEM.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) { this.service = service; }

    @GetMapping("/summary")
    public Map<String, Object> summary() { return service.summary(); }

    @GetMapping("/supplier-performance")
    public List<Map<String, Object>> supplierPerformance() {
        return service.supplierPerformance();
    }
}
