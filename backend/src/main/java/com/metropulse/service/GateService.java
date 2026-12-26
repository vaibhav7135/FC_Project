package com.metropulse.service;

import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.dto.GateDtos.*;
import com.metropulse.exception.ConflictException;
import com.metropulse.exception.ResourceNotFoundException;
import com.metropulse.model.*;
import com.metropulse.model.enums.*;
import com.metropulse.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GateService {

    private static final BigDecimal MINIMUM_ENTRY_BALANCE = BigDecimal.valueOf(10.00);
    private static final BigDecimal OVERSTAY_PENALTY = BigDecimal.valueOf(20.00);
    private static final long MAX_TRANSIT_MINUTES = 180;

    private final JourneyTicketRepository ticketRepository;
    private final MetroSmartCardRepository smartCardRepository;
    private final MetroStationRepository stationRepository;
    private final CardTapLogRepository tapLogRepository;
    private final WalletTransactionRepository walletTxRepository;
    private final FareService fareService;

    public GateService(JourneyTicketRepository ticketRepository,
                       MetroSmartCardRepository smartCardRepository,
                       MetroStationRepository stationRepository,
                       CardTapLogRepository tapLogRepository,
                       WalletTransactionRepository walletTxRepository,
                       FareService fareService) {
        this.ticketRepository = ticketRepository;
        this.smartCardRepository = smartCardRepository;
        this.stationRepository = stationRepository;
        this.tapLogRepository = tapLogRepository;
        this.walletTxRepository = walletTxRepository;
        this.fareService = fareService;
    }

    @Transactional
    public GateScanResponse processGateScan(GateScanRequest request) {
        MetroStation station = stationRepository.findByStationCode(request.stationCode().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + request.stationCode()));

        if (request.scanMode() == ScanMode.QR_TICKET) {
            return processQrScan(request.tokenOrCardNumber().trim(), station, request.direction());
        } else {
            return processSmartCardScan(request.tokenOrCardNumber().trim().toUpperCase(), station, request.direction());
        }
    }

    private GateScanResponse processQrScan(String qrToken, MetroStation station, GateDirection direction) {
        JourneyTicket ticket = ticketRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new ResourceNotFoundException("QR Ticket not found: " + qrToken));

        LocalDateTime now = LocalDateTime.now();

        if (ticket.getStatus() == TicketStatus.EXPIRED || ticket.getValidUntil().isBefore(now)) {
            if (ticket.getStatus() != TicketStatus.EXPIRED && ticket.getStatus() != TicketStatus.EXITED) {
                ticket.setStatus(TicketStatus.EXPIRED);
                ticketRepository.save(ticket);
            }
            throw new ConflictException("QR Ticket is expired and cannot be used at AFC gate");
        }

        if (ticket.getStatus() == TicketStatus.EXITED) {
            throw new ConflictException("QR Ticket has already been EXITED and cannot be reused");
        }

        if (direction == GateDirection.ENTRY) {
            if (ticket.getStatus() == TicketStatus.ENTERED) {
                throw new ConflictException("Duplicate QR gate entry: Ticket already ENTERED");
            }
            if (!ticket.getOriginStation().getStationCode().equals(station.getStationCode())) {
                throw new ConflictException("Wrong entry station: Ticket is issued for " + ticket.getOriginStation().getStationCode());
            }

            ticket.setStatus(TicketStatus.ENTERED);
            ticket.setEnteredAt(now);
            ticketRepository.save(ticket);

            return new GateScanResponse(
                    true,
                    "Gate Cleared: Entry granted at " + station.getStationName(),
                    ScanMode.QR_TICKET,
                    GateDirection.ENTRY,
                    station.getStationCode(),
                    ticket.getCommuter().getFullName(),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null,
                    TicketStatus.ENTERED.name(),
                    now
            );
        } else {
            if (ticket.getStatus() == TicketStatus.ISSUED) {
                throw new ConflictException("Cannot exit: QR Ticket has not entered any AFC gate");
            }

            BigDecimal penalty = BigDecimal.ZERO;
            StringBuilder msg = new StringBuilder("Gate Cleared: Exit granted at " + station.getStationName());

            if (ticket.getEnteredAt() != null && Duration.between(ticket.getEnteredAt(), now).toMinutes() > MAX_TRANSIT_MINUTES) {
                penalty = penalty.add(OVERSTAY_PENALTY);
                msg.append(" (Overstay penalty INR ").append(OVERSTAY_PENALTY).append(" applied)");
            }
            if (!ticket.getDestinationStation().getStationCode().equals(station.getStationCode())) {
                penalty = penalty.add(OVERSTAY_PENALTY);
                msg.append(" (Wrong-station exit penalty INR ").append(OVERSTAY_PENALTY).append(" applied)");
            }

            ticket.setStatus(TicketStatus.EXITED);
            ticket.setExitedAt(now);
            ticketRepository.save(ticket);

            return new GateScanResponse(
                    true,
                    msg.toString(),
                    ScanMode.QR_TICKET,
                    GateDirection.EXIT,
                    station.getStationCode(),
                    ticket.getCommuter().getFullName(),
                    BigDecimal.ZERO,
                    penalty,
                    null,
                    TicketStatus.EXITED.name(),
                    now
            );
        }
    }

    private GateScanResponse processSmartCardScan(String cardNumber, MetroStation station, GateDirection direction) {
        MetroSmartCard card = smartCardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Smart Card not found: " + cardNumber));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new ConflictException("Smart Card is BLOCKED");
        }

        LocalDateTime now = LocalDateTime.now();

        if (direction == GateDirection.ENTRY) {
            if (card.getActiveTapStationId() != null) {
                throw new ConflictException("Duplicate Smart Card tap-in: Card already in transit");
            }
            if (card.getBalanceInr().compareTo(MINIMUM_ENTRY_BALANCE) < 0) {
                throw new ConflictException("Insufficient Smart Card balance. Minimum INR 10.00 required for entry.");
            }

            card.setActiveTapStationId(station.getId());
            smartCardRepository.save(card);

            CardTapLog log = new CardTapLog();
            log.setSmartCard(card);
            log.setEntryStation(station);
            log.setTapInTime(now);
            log.setStatus(TapStatus.IN_TRANSIT);
            tapLogRepository.save(log);

            return new GateScanResponse(
                    true,
                    "Gate Cleared: Smart Card Entry at " + station.getStationName(),
                    ScanMode.SMART_CARD,
                    GateDirection.ENTRY,
                    station.getStationCode(),
                    card.getOwner() != null ? card.getOwner().getFullName() : card.getCardNumber(),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    card.getBalanceInr(),
                    TapStatus.IN_TRANSIT.name(),
                    now
            );
        } else {
            if (card.getActiveTapStationId() == null) {
                throw new ConflictException("Smart Card has no active entry tap");
            }

            MetroStation entryStation = stationRepository.findById(card.getActiveTapStationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Entry station record not found"));

            BigDecimal fareToDeduct;
            if (entryStation.getStationCode().equals(station.getStationCode())) {
                fareToDeduct = MINIMUM_ENTRY_BALANCE;
            } else {
                FareCalculationResponse fare = fareService.calculateFare(entryStation.getStationCode(), station.getStationCode());
                fareToDeduct = fare.smartCardFareInr();
            }

            CardTapLog activeLog = tapLogRepository
                    .findFirstBySmartCardIdAndStatusOrderByTapInTimeDesc(card.getId(), TapStatus.IN_TRANSIT)
                    .orElse(null);

            BigDecimal penalty = BigDecimal.ZERO;
            if (activeLog != null && Duration.between(activeLog.getTapInTime(), now).toMinutes() > MAX_TRANSIT_MINUTES) {
                penalty = OVERSTAY_PENALTY;
            }

            BigDecimal totalDeduction = fareToDeduct.add(penalty);
            if (card.getBalanceInr().compareTo(totalDeduction) < 0) {
                throw new ConflictException("Insufficient Smart Card balance for exit. Required: INR " + totalDeduction);
            }

            BigDecimal remainingBalance = card.getBalanceInr().subtract(totalDeduction);
            card.setBalanceInr(remainingBalance);
            card.setActiveTapStationId(null);
            smartCardRepository.save(card);

            if (activeLog != null) {
                activeLog.setExitStation(station);
                activeLog.setFareDeductedInr(fareToDeduct);
                activeLog.setPenaltyInr(penalty);
                activeLog.setTapOutTime(now);
                activeLog.setStatus(penalty.compareTo(BigDecimal.ZERO) > 0 ? TapStatus.PENALIZED : TapStatus.COMPLETED);
                tapLogRepository.save(activeLog);
            }

            WalletTransaction tx = new WalletTransaction();
            tx.setSmartCard(card);
            tx.setTxType(penalty.compareTo(BigDecimal.ZERO) > 0 ? WalletTxType.PENALTY : WalletTxType.FARE_DEDUCTION);
            tx.setAmountInr(totalDeduction);
            tx.setBalanceAfterInr(remainingBalance);
            tx.setDescription("Metro Trip: " + entryStation.getStationCode() + " -> " + station.getStationCode());
            walletTxRepository.save(tx);

            return new GateScanResponse(
                    true,
                    "Gate Cleared: Exit at " + station.getStationName() + ". Fare INR " + fareToDeduct + " deducted.",
                    ScanMode.SMART_CARD,
                    GateDirection.EXIT,
                    station.getStationCode(),
                    card.getOwner() != null ? card.getOwner().getFullName() : card.getCardNumber(),
                    fareToDeduct,
                    penalty,
                    remainingBalance,
                    TapStatus.COMPLETED.name(),
                    now
            );
        }
    }

    public List<ActiveCommuterResponse> getActiveCommutersAtStation(String stationCode) {
        String code = stationCode.trim().toUpperCase();
        List<ActiveCommuterResponse> result = new ArrayList<>();

        ticketRepository.findActiveByOriginStation(TicketStatus.ENTERED, code).forEach(t ->
                result.add(new ActiveCommuterResponse(
                        "QR_TICKET",
                        t.getQrToken(),
                        t.getCommuter().getFullName(),
                        t.getOriginStation().getStationCode(),
                        t.getOriginStation().getStationName(),
                        t.getEnteredAt()
                ))
        );

        tapLogRepository.findActiveByEntryStation(TapStatus.IN_TRANSIT, code).forEach(l ->
                result.add(new ActiveCommuterResponse(
                        "SMART_CARD",
                        l.getSmartCard().getCardNumber(),
                        l.getSmartCard().getOwner() != null ? l.getSmartCard().getOwner().getFullName() : "Card Holder",
                        l.getEntryStation().getStationCode(),
                        l.getEntryStation().getStationName(),
                        l.getTapInTime()
                ))
        );

        return result;
    }
}
