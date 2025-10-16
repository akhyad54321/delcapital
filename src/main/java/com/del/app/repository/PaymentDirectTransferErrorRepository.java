package com.del.app.repository;

import com.del.app.entity.PaymentDirectTransferError;
import com.del.app.entity.PortLoanError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentDirectTransferErrorRepository extends JpaRepository<PaymentDirectTransferError, String>, JpaSpecificationExecutor<PaymentDirectTransferError> {
    List<PaymentDirectTransferError> findByPaymentDetailsIdAndUploadErrorType(Long paymentDetailsId, UploadErrorType uploadErrorType);

}
