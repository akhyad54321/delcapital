package com.del.app.repository;

import com.del.app.entity.PaymentDirectTransferRequest;
import com.del.app.entity.PaymentLedgerTransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentLedgerTransferRequestRepository extends JpaRepository<PaymentLedgerTransferRequest,String> {

    @Query("SELECT pg FROM PaymentLedgerTransferRequest pg WHERE pg.accountStatementId = :accountStatementId")
    List<PaymentLedgerTransferRequest> findByAccountStatementId(@Param("accountStatementId") String accountStatementId);

    Optional<PaymentDirectTransferRequest> findByDelRequestNumber(String delRequestNumber);
}
