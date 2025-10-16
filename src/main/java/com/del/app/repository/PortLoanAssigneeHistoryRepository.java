package com.del.app.repository;

import com.del.app.entity.PortLoanAssigneeHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PortLoanAssigneeHistoryRepository extends JpaRepository<PortLoanAssigneeHistory,Long> , JpaSpecificationExecutor<PortLoanAssigneeHistory> {


}
