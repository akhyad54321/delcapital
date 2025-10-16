package com.del.app.repository;

import com.del.app.entity.PortLoanDocDetailsError;
import com.del.app.entity.PortLoanError;
import com.del.app.enums.UploadErrorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortLoanDocDetailsErrorRepository extends JpaRepository<PortLoanDocDetailsError,String>, JpaSpecificationExecutor<PortLoanDocDetailsError> {

    List<PortLoanDocDetailsError> findByPortfolioDetailsIdAndUploadErrorType(Long portJobDetailsId, UploadErrorType uploadErrorType);
}
