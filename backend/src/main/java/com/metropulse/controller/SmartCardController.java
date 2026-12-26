package com.metropulse.controller;

import com.metropulse.dto.SmartCardDtos.*;
import com.metropulse.service.SmartCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/smartcard")
@PreAuthorize("hasRole('COMMUTER')")
@Tag(name = "Smart Card Wallet", description = "Link Metro Smart Card, atomic recharge, and wallet ledger")
public class SmartCardController {

    private final SmartCardService smartCardService;

    public SmartCardController(SmartCardService smartCardService) {
        this.smartCardService = smartCardService;
    }

    @PostMapping("/link")
    @Operation(summary = "Link a Metro Smart Card to the commuter account")
    public ResponseEntity<SmartCardResponse> linkCard(
            Authentication auth,
            @Valid @RequestBody LinkCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(smartCardService.linkCard(auth.getName(), request));
    }

    @PostMapping("/recharge")
    @Operation(summary = "Atomically add funds to the commuter's Metro Smart Card")
    public ResponseEntity<SmartCardResponse> recharge(
            Authentication auth,
            @Valid @RequestBody RechargeRequest request) {
        return ResponseEntity.ok(smartCardService.recharge(auth.getName(), request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get linked Smart Card balance, wallet transactions, and tap logs")
    public ResponseEntity<SmartCardResponse> getMySmartCard(Authentication auth) {
        return ResponseEntity.ok(smartCardService.getMySmartCard(auth.getName()));
    }
}
