package com.del.app.repository;


import com.del.app.entity.SuspenseEntryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SuspenseEntryHistoryRepository extends JpaRepository<SuspenseEntryHistory,String>, JpaSpecificationExecutor<SuspenseEntryHistory> {
}
