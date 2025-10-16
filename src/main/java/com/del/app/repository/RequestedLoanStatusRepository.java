package com.del.app.repository;

import com.del.app.entity.RequestedLoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequestedLoanStatusRepository extends JpaRepository<RequestedLoanStatus,Long> {

    Optional<RequestedLoanStatus> findByTaskRequestIdAndDelLoanId(Long taskRequestId, String delLoanId);
}
