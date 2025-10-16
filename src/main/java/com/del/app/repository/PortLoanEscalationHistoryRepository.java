package com.del.app.repository;

import com.del.app.entity.PortLoanEscalationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PortLoanEscalationHistoryRepository extends JpaRepository<PortLoanEscalationHistory,Long>{
    @Query(value = "SELECT * FROM port_loan_escalation_history WHERE del_loan_id = :delLoanId ORDER BY last_modified_date DESC LIMIT 1", nativeQuery = true)
    PortLoanEscalationHistory findByDelLoanIdOrderByLastModifiedDateDesc(@Param("delLoanId") String delLoanId);
}
