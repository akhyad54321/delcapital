package com.del.app.repository;

import com.del.app.entity.PaymentDirectTransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentDirectTransferRequestRepository extends JpaRepository<PaymentDirectTransferRequest,Long> {
    @Query(value = "SELECT * FROM payment_direct_transfer_request pd WHERE pd.cheque_or_reference_number =:chequeOrReferenceNumber",nativeQuery = true)
    List<PaymentDirectTransferRequest> findByChequeOrReferenceNumber(@Param("chequeOrReferenceNumber") String chequeOrReferenceNumber);

    Optional<PaymentDirectTransferRequest> findByDelRequestNumber(String delRequestNumber);
}
