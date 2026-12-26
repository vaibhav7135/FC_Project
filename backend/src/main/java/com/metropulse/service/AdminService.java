package com.metropulse.service;

import com.metropulse.dto.AdminDtos.*;
import com.metropulse.exception.ConflictException;
import com.metropulse.exception.ResourceNotFoundException;
import com.metropulse.model.FareRule;
import com.metropulse.model.MetroStation;
import com.metropulse.model.ServiceAlert;
import com.metropulse.model.User;
import com.metropulse.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final MetroStationRepository stationRepository;
    private final FareRuleRepository fareRuleRepository;
    private final ServiceAlertRepository alertRepository;
    private final UserRepository userRepository;
    private final JourneyTicketRepository ticketRepository;
    private final CardTapLogRepository tapLogRepository;

    public AdminService(MetroStationRepository stationRepository,
                        FareRuleRepository fareRuleRepository,
                        ServiceAlertRepository alertRepository,
                        UserRepository userRepository,
                        JourneyTicketRepository ticketRepository,
                        CardTapLogRepository tapLogRepository) {
        this.stationRepository = stationRepository;
        this.fareRuleRepository = fareRuleRepository;
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.tapLogRepository = tapLogRepository;
    }

    public List<MetroStation> getAllStations() {
        return stationRepository.findAllByOrderByLineNameAscSequenceOrderAsc();
    }

    @Transactional
    public MetroStation createStation(StationRequest request) {
        String code = request.stationCode().trim().toUpperCase();
        if (stationRepository.existsByStationCode(code)) {
            throw new ConflictException("Station code already exists: " + code);
        }
        MetroStation station = new MetroStation(
                code,
                request.stationName().trim(),
                request.lineName().trim(),
                request.sequenceOrder(),
                request.interchange()
        );
        return stationRepository.save(station);
    }

    @Transactional
    public void deleteStation(Long id) {
        if (!stationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Station not found: " + id);
        }
        stationRepository.deleteById(id);
    }

    public List<FareRule> getAllFareRules() {
        return fareRuleRepository.findAllByOrderByMinStationsAsc();
    }

    @Transactional
    public FareRule createFareRule(FareRuleRequest request) {
        FareRule rule = new FareRule(
                request.minStations(),
                request.maxStations(),
                request.baseFareInr(),
                request.peakSurchargeInr()
        );
        return fareRuleRepository.save(rule);
    }

    @Transactional
    public void deleteFareRule(Long id) {
        if (!fareRuleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Fare rule not found: " + id);
        }
        fareRuleRepository.deleteById(id);
    }

    @Transactional
    public AlertResponse publishAlert(String adminEmail, CreateAlertRequest request) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        ServiceAlert alert = new ServiceAlert();
        alert.setLineName(request.lineName().trim());
        alert.setSeverity(request.severity());
        alert.setMessage(request.message().trim());
        alert.setPublishedAt(LocalDateTime.now());
        alert.setActive(true);
        alert.setPublishedBy(admin);

        ServiceAlert saved = alertRepository.save(alert);
        return toAlertResponse(saved);
    }

    @Transactional
    public void deactivateAlert(Long id) {
        ServiceAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + id));
        alert.setActive(false);
        alertRepository.save(alert);
    }

    public List<AlertResponse> getActiveAlerts() {
        return alertRepository.findAllActiveOrderByPublishedAtDesc().stream()
                .map(this::toAlertResponse)
                .toList();
    }

    public List<AlertResponse> getAllAlerts() {
        return alertRepository.findAllWithPublisherOrderByPublishedAtDesc().stream()
                .map(this::toAlertResponse)
                .toList();
    }

    public RidershipDashboardResponse getRidershipDashboard() {
        long qrCount = ticketRepository.count();
        long cardCount = tapLogRepository.count();
        BigDecimal qrRevenue = ticketRepository.sumTotalTicketRevenue();
        BigDecimal cardRevenue = tapLogRepository.sumTotalSmartCardRevenue();

        Map<String, StationRidershipItem> map = new LinkedHashMap<>();

        for (Object[] row : ticketRepository.countTripsByOriginStation()) {
            String code = (String) row[0];
            String name = (String) row[1];
            long count = ((Number) row[2]).longValue();
            map.put(code, new StationRidershipItem(code, name, count, 0, count));
        }

        for (Object[] row : tapLogRepository.countTapsByEntryStation()) {
            String code = (String) row[0];
            String name = (String) row[1];
            long count = ((Number) row[2]).longValue();
            StationRidershipItem existing = map.get(code);
            if (existing == null) {
                map.put(code, new StationRidershipItem(code, name, 0, count, count));
            } else {
                map.put(code, new StationRidershipItem(
                        code,
                        name,
                        existing.qrTrips(),
                        existing.smartCardTrips() + count,
                        existing.qrTrips() + existing.smartCardTrips() + count
                ));
            }
        }

        List<StationRidershipItem> sorted = map.values().stream()
                .sorted((a, b) -> Long.compare(b.totalTrips(), a.totalTrips()))
                .toList();

        return new RidershipDashboardResponse(
                qrCount,
                cardCount,
                qrCount + cardCount,
                qrRevenue,
                cardRevenue,
                qrRevenue.add(cardRevenue),
                sorted
        );
    }

    private AlertResponse toAlertResponse(ServiceAlert a) {
        return new AlertResponse(
                a.getId(),
                a.getLineName(),
                a.getSeverity(),
                a.getMessage(),
                a.getPublishedAt(),
                a.isActive(),
                a.getPublishedBy().getFullName()
        );
    }
}
