package com.del.app.repository;

import com.del.app.entity.CreditBureauReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CreditBureauReportRepository extends JpaRepository<CreditBureauReport,Long> {
    @Query("SELECT MAX(batchNo) FROM CreditBureauReport")
    Long findMaxBatchNo();
}
