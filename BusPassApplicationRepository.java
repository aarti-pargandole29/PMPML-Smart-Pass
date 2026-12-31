package com.pmpml.pmpml_smartpass;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BusPassApplicationRepository
        extends JpaRepository<BusPassApplication, Long> {

    @Query("""
            select new com.pmpml.pmpml_smartpass.PassengerApplicationResponse(
                application.applicationId,
                application.category,
                application.fromStop,
                application.toStop,
                application.duration,
                application.applicationDate,
                application.status,
                application.feeAmount)
            from BusPassApplication application
            where application.passengerAccountId = :accountId
            order by application.applicationDate desc
            """)
    List<PassengerApplicationResponse> findSummariesByPassengerAccountIdOrderByApplicationDateDesc(
            @Param("accountId") long accountId);

    Optional<BusPassApplication> findByApplicationIdAndPassengerAccountId(
            Long applicationId,
            Long passengerAccountId);
}
