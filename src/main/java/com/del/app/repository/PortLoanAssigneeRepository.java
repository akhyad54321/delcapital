package com.del.app.repository;

import com.del.app.entity.PortLoanAssignee;
import com.del.app.enums.LoanStatus;
import org.springframework.data.jpa.domain.Specification;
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
import java.util.Optional;
import java.util.Set;

@Repository
public interface PortLoanAssigneeRepository extends JpaRepository<PortLoanAssignee, Long> , JpaSpecificationExecutor<PortLoanAssignee> {

    Optional<PortLoanAssignee> findByPortLoanDetailsId(Long portLoanDetailsId);

    List<PortLoanAssignee> findByAssignToUserId(Long userId);
    List<PortLoanAssignee> findByAssignByUserId(Long userId);

    Optional<PortLoanAssignee> findByAssignByUserIdAndPortLoanDetailsId(Long userId,Long portLoanDetailsId);

    @Modifying
    @Query("DELETE FROM PortLoanAssignee a WHERE a.portLoanDetailsId = :portLoanDetailsId AND a.assignToUserId = :assignToUserId")
    Integer deleteByPortLoanDetailsIdAndAssignToUserId(@Param("portLoanDetailsId") Long portLoanDetailsId, @Param("assignToUserId") Long assignToUserId);

    @Modifying
    @Transactional
    @Query("DELETE FROM PortLoanAssignee a WHERE a.portLoanDetailsId = :portLoanDetailsId")
    Integer deleteByPortLoanDetailsId(@Param("portLoanDetailsId") Long portLoanDetailsId);
    @Query("SELECT DISTINCT (a.assignToUserId) FROM PortLoanAssignee a")
    List<Long> findAllAssignedToUserId();

    @Query("SELECT DISTINCT(pla.assignToUserId) FROM PortLoanAssignee pla WHERE pla.assignToUserId IN :userId AND pla.portfolioName = :portfolioName AND pla.portfolioNumber =:portfolioNumber")
    List<Long> fetchAllAssignToUserIdInUserIdList(@Param("userId") Set<Long> userId,@Param("portfolioName")String  portfolioName,@Param("portfolioNumber")String  portfolioNumber);

    Long countByAssignByUserIdAndPortfolioNameAndPortfolioNumber(Long userId, String portfolioName, String portfolioNumber);
    Long countByAssignToUserIdAndPortfolioNameAndPortfolioNumber(Long userId, String portfolioName, String portfolioNumber);
    Long countByAssignToUserIdInAndPortfolioNameAndPortfolioNumber(List<Long> userIds, String portfolioName, String portfolioNumber);

    @Query("SELECT pla.assignToUserId FROM PortLoanAssignee pla WHERE pla.portLoanDetailsId =:portLoanDetailsId")
    Long findAssignToUserIdByPortLoanDetailsId(Long portLoanDetailsId);

    Long countByPortfolioNameAndPortfolioNumber(String portfolioName, String portfolioNumber);
    @Query("SELECT pla FROM PortLoanAssignee pla WHERE pla.assignToUserId IN :userIdSet")
    List<PortLoanAssignee> findAllByAssignToUserId(@Param("userIdSet") Set<Long> userIdSet);
    @Query(value = "select portfolio_name from port_loan_assignee pla where pla.assign_to_user_id IN :userIdSet group by pla.portfolio_name",nativeQuery = true)
    List<String> findAllDistByAssignToUserId(@Param("userIdSet") Set<Long> userIdSet);

    @Query("SELECT COUNT(*) FROM PortLoanAssignee pla WHERE pla.assignToUserId = :userId AND pla.portLoanDetailsId IN (SELECT pld.id FROM PortLoanDetails pld WHERE pld.loanStatus =:loanStatus AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.lastModifiedDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.lastModifiedDate) <= :toDate))")
    Long countOfClosedAccountsByUserId(@Param("userId") Long userId, @Param("loanStatus") LoanStatus loanStatus,
                                       @Param("fromDate") Date fromDate, @Param("toDate") Date toDate,
                                       @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);
    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.id IN (SELECT pla.portLoanDetailsId FROM PortLoanAssignee pla WHERE pla.portfolioName = :portfolioName AND pla.portfolioNumber = :portfolioNumber AND pla.assignToUserId IN :userIdList)")
    BigDecimal findSumOfAmountCollectedByPortfolioNameAndNumberAndUserId(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber, @Param("userIdList") List userIdList);

    @Query("SELECT COUNT(*) FROM PortLoanAssignee pla JOIN PortLoanDetails pld ON pla.portLoanDetailsId = pld.id WHERE pla.assignToUserId IN :userIds AND pla.portfolioName = :portfolioName AND pla.portfolioNumber = :portfolioNumber AND pld.loanStatus != :loanStatus")
    Long countByAssignToUserIdInAndPortfolioNameAndPortfolioNumberAndPortLoanDetailsIdAndLoanStatusNot(@Param("userIds")List<Long> userIds,@Param("portfolioName") String portfolioName,@Param("portfolioNumber") String portfolioNumber,@Param("loanStatus") LoanStatus loanStatus);
}

