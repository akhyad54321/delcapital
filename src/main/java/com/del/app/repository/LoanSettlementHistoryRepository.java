package com.del.app.repository;

import com.del.app.entity.LoanSettlementHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanSettlementHistoryRepository extends JpaRepository<LoanSettlementHistory,Long> {
}
