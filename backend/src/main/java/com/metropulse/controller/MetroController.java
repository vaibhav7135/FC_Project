package com.metropulse.controller;

import com.metropulse.dto.AdminDtos.AlertResponse;
import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.model.MetroStation;
import com.metropulse.service.AdminService;
import com.metropulse.service.FareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Metro Public", description = "Public route fare calculator, station directory, and live service alerts")
public class MetroController {

    private final FareService fareService;
    private final AdminService adminService;

    public MetroController(FareService fareService, AdminService adminService) {
        this.fareService = fareService;
        this.adminService = adminService;
    }

    @GetMapping("/metro/fare")
    @Operation(summary = "Calculate station hop count, interchange flag, and ticket/card fare")
    public ResponseEntity<FareCalculationResponse> calculateFare(
            @RequestParam String from,
            @RequestParam String to) {
        return ResponseEntity.ok(fareService.calculateFare(from, to));
    }

    @GetMapping("/metro/stations")
    @Operation(summary = "List all metro stations ordered by line and sequence")
    public ResponseEntity<List<MetroStation>> getStations() {
        return ResponseEntity.ok(adminService.getAllStations());
    }

    @GetMapping("/alerts")
    @Operation(summary = "Fetch active metro line delay and maintenance advisories")
    public ResponseEntity<List<AlertResponse>> getActiveAlerts() {
        return ResponseEntity.ok(adminService.getActiveAlerts());
    }
}
