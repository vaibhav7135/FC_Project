package com.metropulse.config;

import com.metropulse.model.*;
import com.metropulse.model.enums.*;
import com.metropulse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final MetroStationRepository stationRepository;
    private final FareRuleRepository fareRuleRepository;
    private final UserRepository userRepository;
    private final MetroSmartCardRepository smartCardRepository;
    private final WalletTransactionRepository walletTxRepository;
    private final ServiceAlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(MetroStationRepository stationRepository,
                      FareRuleRepository fareRuleRepository,
                      UserRepository userRepository,
                      MetroSmartCardRepository smartCardRepository,
                      WalletTransactionRepository walletTxRepository,
                      ServiceAlertRepository alertRepository,
                      PasswordEncoder passwordEncoder) {
        this.stationRepository = stationRepository;
        this.fareRuleRepository = fareRuleRepository;
        this.userRepository = userRepository;
        this.smartCardRepository = smartCardRepository;
        this.walletTxRepository = walletTxRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedStations();
        seedFareRules();
        seedUsersAndSampleData();
    }

    private void seedStations() {
        if (stationRepository.count() > 0) return;

        List<MetroStation> stations = List.of(
                // Purple Line (PCMC to Swargate)
                new MetroStation("PCMC", "PCMC Bhavan", "Purple", 1, false),
                new MetroStation("SANT_TUKARAM", "Sant Tukaram Nagar", "Purple", 2, false),
                new MetroStation("BHOSARI", "Bhosari (Nashik Phata)", "Purple", 3, false),
                new MetroStation("DAPODI", "Dapodi", "Purple", 4, false),
                new MetroStation("SHIVAJINAGAR", "Shivajinagar", "Purple", 5, false),
                new MetroStation("CIVIL_COURT", "Civil Court (Interchange)", "Purple", 6, true),
                new MetroStation("MANDAI", "Mandai", "Purple", 7, false),
                new MetroStation("SWARGATE", "Swargate", "Purple", 8, false),

                // Aqua Line (Vanaz to Ramwadi)
                new MetroStation("VANAZ", "Vanaz", "Aqua", 1, false),
                new MetroStation("ANAND_NAGAR", "Anand Nagar", "Aqua", 2, false),
                new MetroStation("DECCAN", "Deccan Gymkhana", "Aqua", 3, false),
                new MetroStation("PMC", "PMC Bhavan", "Aqua", 4, false),
                new MetroStation("CIVIL_COURT_AQ", "Civil Court Aqua", "Aqua", 5, true),
                new MetroStation("PUNE_RLY", "Pune Railway Station", "Aqua", 6, false),
                new MetroStation("RUBY_HALL", "Ruby Hall Clinic", "Aqua", 7, false),
                new MetroStation("RAMWADI", "Ramwadi", "Aqua", 8, false),

                // Red Line (Hinjewadi to Civil Court)
                new MetroStation("HINJEWADI", "Hinjewadi Phase 3", "Red", 1, false),
                new MetroStation("BALEWADI", "Balewadi Stadium", "Red", 2, false),
                new MetroStation("UNIVERSITY", "Savitribai Phule University", "Red", 3, false),
                new MetroStation("SHIVAJI_RED", "Shivajinagar Red", "Red", 4, false),
                new MetroStation("CIVIL_COURT_RD", "Civil Court Red", "Red", 5, true)
        );
        stationRepository.saveAll(stations);
    }

    private void seedFareRules() {
        if (fareRuleRepository.count() > 0) return;

        List<FareRule> rules = List.of(
                new FareRule(1, 2, BigDecimal.valueOf(10.00), BigDecimal.valueOf(2.00)),
                new FareRule(3, 5, BigDecimal.valueOf(20.00), BigDecimal.valueOf(5.00)),
                new FareRule(6, 9, BigDecimal.valueOf(30.00), BigDecimal.valueOf(5.00)),
                new FareRule(10, 20, BigDecimal.valueOf(40.00), BigDecimal.valueOf(10.00))
        );
        fareRuleRepository.saveAll(rules);
    }

    private void seedUsersAndSampleData() {
        if (userRepository.count() > 0) return;

        User admin = new User("OCC Operations Head", "admin@metropulse.in", "9800000001",
                passwordEncoder.encode("admin123"), Role.METRO_ADMIN);
        userRepository.save(admin);

        User controller = new User("AFC Gate Controller", "controller@metropulse.in", "9800000002",
                passwordEncoder.encode("gate123"), Role.STATION_CONTROLLER);
        controller.setAssignedStationCode("PCMC");
        userRepository.save(controller);

        User commuter = new User("Aarav Kulkarni", "commuter@metropulse.in", "9800000003",
                passwordEncoder.encode("commuter123"), Role.COMMUTER);
        userRepository.save(commuter);

        MetroSmartCard card = new MetroSmartCard("MP-CARD-1001", BigDecimal.valueOf(500.00), commuter);
        smartCardRepository.save(card);

        WalletTransaction tx = new WalletTransaction();
        tx.setSmartCard(card);
        tx.setTxType(WalletTxType.RECHARGE);
        tx.setAmountInr(BigDecimal.valueOf(500.00));
        tx.setBalanceAfterInr(BigDecimal.valueOf(500.00));
        tx.setDescription("Initial Welcome Smart Card Balance");
        walletTxRepository.save(tx);

        ServiceAlert alert = new ServiceAlert();
        alert.setLineName("Purple");
        alert.setSeverity(AlertSeverity.INFO);
        alert.setMessage("Peak-hour frequency increased to every 6 minutes between PCMC and Swargate.");
        alert.setPublishedAt(LocalDateTime.now());
        alert.setActive(true);
        alert.setPublishedBy(admin);
        alertRepository.save(alert);
    }
}
