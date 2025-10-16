package com.del.app.repository;

import com.del.app.entity.PortLoanDetailsInfo;
import com.del.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface PortLoanDetailsInfoRepository extends JpaRepository<PortLoanDetailsInfo, Long>, JpaSpecificationExecutor<PortLoanDetailsInfo> {

    PortLoanDetailsInfo findByPortLoanDetailsId(Long portLoanDetailsId);

    @Modifying
    @Transactional
    @Query("DELETE from PortLoanDetailsInfo where portfolioDetailsId = :portfolioDetailsId")
    void deleteByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);
    @Query("SELECT COUNT(*) FROM PortLoanDetailsInfo pldi WHERE pldi.nocSent =:nocSent AND (:portfolioName IS NULL OR pldi.portfolioName = :portfolioName) AND (:portfolioNumber IS NULL OR pldi.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pldi.lastModifiedDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pldi.lastModifiedDate) <= :toDate)" +
            "AND pldi.portLoanDetailsId IN (SELECT pla.portLoanDetailsId FROM PortLoanAssignee pla WHERE pla.assignToUserId =:userId) ")
    Long countOfNocSentByUserId(@Param("userId") Long userId, @Param("nocSent") Boolean nocSent, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate,
                                @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);
    @Query("SELECT pldi.borrowersName FROM PortLoanDetailsInfo pldi WHERE pldi.portLoanDetailsId =:portLoanDetailsId")
    String findBorrowersNameByPortLoanDetailsId(@Param("portLoanDetailsId")Long portLoanDetailsId);
    @Query("SELECT pldi.dpd FROM PortLoanDetailsInfo pldi WHERE pldi.portLoanDetailsId =:portLoanDetailsId")
    Long findDpdByPortLoanDetailsId(@Param("portLoanDetailsId")Long portLoanDetailsId);
    @Query("SELECT COALESCE(SUM(COALESCE(pldi.totalOutstandingOnTakeoverDate, 0)), 0) FROM PortLoanDetailsInfo pldi WHERE pldi.portLoanDetailsId IN (SELECT pld.id FROM PortLoanDetails pld WHERE pld.id IN :portLoanDetailsId AND pld.isActive = true)")
    BigDecimal sumOfTotalOutstandingOnTakeoverDateInPortLoanDetailsId(@Param("portLoanDetailsId") List<Long> portLoanDetailsIds);
    @Query("SELECT DISTINCT(u) FROM PortLoanDetailsInfo pldi JOIN User u ON CAST(pldi.lastModifiedBy as java.lang.Long)=u.id " +
            "WHERE pldi.ownershipIndicator='5' AND pldi.portfolioNumber=:portfolioNumber AND pldi.portfolioName=:portfolioName")
    List<User> fetchLastModifiedUserDetailsOfDeceased(@Param("portfolioNumber") String portfolioNumber, @Param("portfolioName") String portfolioName);
}