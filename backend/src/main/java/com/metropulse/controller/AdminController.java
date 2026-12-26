package com.metropulse.controller;

import com.metropulse.dto.AdminDtos.*;
import com.metropulse.model.FareRule;
import com.metropulse.model.MetroStation;
import com.metropulse.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('METRO_ADMIN')")
@Tag(name = "OCC Metro Admin", description = "Manage stations, fare slabs, service alerts, and ridership analytics")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/alerts")
    @Operation(summary = "Publish a new metro line service alert")
    public ResponseEntity<AlertResponse> publishAlert(
            Authentication auth,
            @Valid @RequestBody CreateAlertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.publishAlert(auth.getName(), request));
    }

    @GetMapping("/alerts/all")
    @Operation(summary = "Fetch all service alerts (active and archived)")
    public ResponseEntity<List<AlertResponse>> getAllAlerts() {
        return ResponseEntity.ok(adminService.getAllAlerts());
    }

    @PatchMapping("/alerts/{id}/deactivate")
    @Operation(summary = "Deactivate an active service alert")
    public ResponseEntity<Void> deactivateAlert(@PathVariable Long id) {
        adminService.deactivateAlert(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard/ridership")
    @Operation(summary = "Returns busiest stations, daily QR vs. Smart Card trips, and revenue")
    public ResponseEntity<RidershipDashboardResponse> getRidershipDashboard() {
        return ResponseEntity.ok(adminService.getRidershipDashboard());
    }

    @GetMapping("/stations")
    @Operation(summary = "List all metro stations")
    public ResponseEntity<List<MetroStation>> getStations() {
        return ResponseEntity.ok(adminService.getAllStations());
    }

    @PostMapping("/stations")
    @Operation(summary = "Add a new metro station")
    public ResponseEntity<MetroStation> createStation(@Valid @RequestBody StationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createStation(request));
    }

    @DeleteMapping("/stations/{id}")
    @Operation(summary = "Delete a metro station")
    public ResponseEntity<Void> deleteStation(@PathVariable Long id) {
        adminService.deleteStation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/fare-rules")
    @Operation(summary = "List all distance-based fare slabs")
    public ResponseEntity<List<FareRule>> getFareRules() {
        return ResponseEntity.ok(adminService.getAllFareRules());
    }

    @PostMapping("/fare-rules")
    @Operation(summary = "Create a new distance-based fare slab")
    public ResponseEntity<FareRule> createFareRule(@Valid @RequestBody FareRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createFareRule(request));
    }

    @DeleteMapping("/fare-rules/{id}")
    @Operation(summary = "Delete a fare slab")
    public ResponseEntity<Void> deleteFareRule(@PathVariable Long id) {
        adminService.deleteFareRule(id);
        return ResponseEntity.noContent().build();
    }
}
