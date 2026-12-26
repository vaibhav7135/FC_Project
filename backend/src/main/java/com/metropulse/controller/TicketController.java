package com.metropulse.controller;

import com.metropulse.dto.TicketDtos.*;
import com.metropulse.service.TicketService;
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
@RequestMapping("/api/tickets")
@PreAuthorize("hasRole('COMMUTER')")
@Tag(name = "QR Tickets", description = "Book single/return QR journey tickets and view ticket history")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    @Operation(summary = "Issue a single/return QR journey ticket with unique QR token")
    public ResponseEntity<TicketResponse> bookTicket(
            Authentication auth,
            @Valid @RequestBody BookTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.bookTicket(auth.getName(), request));
    }

    @GetMapping("/my")
    @Operation(summary = "Get commuter's booked QR tickets")
    public ResponseEntity<List<TicketResponse>> getMyTickets(Authentication auth) {
        return ResponseEntity.ok(ticketService.getMyTickets(auth.getName()));
    }
}
