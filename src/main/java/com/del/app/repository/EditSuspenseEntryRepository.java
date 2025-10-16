package com.del.app.repository;

import com.del.app.entity.EditSuspenseEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EditSuspenseEntryRepository extends JpaRepository<EditSuspenseEntry, Long> {

    List<EditSuspenseEntry> findByPaymentReferenceId(String paymentReferenceId);

    @Query("SELECT taskRequestId from EditSuspenseEntry e where e.paymentReferenceId = :paymentReferenceId")
    Long findTaskRequestIdByPaymentReferenceId(@Param("paymentReferenceId") String paymentReferenceId);

    Optional<EditSuspenseEntry> findByTaskRequestId(Long taskRequestId);
}
