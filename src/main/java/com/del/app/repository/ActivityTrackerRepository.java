package com.del.app.repository;

import com.del.app.entity.ActivityTracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityTrackerRepository extends JpaRepository<ActivityTracker, Long>, JpaSpecificationExecutor<ActivityTracker> {

  List<ActivityTracker> findTop5ByCreatorIdOrderByCreationDateDesc(Long creatorId);
  List<ActivityTracker> findByDelLoanId(String delLoanId);
}
