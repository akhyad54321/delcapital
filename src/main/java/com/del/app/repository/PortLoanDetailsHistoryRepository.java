package com.del.app.repository;

import com.del.app.entity.PortLoanDetailsHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortLoanDetailsHistoryRepository extends JpaRepository<PortLoanDetailsHistory, Long> , JpaSpecificationExecutor<PortLoanDetailsHistory> {
    Optional<PortLoanDetailsHistory> findByDelLoanId(String delLoanId);
    Optional<PortLoanDetailsHistory> findTopByDelLoanIdOrderByLoanVersionDesc(String delLoanId);

    Page<PortLoanDetailsHistory> findByPortJobDetailsId(Long portJobDetailsId, Pageable pageable);
    PortLoanDetailsHistory findByPortJobDetailsId(Long portJobDetailsId);
}
