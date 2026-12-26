package com.metropulse.service;

import com.metropulse.dto.FareDtos.FareCalculationResponse;
import com.metropulse.exception.BadRequestException;
import com.metropulse.exception.ResourceNotFoundException;
import com.metropulse.model.FareRule;
import com.metropulse.model.MetroStation;
import com.metropulse.repository.FareRuleRepository;
import com.metropulse.repository.MetroStationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.List;

@Service
public class FareService {

    private final MetroStationRepository stationRepository;
    private final FareRuleRepository fareRuleRepository;

    public FareService(MetroStationRepository stationRepository, FareRuleRepository fareRuleRepository) {
        this.stationRepository = stationRepository;
        this.fareRuleRepository = fareRuleRepository;
    }

    public FareCalculationResponse calculateFare(String fromCode, String toCode) {
        MetroStation from = stationRepository.findByStationCode(fromCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Origin station not found: " + fromCode));
        MetroStation to = stationRepository.findByStationCode(toCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Destination station not found: " + toCode));

        if (from.getStationCode().equals(to.getStationCode())) {
            throw new BadRequestException("Origin and destination stations cannot be the same");
        }

        boolean interchangeRequired = !from.getLineName().equalsIgnoreCase(to.getLineName());
        String interchangeStation = null;
        int hops;

        if (!interchangeRequired) {
            hops = Math.abs(from.getSequenceOrder() - to.getSequenceOrder());
        } else {
            // Find interchange hub (e.g., Civil Court) connecting the network
            List<MetroStation> fromLineStations = stationRepository.findByLineNameOrderBySequenceOrderAsc(from.getLineName());
            List<MetroStation> toLineStations = stationRepository.findByLineNameOrderBySequenceOrderAsc(to.getLineName());

            MetroStation fromInterchange = fromLineStations.stream()
                    .filter(MetroStation::isInterchange)
                    .findFirst()
                    .orElse(from);
            MetroStation toInterchange = toLineStations.stream()
                    .filter(MetroStation::isInterchange)
                    .findFirst()
                    .orElse(to);

            interchangeStation = fromInterchange.getStationName();
            hops = Math.abs(from.getSequenceOrder() - fromInterchange.getSequenceOrder())
                    + Math.abs(to.getSequenceOrder() - toInterchange.getSequenceOrder())
                    + 1;
        }

        FareRule rule = fareRuleRepository.findRuleForHops(hops)
                .orElseGet(() -> fareRuleRepository.findAllByOrderByMinStationsAsc().stream()
                        .reduce((first, second) -> second)
                        .orElseThrow(() -> new ResourceNotFoundException("No fare rules configured")));

        BigDecimal peakSurcharge = isPeakHour() ? rule.getPeakSurchargeInr() : BigDecimal.ZERO;
        BigDecimal singleFare = rule.getBaseFareInr().add(peakSurcharge).setScale(2, RoundingMode.HALF_UP);
        BigDecimal returnFare = singleFare.multiply(BigDecimal.valueOf(1.80)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal smartCardFare = singleFare.multiply(BigDecimal.valueOf(0.90)).setScale(2, RoundingMode.HALF_UP);

        return new FareCalculationResponse(
                from.getStationCode(),
                from.getStationName(),
                from.getLineName(),
                to.getStationCode(),
                to.getStationName(),
                to.getLineName(),
                hops,
                interchangeRequired,
                interchangeStation,
                singleFare,
                returnFare,
                smartCardFare,
                peakSurcharge
        );
    }

    private boolean isPeakHour() {
        LocalTime now = LocalTime.now();
        boolean morningPeak = !now.isBefore(LocalTime.of(8, 0)) && !now.isAfter(LocalTime.of(10, 30));
        boolean eveningPeak = !now.isBefore(LocalTime.of(17, 0)) && !now.isAfter(LocalTime.of(20, 30));
        return morningPeak || eveningPeak;
    }
}
