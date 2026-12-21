package com.busbooking.repository;

import com.busbooking.model.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByContactAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(
        String contact, OtpVerification.OtpPurpose purpose);
}
