package com.metropulse.repository;

import com.metropulse.model.MetroStation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MetroStationRepository extends JpaRepository<MetroStation, Long> {
    Optional<MetroStation> findByStationCode(String stationCode);
    List<MetroStation> findByLineNameOrderBySequenceOrderAsc(String lineName);
    List<MetroStation> findAllByOrderByLineNameAscSequenceOrderAsc();
    boolean existsByStationCode(String stationCode);
}
