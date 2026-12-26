package com.metropulse.service;

import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.dto.TicketDtos.BookTicketRequest;
import com.metropulse.dto.TicketDtos.PaymentMethod;
import com.metropulse.dto.TicketDtos.TicketResponse;
import com.metropulse.exception.ConflictException;
import com.metropulse.exception.ResourceNotFoundException;
import com.metropulse.model.JourneyTicket;
import com.metropulse.model.MetroSmartCard;
import com.metropulse.model.MetroStation;
import com.metropulse.model.User;
import com.metropulse.model.WalletTransaction;
import com.metropulse.model.enums.CardStatus;
import com.metropulse.model.enums.TicketStatus;
import com.metropulse.model.enums.TicketType;
import com.metropulse.model.enums.WalletTxType;
import com.metropulse.repository.JourneyTicketRepository;
import com.metropulse.repository.MetroSmartCardRepository;
import com.metropulse.repository.MetroStationRepository;
import com.metropulse.repository.UserRepository;
import com.metropulse.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private final JourneyTicketRepository ticketRepository;
    private final MetroStationRepository stationRepository;
    private final UserRepository userRepository;
    private final MetroSmartCardRepository smartCardRepository;
    private final WalletTransactionRepository walletTxRepository;
    private final FareService fareService;

    public TicketService(JourneyTicketRepository ticketRepository,
                         MetroStationRepository stationRepository,
                         UserRepository userRepository,
                         MetroSmartCardRepository smartCardRepository,
                         WalletTransactionRepository walletTxRepository,
                         FareService fareService) {
        this.ticketRepository = ticketRepository;
        this.stationRepository = stationRepository;
        this.userRepository = userRepository;
        this.smartCardRepository = smartCardRepository;
        this.walletTxRepository = walletTxRepository;
        this.fareService = fareService;
    }

    @Transactional
    public TicketResponse bookTicket(String userEmail, BookTicketRequest request) {
        User commuter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FareCalculationResponse fare = fareService.calculateFare(request.fromStationCode(), request.toStationCode());

        MetroStation origin = stationRepository.findByStationCode(fare.fromStationCode())
                .orElseThrow(() -> new ResourceNotFoundException("Origin station not found"));
        MetroStation destination = stationRepository.findByStationCode(fare.toStationCode())
                .orElseThrow(() -> new ResourceNotFoundException("Destination station not found"));

        BigDecimal farePaid = request.ticketType() == TicketType.RETURN
                ? fare.returnTicketFareInr()
                : fare.singleTicketFareInr();

        PaymentMethod paymentMethod = request.paymentMethod() != null ? request.paymentMethod() : PaymentMethod.SMART_CARD;
        if (paymentMethod == PaymentMethod.SMART_CARD) {
            MetroSmartCard card = smartCardRepository.findByOwnerId(commuter.getId())
                    .orElseThrow(() -> new ConflictException("No Smart Card linked. Please link & recharge a Smart Card or pay via UPI."));

            if (card.getStatus() == CardStatus.BLOCKED) {
                throw new ConflictException("Smart Card is blocked and cannot be used for payment");
            }
            if (card.getBalanceInr().compareTo(farePaid) < 0) {
                throw new ConflictException("Insufficient Smart Card balance. Required: INR " + farePaid + ", Available: INR " + card.getBalanceInr());
            }

            BigDecimal newBalance = card.getBalanceInr().subtract(farePaid);
            card.setBalanceInr(newBalance);
            smartCardRepository.save(card);

            WalletTransaction tx = new WalletTransaction();
            tx.setSmartCard(card);
            tx.setTxType(WalletTxType.FARE_DEDUCTION);
            tx.setAmountInr(farePaid);
            tx.setBalanceAfterInr(newBalance);
            tx.setDescription("QR Ticket (" + request.ticketType() + "): " + origin.getStationCode() + " -> " + destination.getStationCode());
            walletTxRepository.save(tx);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime validUntil = request.ticketType() == TicketType.RETURN
                ? now.plusHours(24)
                : now.plusHours(12);

        JourneyTicket ticket = new JourneyTicket();
        ticket.setQrToken("MP-QR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        ticket.setTicketType(request.ticketType());
        ticket.setFarePaidInr(farePaid);
        ticket.setStatus(TicketStatus.ISSUED);
        ticket.setIssuedAt(now);
        ticket.setValidUntil(validUntil);
        ticket.setCommuter(commuter);
        ticket.setOriginStation(origin);
        ticket.setDestinationStation(destination);

        JourneyTicket saved = ticketRepository.save(ticket);
        return toResponse(saved);
    }

    public List<TicketResponse> getMyTickets(String userEmail) {
        User commuter = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ticketRepository.findByCommuterIdWithStations(commuter.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    private TicketResponse toResponse(JourneyTicket t) {
        return new TicketResponse(
                t.getId(),
                t.getQrToken(),
                t.getTicketType(),
                t.getFarePaidInr(),
                t.getStatus(),
                t.getOriginStation().getStationCode(),
                t.getOriginStation().getStationName(),
                t.getDestinationStation().getStationCode(),
                t.getDestinationStation().getStationName(),
                t.getIssuedAt(),
                t.getValidUntil(),
                t.getEnteredAt(),
                t.getExitedAt()
        );
    }
}
