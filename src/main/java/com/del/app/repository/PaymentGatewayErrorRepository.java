package com.del.app.repository;

import com.del.app.entity.PaymentGatewayError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentGatewayErrorRepository extends JpaRepository<PaymentGatewayError,String>, JpaSpecificationExecutor<PaymentGatewayError> {
    List<PaymentGatewayError> findByPaymentDetailsIdAndUploadErrorType(Long paymentDetailsId, UploadErrorType uploadErrorType);

}
