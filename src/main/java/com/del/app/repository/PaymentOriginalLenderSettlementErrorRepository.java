package com.del.app.repository;

import com.del.app.entity.PaymentOriginalLenderSettlementError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentOriginalLenderSettlementErrorRepository extends JpaRepository<PaymentOriginalLenderSettlementError,String>, JpaSpecificationExecutor<PaymentOriginalLenderSettlementError> {
    List<PaymentOriginalLenderSettlementError> findByPaymentDetailsIdAndUploadErrorType(Long paymentDetailsId, UploadErrorType uploadErrorType);


}
