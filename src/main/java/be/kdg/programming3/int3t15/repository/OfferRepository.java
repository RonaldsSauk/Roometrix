package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Offer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByActiveTrue();
    List<Offer> findByValidUntilAfter(LocalDateTime date);
    List<Offer> findByTargetType(String targetType);
}

