package com.del.app.repository;

import com.del.app.entity.CustomizedSettlementHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomizedSettlementHistoryRepository extends JpaRepository<CustomizedSettlementHistory,Long> {
}
