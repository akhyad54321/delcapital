package com.del.app.repository;

import com.del.app.entity.PaymentGateway;
import com.del.app.entity.PaymentOriginalLenderSettlement;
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
public interface PaymentOriginalLenderSettlementRepository extends JpaRepository<PaymentOriginalLenderSettlement, String>, JpaSpecificationExecutor<PaymentOriginalLenderSettlement> {

    @Query("SELECT p FROM PaymentOriginalLenderSettlement p WHERE p.lenderSettlementDate = :date AND p.isReconciled = false AND p.paymentStatus IN :paymentStatusList")
    List<PaymentOriginalLenderSettlement> findByDateAndBooleanAndEnum(Date date, List<PaymentStatus> paymentStatusList);
    List<PaymentOriginalLenderSettlement> findAllByIsReconciledAndPaymentDetailsIdInAndPaymentStatusIn(Boolean isReconciled,List<Long> paymentDetailsList,List<PaymentStatus> paymentStatusList);

    List<PaymentOriginalLenderSettlement> findAllByIsReconciledAndPaymentDetailsIdIn(Boolean isReconciled,List<Long> paymentDetailsList);

    @Query("SELECT CASE WHEN COUNT(pdt) > 0 THEN true ELSE false END FROM PaymentOriginalLenderSettlement pdt WHERE pdt.lenderSettlementUtr = :lenderSettlementUtr")
    Boolean existsByLenderSettlementUtr(@Param("lenderSettlementUtr") String lenderSettlementUtr);

    @Modifying
    @Transactional
    @Query("DELETE from PaymentOriginalLenderSettlement where paymentDetailsId = :paymentDetailsId")
    void deleteByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);

    PaymentOriginalLenderSettlement findByLenderSettlementUtr(String lenderSettlementUtr);

    @Query("SELECT DISTINCT (pas.paymentDetailsId) FROM PaymentOriginalLenderSettlement pas where TO_CHAR(pas.creationDate, 'YYYY-MM-DD') LIKE '%' || :creationDate || '%'")
    Long findPaymentDetailsIdByCreationDate(@Param("creationDate") String creationDate);
}
