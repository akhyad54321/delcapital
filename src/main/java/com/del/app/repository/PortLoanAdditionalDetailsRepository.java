package com.del.app.repository;

import com.del.app.entity.AdditionalColumns;
import com.del.app.entity.PortLoanAdditionalDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

public interface PortLoanAdditionalDetailsRepository extends JpaRepository<PortLoanAdditionalDetails,Long> {
    Optional<PortLoanAdditionalDetails> findByDelLoanId(String delLoanId);
    boolean existsByDelLoanId(String delLoanId);

    @Query("SELECT plad FROM PortLoanAdditionalDetails plad WHERE plad.delLoanId =:delLoanId")
    PortLoanAdditionalDetails fetchAdditionalColumnsByDelLoanId(@Param("delLoanId") String delLoanId);
}
