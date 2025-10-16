package com.del.app.repository;

import com.del.app.entity.CustomizedSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomizedSettlementRepository extends JpaRepository<CustomizedSettlement,Long> {
    Optional<CustomizedSettlement> findByLoanSettlementId(Long loanSettlementId);
}
