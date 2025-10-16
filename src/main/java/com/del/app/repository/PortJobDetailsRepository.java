package com.del.app.repository;

import com.del.app.entity.PortJobDetails;
import com.del.app.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PortJobDetailsRepository extends JpaRepository<PortJobDetails, Long> , JpaSpecificationExecutor<PortJobDetails> {

    List<PortJobDetails> findAllByCreatedByAndJobStatus(String username, JobStatus jobStatus);

    PortJobDetails findByPortfolioDetailsId(Long portfolioDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfSuccessAccounts = :noOfSuccessAccounts, p.noOfErrorAccounts = :noOfErrorAccounts, p.jobStatus = :jobStatus WHERE p.id = :portJobDetailsId")
    void updatePortJobDetails(@Param("noOfSuccessAccounts") Long noOfSuccessAccounts, @Param("noOfErrorAccounts") Long noOfErrorAccounts,
                              @Param("jobStatus") JobStatus jobStatus, @Param("portJobDetailsId") Long portJobDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.jobStatus = :jobStatus WHERE p.portfolioDetailsId = :portfolioDetailsId")
    void updatePortJobStatus(@Param("jobStatus") JobStatus jobStatus, @Param("portfolioDetailsId") Long portfolioDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfSuccessAccounts = p.noOfSuccessAccounts + 1 WHERE p.portfolioDetailsId = :portfolioDetailsId and p.id = :portJobDetailsId")
    void updatePortJobDetailsSuccessRecordByPortJobDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId, @Param("portJobDetailsId") Long portJobDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfErrorAccounts = p.noOfErrorAccounts + 1 WHERE p.portfolioDetailsId = :portfolioDetailsId and p.id = :portJobDetailsId")
    void updatePortJobDetailsErrorRecordByPortJobDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId, @Param("portJobDetailsId") Long portJobDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfDuplicateAccounts = p.noOfDuplicateAccounts + 1 WHERE p.portfolioDetailsId = :portfolioDetailsId")
    void updatePortJobDetailsDuplicateRecord(@Param("portfolioDetailsId") Long portfolioDetailsId);

    @Modifying
    @Transactional
    @Query("DELETE from PortJobDetails where portfolioDetailsId = :portfolioDetailsId")
    void deleteByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfSuspenseRecords = p.noOfSuspenseRecords + 1 WHERE p.portfolioDetailsId = :portfolioDetailsId")
    void updatePortJobDetailsSuspenseRecord(@Param("portfolioDetailsId") Long portfolioDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.jobStatus = :jobStatus WHERE p.paymentDetailsId = :paymentDetailsId")
    void updatePortJobStatusByPaymentDetailsId(@Param("jobStatus") JobStatus jobStatus, @Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfSuccessAccounts = p.noOfSuccessAccounts + 1 WHERE p.paymentDetailsId = :paymentDetailsId")
    void updatePortJobDetailsSuccessRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfErrorAccounts = p.noOfErrorAccounts + 1 WHERE p.paymentDetailsId = :paymentDetailsId")
    void updatePortJobDetailsErrorRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfDuplicateAccounts = p.noOfDuplicateAccounts + 1 WHERE p.paymentDetailsId = :paymentDetailsId")
    void updatePortJobDetailsDuplicateRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PortJobDetails p SET p.noOfSuspenseRecords = p.noOfSuspenseRecords + 1 WHERE p.paymentDetailsId = :paymentDetailsId")
    void updatePortJobDetailsSuspenseRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Query(value = "SELECT MAX(CAST(SUBSTRING(p.version, 2) AS DECIMAL(10,2))) FROM PortJobDetails p WHERE p.portfolioName = :portfolioName AND p.portfolioNumber = :portfolioNumber", nativeQuery = true)
    String fetchMaxVersionNameByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Query("SELECT p.templateId FROM PortJobDetails p WHERE p.id = :portJobDetailsId")
    Long findTemplateIdById(@Param("portJobDetailsId") Long portJobDetailsId);
}
