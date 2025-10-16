package com.del.app.repository;

import com.del.app.entity.PortLoanDocDetails;
import com.del.app.entity.PortSuccessLoans;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface PortLoanDocDetailsRepository extends JpaRepository<PortLoanDocDetails,String> {
    @Modifying
    @Transactional
    @Query("DELETE from PortLoanDocDetails where portfolioDetailsId = :portfolioDetailsId")
    void deleteByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    Page<PortLoanDocDetails> findAllByPortJobDetailsId(Long portJobDetailsId, Pageable pageable);

}
