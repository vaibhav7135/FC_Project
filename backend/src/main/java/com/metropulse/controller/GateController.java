package com.metropulse.controller;

import com.metropulse.dto.GateDtos.*;
import com.metropulse.service.GateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gate")
@PreAuthorize("hasRole('STATION_CONTROLLER')")
@Tag(name = "AFC Gate Engine", description = "Station Controller Entry/Exit QR & Smart Card gate validation")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    @PostMapping("/scan")
    @Operation(summary = "Validate Entry/Exit QR token or Smart Card tap and deduct fare on exit")
    public ResponseEntity<GateScanResponse> scanGate(@Valid @RequestBody GateScanRequest request) {
        return ResponseEntity.ok(gateService.processGateScan(request));
    }

    @GetMapping("/active")
    @Operation(summary = "List live active commuters inside the specified station")
    public ResponseEntity<List<ActiveCommuterResponse>> getActiveCommuters(@RequestParam String stationCode) {
        return ResponseEntity.ok(gateService.getActiveCommutersAtStation(stationCode));
    }
}
