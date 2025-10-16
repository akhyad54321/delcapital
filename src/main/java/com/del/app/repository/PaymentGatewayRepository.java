package com.del.app.repository;

import com.del.app.entity.PaymentGateway;
import com.del.app.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentGatewayRepository extends JpaRepository<PaymentGateway, String>, JpaSpecificationExecutor<PaymentGateway> {

    @Query("SELECT p FROM PaymentGateway p WHERE p.settlementDate = :settlementDate AND p.isReconciled = false AND p.paymentStatus IN :paymentStatusList")
    List<PaymentGateway> findBySettlementDateAndBooleanAndEnum(Date settlementDate, List<PaymentStatus> paymentStatusList);

    List<PaymentGateway> findAllByIsReconciledAndPaymentDetailsIdInAndPaymentStatusIn(Boolean isReconciled,List<Long> paymentDetailsList,List<PaymentStatus> paymentStatusList);
    List<PaymentGateway> findAllByIsReconciledAndPaymentDetailsIdIn(Boolean isReconciled,List<Long> paymentDetailsList);

    @Query("SELECT CASE WHEN COUNT(pg) > 0 THEN true ELSE false END FROM PaymentGateway pg WHERE pg.paymentReferenceId = :paymentReferenceId")
    Boolean existsByPaymentReferenceId(@Param("paymentReferenceId") String paymentReferenceId);

    Boolean existsBySettlementUtr(String settlementUtr);

    @Modifying
    @Transactional
    @Query("DELETE from PaymentGateway where paymentDetailsId = :paymentDetailsId")
    void deleteByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);
    Optional<PaymentGateway> findByPaymentDetailsId(Long paymentDetailsId);
    PaymentGateway findByPaymentReferenceId(String paymentReferenceId);

    @Query("SELECT DISTINCT (pas.paymentDetailsId) FROM PaymentGateway pas where TO_CHAR(pas.creationDate, 'YYYY-MM-DD') LIKE '%' || :creationDate || '%'")
    Long findPaymentDetailsIdByCreationDate(@Param("creationDate") String creationDate);
}