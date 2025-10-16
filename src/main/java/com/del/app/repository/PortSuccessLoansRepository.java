package com.del.app.repository;

import com.del.app.entity.PortSuccessLoans;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface PortSuccessLoansRepository extends JpaRepository<PortSuccessLoans,Long> {
    Page<PortSuccessLoans> findAllByPortJobDetailsId(Long id, Pageable pageable);

    @Query("SELECT psl FROM PortSuccessLoans psl WHERE psl.portJobDetailsId = :portJobDetailsId " +
            "AND (psl.loanDetailSaved IS NULL OR psl.loanDetailSaved = FALSE)")
    Page<PortSuccessLoans> findAllByPortJobDetailsIdAndLoanDetailSavedIsNullOrLoanDetailSavedIsFalse(Long portJobDetailsId, Pageable pageable);

    @Query("SELECT psl FROM PortSuccessLoans psl WHERE psl.portJobDetailsId = :portJobDetailsId " +
            "AND (psl.loanDetailSaved IS NULL OR psl.loanDetailSaved = FALSE)")
    List<PortSuccessLoans> findAllByPortJobDetailsIdAndLoanDetailSavedIsNullOrLoanDetailSavedIsFalse(Long portJobDetailsId);

    @Query("SELECT psl FROM PortSuccessLoans psl WHERE psl.portfolioName = :portfolioName AND psl.portfolioNumber = :portfolioNumber " +
            "AND psl.portfolioVersion = :portfolioVersion AND psl.isActive = :isActive AND (psl.loanDetailSaved IS NULL OR psl.loanDetailSaved = FALSE)")
    Page<PortSuccessLoans> findAllByPortfolioNameAndPortfolioNumberAndPortfolioVersionAndIsActive(@Param("portfolioName") String portfolioName,
                                                                                                  @Param("portfolioNumber") String portfolioNumber,
                                                                                                  @Param("portfolioVersion") BigDecimal portfolioVersion,
                                                                                                  @Param("isActive") Boolean isActive, Pageable pageable);
}
