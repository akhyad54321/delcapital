package com.del.app.repository;

import com.del.app.entity.SuspenseEntryReportHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SuspenseEntryReportHistoryRepository extends JpaRepository<SuspenseEntryReportHistory,String>, JpaSpecificationExecutor<SuspenseEntryReportHistory> {
}
