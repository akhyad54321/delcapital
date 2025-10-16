package com.del.app.repository;

import com.del.app.entity.PortLoanError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortLoanErrorRepository extends JpaRepository<PortLoanError,Long>, JpaSpecificationExecutor<PortLoanError> {
    PortLoanError findByLenderIdAndPortfolioNameAndPortfolioNumber(String lenderId, String portfolioName, String portfolioNumber);
    Boolean existsByLenderIdAndPortfolioNameAndPortfolioNumber(String lenderId, String portfolioName, String portfolioNumber);
    void deleteByLenderIdAndPortfolioNameAndPortfolioNumber(String lenderId, String portfolioName, String portfolioNumber);
    List<PortLoanError> findByPortfolioDetailsIdAndUploadErrorType(Long portfolioDetailsId, UploadErrorType uploadErrorType);

}
