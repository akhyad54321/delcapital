package com.del.app.repository;

import com.del.app.entity.PortLoanAssigneeJobDetails;
import com.del.app.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PortLoanAssigneeJobDetailsRepository  extends JpaRepository<PortLoanAssigneeJobDetails,Long> {

    @Modifying
    @Transactional
    @Query("UPDATE PortLoanAssigneeJobDetails p SET p.jobStatus = :jobStatus WHERE p.id = :id")
    void updatePortLoanAssigneeJobDetails(@Param("id") Long id, @Param("jobStatus") JobStatus jobStatus);

    PortLoanAssigneeJobDetails findByMasterPortfolioIdAndJobStatusInAndDisplayStatus(Long masterPortfolioId, List<JobStatus> jobStatusList,
                                                                                     Boolean displayStatus);

    Boolean existsByMasterPortfolioIdAndJobStatusInAndDisplayStatus(Long masterPortfolioId, List<JobStatus> jobStatusList,
                                                                                     Boolean displayStatus);
}
