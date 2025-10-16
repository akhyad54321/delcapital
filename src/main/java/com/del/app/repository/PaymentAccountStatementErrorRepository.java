package com.del.app.repository;

import com.del.app.entity.PaymentAccountStatementError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentAccountStatementErrorRepository extends JpaRepository<PaymentAccountStatementError,String>, JpaSpecificationExecutor<PaymentAccountStatementError> {
    List<PaymentAccountStatementError> findByPaymentDetailsIdAndUploadErrorType(Long paymentDetailsId, UploadErrorType uploadErrorType);

}