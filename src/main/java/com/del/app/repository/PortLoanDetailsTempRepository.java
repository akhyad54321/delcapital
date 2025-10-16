package com.del.app.repository;

import com.del.app.entity.PortLoanDetailsTemp;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PortLoanDetailsTempRepository extends JpaRepository<PortLoanDetailsTemp, Long> {

//    @Query("SELECT p FROM PortLoanDetailsTemp p where p.portfolioName = :portfolioName and p.portfolioNumber = :portfolioNumber and p.portfolioVersion = :portfolioVersion")
//    List<PortLoanDetailTempIds> findAllByPortfolioNameAndPortfolioNumberAndPortfolioVersion(@Param("portfolioName") String portfolioName,
//                                                                                            @Param("portfolioNumber") String portfolioNumber,
//                                                                                            @Param("portfolioVersion") BigDecimal portfolioVersion);

    @Query(value = "SELECT p.id FROM port_loan_details_temp p where p.portfolio_details_id = :portfolioDetailsId", nativeQuery = true)
    List<Long> findAllByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    Boolean existsByPortfolioNameAndLenderIdAndLoanDetailSaved(String portfolioName, String lenderId, Boolean loanDetailsSaved);
    @Modifying
    @Transactional
    @Query("UPDATE PortLoanDetailsTemp e SET e.loanDetailSaved = :loanDetailSaved WHERE e.id = :portLoanDetailsTempId")
    void updateLoanDetailSavedById(@Param("loanDetailSaved") Boolean loanDetailSaved, @Param("portLoanDetailsTempId") Long portLoanDetailsTempId);

    @Query("SELECT pld FROM PortLoanDetailsTemp pld WHERE pld.lenderId= :lenderId AND pld.portfolioName= :portfolioName")
    PortLoanDetailsTemp findByPortfolioNameAndLenderId(@Param("portfolioName") String portfolioName, @Param("lenderId") String lenderId);

}