package com.mydemo.spring_temporal.controller;

import com.mydemo.spring_temporal.dto.DashboardEntry;
import com.mydemo.spring_temporal.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<List<DashboardEntry>> getDashboard() {
        return ResponseEntity.ok(dashboardService.getAllEntries());
    }
}
