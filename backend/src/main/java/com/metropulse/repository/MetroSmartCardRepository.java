package com.metropulse.repository;

import com.metropulse.model.MetroSmartCard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MetroSmartCardRepository extends JpaRepository<MetroSmartCard, Long> {
    Optional<MetroSmartCard> findByCardNumber(String cardNumber);
    Optional<MetroSmartCard> findByOwnerId(Long ownerId);
    boolean existsByCardNumber(String cardNumber);
}
