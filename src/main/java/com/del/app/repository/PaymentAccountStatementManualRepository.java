package com.del.app.repository;

import com.del.app.entity.PaymentAccountStatementManual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentAccountStatementManualRepository extends JpaRepository<PaymentAccountStatementManual,String> {
}