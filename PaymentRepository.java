package com.pmpml.pmpml_smartpass;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByApplication_ApplicationId(Long applicationId);

    Optional<Payment> findByApplication_ApplicationId(Long applicationId);
}
