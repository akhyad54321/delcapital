package com.del.app.repository;

import com.del.app.entity.PaymentAccountStatement;
import com.del.app.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentAccountStatementRepository extends JpaRepository<PaymentAccountStatement, String>, JpaSpecificationExecutor<PaymentAccountStatement> {
    @Query("SELECT CASE WHEN COUNT(pg) > 0 THEN true ELSE false END FROM PaymentAccountStatement pg WHERE pg.chequeOrReferenceNumber = :chequeOrReferenceNumber")
    Boolean existsByChequeOrReferenceNumber(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber);
    List<PaymentAccountStatement> findAllByIsReconciledFalse();
    List<PaymentAccountStatement> findAllByValueDateAndIsReconciledFalse(Date date);
    @Modifying
    @Transactional
    @Query("DELETE from PaymentAccountStatement where paymentDetailsId = :paymentDetailsId")
    void deleteByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    Page<PaymentAccountStatement> findAllByPaymentDetailsId(Long paymentDetailsId, Pageable pageable);
    List<PaymentAccountStatement> findAllByPaymentDetailsIdIn(List<Long> paymentDetailsId);
    @Query("SELECT p from PaymentAccountStatement p WHERE p.chequeOrReferenceNumber = :chequeOrReferenceNumber")
   Optional<PaymentAccountStatement> findByChequeOrReferenceNumber(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber);
    List<PaymentAccountStatement> findAllByIsReconciledAndPaymentDetailsIdIn(Boolean isReconciled,List<Long> paymentDetailsId);
    List<PaymentAccountStatement> findAllByIsReconciledAndPaymentDetailsIdInAndPaymentStatusIn(Boolean isReconciled,List<Long> paymentDetailsList,List<PaymentStatus> paymentStatusList);
    @Query("SELECT COUNT(ps) FROM PaymentAccountStatement ps WHERE ps.paymentStatus IN :paymentStatus")
    Long getCountByPaymentStatus(@Param("paymentStatus") List<PaymentStatus> paymentStatusList);

    @Query("SELECT CASE WHEN COUNT(pg) > 0 THEN true ELSE false END FROM PaymentAccountStatement pg WHERE pg.chequeOrReferenceNumber = :chequeOrReferenceNumber AND pg.depositAmount =:depositAmount AND pg.valueDate =:valueDate AND pg.isReconciled =:isReconciled")
    Boolean existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber, @Param("depositAmount") BigDecimal depositAmount,@Param("valueDate")Date valueDate ,@Param("isReconciled") Boolean isReconciled);
    @Query("SELECT DISTINCT (pas.paymentDetailsId) FROM PaymentAccountStatement pas where TO_CHAR(pas.creationDate, 'YYYY-MM-DD') LIKE '%' || :creationDate || '%'")
    Long findPaymentDetailsIdByCreationDate(@Param("creationDate") String creationDate);

    @Query("SELECT pg FROM PaymentAccountStatement pg WHERE pg.chequeOrReferenceNumber = :chequeOrReferenceNumber AND pg.valueDate =:valueDate AND pg.isReconciled =:isReconciled")
    Optional<PaymentAccountStatement> findByChequeOrReferenceNumberAndValueDateAndIsReconcile(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber,@Param("valueDate") Date valueDate,@Param("isReconciled") Boolean isReconciled);

    @Query("SELECT pg FROM PaymentAccountStatement pg WHERE pg.chequeOrReferenceNumber = :chequeOrReferenceNumber AND pg.isReconciled =:isReconciled")
    Optional<PaymentAccountStatement> findByChequeOrReferenceNumberAndIsReconcile(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber,@Param("isReconciled") Boolean isReconciled);
    
}
