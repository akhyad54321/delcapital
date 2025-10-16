package com.del.app.repository;

import com.del.app.entity.LoanSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoanSettlementRepository extends JpaRepository<LoanSettlement,Long> {
    Optional<LoanSettlement> findByTaskRequestId(Long taskRequestId);

    Optional<LoanSettlement> findByDelUniqueId(String delUniqueId);
}
