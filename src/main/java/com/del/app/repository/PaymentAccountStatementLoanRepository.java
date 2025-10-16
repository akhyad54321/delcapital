package com.del.app.repository;

import com.del.app.entity.PaymentAccountStatementLoan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentAccountStatementLoanRepository extends JpaRepository<PaymentAccountStatementLoan,String> {
}