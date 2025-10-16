package com.del.app.repository;

import com.del.app.entity.PortLoanAdditionalDetails;
import com.del.app.entity.PortLoanAdditionalDetailsTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PortLoanAdditionalDetailsTempRepository extends JpaRepository<PortLoanAdditionalDetailsTemp,Long>{

    Optional<PortLoanAdditionalDetailsTemp> findByDelLoanId(String delLoanId);

    Optional<PortLoanAdditionalDetailsTemp> findByPortLoanDetailsTempId(Long portLoanDetailsTempId);

    @Modifying
    @Transactional
    @Query("UPDATE PortLoanAdditionalDetailsTemp e SET e.loanDetailSaved = :loanDetailSaved WHERE e.portLoanDetailsTempId = :portLoanDetailsTempId")
    void updateLoanDetailSavedById(@Param("loanDetailSaved") Boolean loanDetailSaved, @Param("portLoanDetailsTempId") Long portLoanDetailsTempId);

}
