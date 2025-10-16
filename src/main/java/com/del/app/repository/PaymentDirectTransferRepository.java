package com.del.app.repository;

import com.del.app.entity.PaymentDirectTransfer;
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
public interface PaymentDirectTransferRepository extends JpaRepository<PaymentDirectTransfer, String>, JpaSpecificationExecutor<PaymentDirectTransfer> {
    //List<PaymentDirectTransfer> findAllByValueDateAndIsReconciledFalseAndIsSuspiciousFalse(Date date);

    @Query("SELECT p FROM PaymentDirectTransfer p WHERE p.valueDate = :date AND p.isReconciled = false AND p.paymentStatus IN :paymentStatusList")
    List<PaymentDirectTransfer> findByDateAndBooleanAndEnum(Date date, List<PaymentStatus> paymentStatusList);


    @Query("SELECT CASE WHEN COUNT(pdt) > 0 THEN true ELSE false END FROM PaymentDirectTransfer pdt WHERE pdt.chequeOrReferenceNumber = :chequeOrReferenceNumber")
    Boolean existsByChequeOrReferenceNumber(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber);
    @Modifying
    @Transactional
    @Query("DELETE from PaymentDirectTransfer where paymentDetailsId = :paymentDetailsId")
    void deleteByPaymentDetailsId(@Param("paymentDetailsId") Long paymentDetailsId);
    @Query("SELECT pdt FROM PaymentDirectTransfer pdt WHERE pdt.chequeOrReferenceNumber = :chequeOrReferenceNumber")
    PaymentDirectTransfer findByChequeOrReferenceNumber(@Param("chequeOrReferenceNumber")String chequeOrReferenceNumber);


}
