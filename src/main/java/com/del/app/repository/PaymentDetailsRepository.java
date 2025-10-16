package com.del.app.repository;

import com.del.app.entity.PaymentDetails;
import com.del.app.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Date;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Repository
public interface PaymentDetailsRepository extends JpaRepository<PaymentDetails ,Long>, JpaSpecificationExecutor<PaymentDetails> {
    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails pd SET pd.noOfSuccessRecords = :noOfSuccessRecords WHERE pd.id = :paymentDetailsId")
    void updateNoOfSuccessRecords(@Param("paymentDetailsId") Long paymentDetailsId, @Param("noOfSuccessRecords") Long noOfSuccessRecords);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails pd SET pd.noOfErrorAccounts = pd.noOfErrorAccounts + 1 WHERE pd.id = :paymentDetailsId")
    void updateErrorRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails p SET p.jobStatus = :jobStatus WHERE p.id = :paymentDetailsId")
    void updateStatusByPaymentDetailsId(@Param("jobStatus") JobStatus jobStatus, @Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails p SET p.noOfSuspenseRecords = p.noOfSuspenseRecords + 1 WHERE p.id = :paymentDetailsId")
    void updateSuspenseRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);
    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails pd SET pd.noOfErrorAccounts = :errorCount  WHERE pd.id = :paymentDetailsId")
    void updateErrorRecordCountByPaymentDetailsId(@Param("errorCount") Long errorCount, @Param("paymentDetailsId") Long paymentDetailsId);
    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails pd SET pd.noOfDuplicateAccounts = :duplicateCount  WHERE pd.id = :paymentDetailsId")
    void updateDuplicateRecordCountByPaymentDetailsId(@Param("duplicateCount") Long errorCount, @Param("paymentDetailsId") Long paymentDetailsId);
    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails pd SET pd.noOfSuccessRecords = :successCount  WHERE pd.id = :paymentDetailsId")
    void updateSuccessRecordsByPaymentDetailsId(@Param("successCount") Long successCount, @Param("paymentDetailsId") Long paymentDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentDetails p SET p.noOfDuplicateAccounts = p.noOfDuplicateAccounts + 1 WHERE p.id = :paymentDetailsId")
    void updateDuplicateRecordByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    @Query("SELECT pd FROM PaymentDetails pd WHERE TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    List<PaymentDetails> findByCreationDate(@Param("date") LocalDate date);

    @Query("SELECT pd FROM PaymentDetails pd WHERE pd.creationDate BETWEEN :startDate AND :endDate")
    List<PaymentDetails> findByCreationDate(@Param("startDate") Date startDate, @Param("endDate") Date endDate);


    @Query("SELECT pd.totalAccounts FROM PaymentDetails pd WHERE pd.createdBy = :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findtotalAccountsByTemplateId(@Param("createdBy") String createdBy, @Param("templateId") Long templateId, @Param("date") String date);

    @Query("SELECT pd.noOfSuccessRecords FROM PaymentDetails pd WHERE pd.createdBy = :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findSuccessAccountsByTemplateId(@Param("createdBy") String createdBy, @Param("templateId") Long templateId, @Param("date")String date);

    @Query("SELECT pd.noOfErrorAccounts FROM PaymentDetails pd WHERE pd.createdBy = :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findErrorAccountsByTemplateId(@Param("createdBy") String createdBy, @Param("templateId") Long templateId, @Param("date")String date);

    @Query("SELECT pd.noOfDuplicateAccounts FROM PaymentDetails pd WHERE pd.createdBy = :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findDuplicateAccountsByTemplateId(@Param("createdBy") String createdBy, @Param("templateId") Long templateId, @Param("date")String date);

    @Query("SELECT SUM(pd.totalAccounts) FROM PaymentDetails pd WHERE pd.createdBy IN :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findPaymentGatewayTotalAccountsByTemplateId(@Param("createdBy")Set<String> createdBy, @Param("templateId") Long templateId, @Param("date")String date);

    @Query("SELECT SUM(pd.noOfSuccessRecords) FROM PaymentDetails pd WHERE pd.createdBy IN :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findPaymentGatewaySuccessAccountsByTemplateId(@Param("createdBy") Set<String> createdBy, @Param("templateId") Long templateId, @Param("date") String date);

    @Query("SELECT SUM(pd.noOfErrorAccounts) FROM PaymentDetails pd WHERE pd.createdBy IN :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'")
    Long findPaymentGatewayErrorAccountsByTemplateId(@Param("createdBy") Set<String> createdBy, @Param("templateId") Long templateId, @Param("date") String date);

    @Query("SELECT SUM(pd.noOfDuplicateAccounts) FROM PaymentDetails pd WHERE pd.createdBy IN :createdBy AND pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :date || '%'"   )
    Long findPaymentGatewayDuplicateAccountsByTemplateId(@Param("createdBy") Set<String> createdBy, @Param("templateId") Long templateId, @Param("date") String date);
    @Query("SELECT DISTINCT(pd.id) FROM PaymentDetails pd where pd.templateId = :templateId AND TO_CHAR(pd.creationDate, 'YYYY-MM-DD') LIKE '%' || :creationDate || '%'")
    Long findIdByCreationDateAndTemplateId(@Param("templateId") Long templateId,@Param("creationDate") String creationDate);
}
