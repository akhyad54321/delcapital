package com.del.app.repository;

import com.del.app.entity.PortfolioApproval;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Repository
public interface PortfolioApprovalRepository extends JpaRepository<PortfolioApproval, Long>, JpaSpecificationExecutor<PortfolioApproval> {
    PortfolioApproval findByPortfolioDetailsId(Long portfolioDetailsId);

    PortfolioApproval findByDelRequestNumber(String delRequestNumber);

    @Query(value = "SELECT CASE WHEN COUNT(pa.id) > 0 THEN true ELSE false END FROM portfolio_approval pa " +
            "INNER JOIN portfolio_details pd ON pa.portfolio_details_id = pd.id " +
            "WHERE pd.portfolio_name = :portfolioName AND pd.portfolio_number = :portfolioNumber " +
            "AND ((pa.upload_status = 'INPROGRESS' AND pa.status = 'PENDING') " +
            "OR (pa.upload_status = 'INPROGRESS' AND pa.status = 'APPROVED') " +
            "OR (pa.upload_status = 'COMPLETED' AND pa.status = 'PENDING'))",
            nativeQuery = true)
    boolean isPendingStatusExistsByPortfolioNameNumber(@Param("portfolioName") String portfolioName,
                                                       @Param("portfolioNumber") String portfolioNumber);

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioApproval e SET e.delRequestNumber = :delRequestNumber WHERE e.portfolioDetailsId = :portfolioDetailsId")
    void updateDelRequestNumberByPortfolioDetailsId(@Param("delRequestNumber") String delRequestNumber, @Param("portfolioDetailsId") Long portfolioDetailsId);


    @Modifying
    @Transactional
    @Query("UPDATE PortfolioApproval e SET e.status = :approvalStatus WHERE e.delRequestNumber = :delRequestNumber")
    void updateStatusByDelRequestNumber(@Param("approvalStatus") ApprovalStatus approvalStatus, @Param("delRequestNumber") String delRequestNumber);

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioApproval e SET e.uploadStatus = :jobStatus WHERE e.delRequestNumber = :delRequestNumber")
    void updateUploadStatusByDelRequestNumber(@Param("jobStatus") JobStatus jobStatus, @Param("delRequestNumber") String delRequestNumber);

}
