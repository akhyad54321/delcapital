package com.del.app.repository;

import com.del.app.entity.TaskRequestHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRequestHistoryRepository extends JpaRepository<TaskRequestHistory,Long> {
}
