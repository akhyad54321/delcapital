package com.del.app.repository;

import com.del.app.entity.Bank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankRepository extends JpaRepository<Bank, String> {
    boolean existsByBankName(String bankName);

    List<Bank> findAllByIsActive(Boolean isActive);

    Bank findByBankName(String bankName);
}
