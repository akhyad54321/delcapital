package com.del.app.repository;

import com.del.app.entity.UpdateLoanDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UpdateLoanDetailsRepository extends JpaRepository<UpdateLoanDetails,Long> {
    UpdateLoanDetails findByDelRequestNumber(String delRequestNumber);
}
