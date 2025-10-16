package com.del.app.repository;

import com.del.app.entity.MyTask;
import com.del.app.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface MyTaskRepository extends JpaRepository<MyTask,Long>, JpaSpecificationExecutor<MyTask>{
    Optional<MyTask> findTopByOrderByCreationDateDesc();

    Optional<MyTask> findByTaskNumber(String taskNumber);

    Optional<MyTask> findByTaskNumberAndTaskStatus(String taskNumber, TaskStatus taskStatus);

    @Query("SELECT DISTINCT mt.assignedTo FROM MyTask mt")
    List<Long> findDistinctByAssignedTo();
}
