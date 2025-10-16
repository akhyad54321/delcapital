package com.del.app.repository;

import com.del.app.entity.PortLoanDetails;
import com.del.app.enums.LoanStatus;
import com.del.app.service.servicemapper.ILoanSettlementMapper;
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
public interface PortLoanDetailsRepository extends JpaRepository<PortLoanDetails, Long>, JpaSpecificationExecutor<PortLoanDetails> {

    @Query("SELECT COUNT(pbd) FROM PortLoanDetails pbd WHERE pbd.portfolioName= :portfolioName " +
            "AND pbd.portfolioNumber= :portfolioNo AND pbd.zipcode BETWEEN :from AND :to And userId IS NULL " +
            "AND loanStatus = 'OPEN'")
    Long searchTotalAccounts(@Param("portfolioName") String portfolioName, @Param("portfolioNo") String portfolioNo, @Param("from") Long zipcodeFrom,
                             @Param("to") Long zipcodeTo);

    @Query("SELECT pbd FROM PortLoanDetails pbd WHERE pbd.portfolioName= :portfolioName " +
            "AND pbd.portfolioNumber= :portfolioNo AND pbd.zipcode BETWEEN :from AND :to And userId IS NULL " +
            "AND loanStatus = 'OPEN'")
    List<PortLoanDetails> assignPortfolioToUser(@Param("portfolioName") String portfolioName, @Param("portfolioNo") String portfolioNo,
                                                @Param("from") Long zipcodeFrom, @Param("to") Long zipcodeTo);

    @Query("SELECT pbd FROM PortLoanDetails pbd WHERE pbd.portfolioName= :portfolioName " +
            "AND pbd.portfolioNumber= :portfolioNo AND pbd.zipcode BETWEEN :from AND :to AND userId= :userId")
    List<PortLoanDetails> removeAssignedPortfolioToUser(@Param("portfolioName") String portfolioName, @Param("portfolioNo") String portfolioNo,
                                                        @Param("from") Long zipcodeFrom, @Param("to") Long zipcodeTo,
                                                        @Param("userId") Long userId);

    @Query("SELECT COUNT(pbd) FROM PortLoanDetails pbd WHERE pbd.portfolioName= :portfolioName " +
            "AND pbd.portfolioNumber= :portfolioNo AND pbd.zipcode BETWEEN :from AND :to And userId= :userId")
    Long fetchTotalAccounts(@Param("portfolioName") String portfolioName, @Param("portfolioNo") String portfolioNo, @Param("from") Long zipcodeFrom,
                            @Param("to") Long zipcodeTo, @Param("userId") Long userId);

    Optional<PortLoanDetails> findByDelLoanId(String delLoanId);

    @Query("SELECT aod.amountOutstandingOnDate FROM PortLoanDetails aod WHERE aod.delLoanId = :delLoanId")
    BigDecimal findAmountOutstandingOnDateByDelLoanId(@Param("delLoanId") String delLoanId);

    @Query("SELECT pbd FROM PortLoanDetails pbd WHERE pbd.portfolioName= :portfolioName " +
            "AND pbd.portfolioNumber= :portfolioNo")
    List<PortLoanDetails> findByPortNameAndPortNum(@Param("portfolioName") String portfolioName, @Param("portfolioNo") String portfolioNo);

    @Query(value = "SELECT MAX(CAST(SPLIT_PART(SPLIT_PART(p.del_loan_id, 'A', 2), '-', 1) AS integer)) FROM port_loan_details p WHERE p.portfolio_name = :portfolioName", nativeQuery = true)
    Long findMaxDelLoanIdByPortfolioName(@Param("portfolioName") String portfolioName);

    Boolean existsByPortfolioName(String portfolioName);

    PortLoanDetails findByLenderIdAndPortfolioNameAndPortfolioNumber(String lenderId, String portfolioName, String portfolioNumber);

    Boolean existsByPortfolioNameAndLenderId(String portfolioName, String lenderId);

    @Modifying
    @Transactional
    @Query("DELETE from PortLoanDetails where portfolioDetailsId = :portfolioDetailsId")
    void deleteByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    PortLoanDetails findByPortfolioNameAndPortfolioNumberAndLenderIdAndDelLoanIdAndDelId(String portfolioName, String portfolioNumber, String lenderId, String delLoanId, Long delId);

    @Query("SELECT pld FROM PortLoanDetails pld WHERE pld.lenderId= :lenderId AND pld.portfolioName= :portfolioName AND loanStatus = 'OPEN'")
    Optional<PortLoanDetails> findByLenderIdAndPortfolioNameAndLoanStatusIsOpen(@Param("lenderId") String lenderId, @Param("portfolioName") String portfolioName);

    @Query("SELECT pld FROM PortLoanDetails pld WHERE pld.lenderId= :lenderId AND pld.portfolioName= :portfolioName")
    PortLoanDetails findByPortfolioNameAndLenderId(@Param("portfolioName") String portfolioName, @Param("lenderId") String lenderId);

    @Modifying
    @Transactional
    @Query("UPDATE PortLoanDetails e SET e.isActive = :isActive WHERE e.portfolioName = :portfolioName AND e.portfolioNumber = :portfolioNumber")
    void updateIsActiveByPortfolioNameAndPortfolioNumber(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Modifying
    @Transactional
    @Query("UPDATE PortLoanDetails e SET e.isActive = :isActive WHERE e.portfolioName = :portfolioName AND e.portfolioNumber = :portfolioNumber AND e.portfolioVersion = :portfolioVersion")
    void updateIsActiveByPortfolioNameAndPortfolioNumberAndPortfolioVersion(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName,
                                                                            @Param("portfolioNumber") String portfolioNumber, @Param("portfolioVersion") BigDecimal portfolioVersion);

    @Query("SELECT pld.loanStatus as loanStatus, pld.loanSubStatus as loanSubStatus, pld.delLoanId as delLoanId, pld.lenderId as lenderId, pld.portfolioName as portfolioName, pld.portfolioNumber as portfolioNumber,pld.initialLoanAmount as initialLoanAmount,pld.amountOutstandingOnDate as amountOutstandingOnDate,pld.principalOutstanding as principalOutstanding, pld.intermediaryCode as intermediaryCode,pld.dateOfLoanDisbursal as dateOfLoanDisbursal ,pldi.emailId as emailId, pldi.borrowersName as borrowersName,pldi.currentPhoneNumber as currentPhoneNumber,pldi.loanInterest as loanInterest,pldi.loanTenure as loanTenure,pldi.interestValue as interestValue  FROM PortLoanDetails pld INNER JOIN PortLoanDetailsInfo pldi ON pld.id = pldi.portLoanDetailsId WHERE pld.delLoanId = :delLoanId")
    ILoanSettlementMapper findLoanSettlementByDelLoanId(@Param("delLoanId") String delLoanId);

    Optional<PortLoanDetails> findByLenderIdAndLenderCode(String lenderId, String lenderCode);

    @Query("SELECT pld.delLoanId FROM PortLoanDetails pld WHERE pld.portfolioName =:portfolioName AND pld.lenderId =:lenderId")
    String findDelLoanIdByPortfolioNameAndLenderId(@Param("portfolioName") String portfolioName, @Param("lenderId") String lenderId);

    @Query("SELECT pld.lenderId FROM PortLoanDetails pld where pld.portfolioName =:portfolioName AND pld.lenderId LIKE :lenderId%")
    List<String> findLenderIdByPortfolioNameAndLenderIdStartsWith(String portfolioName, @Param("lenderId") String lenderId);

    @Query("SELECT pld.id FROM PortLoanDetails pld WHERE pld.delLoanId =:delLoanId")
    Long findPortLoanDetailsIdByDelLoanId(String delLoanId);

    @Query("SELECT sum(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.isActive = :isActive")
    BigDecimal sumOfTotalCollectionOfActivePortfolios(@Param("isActive") Boolean isActive);

    @Query("SELECT sum(pld.amountOutstandingOnDate) FROM PortLoanDetails pld WHERE pld.isActive = :isActive")
    BigDecimal sumOfTotalOutstandingOfActivePortfolios(@Param("isActive") Boolean isActive);

    @Query("SELECT DISTINCT pd.loanStatus FROM PortLoanDetails pd")
    List<LoanStatus> findDistinctLoanStatus();

    Long countByLoanStatusAndIsActive(LoanStatus loanStatus, Boolean isActive);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld WHERE pld.isActive =:isActive AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND " +
            "(:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)")
    Long countActivePortfolioNameOrNumberOrPeriod(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber,
                                                  @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT DISTINCT pld.loanStatus FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive =:isActive")
    List<LoanStatus> findDistinctLoanStatusByAssignToUserIdsAndIsActive(@Param("assignToUserId") Set<Long> userIdList,@Param("isActive") Boolean isActive);

    @Query("SELECT sum(pld.amountCollected) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive =:isActive")
    BigDecimal sumOfTotalCollectionOfPortfoliosByAssignToUserIdsAndIsActive(@Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT sum(pld.amountOutstandingOnDate) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive =:isActive")
    BigDecimal sumOfTotalOutstandingOfPortfoliosByAssignToUserIdsAndIsActive(@Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive =:isActive AND pld.loanStatus =:loanStatus")
    Long countByLoanStatusAndAssignToUserIdsInAndIsActive(@Param("loanStatus") LoanStatus loanStatus, @Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId")
    Long countByAssignToUserIdsIn(@Param("assignToUserId") Set<Long> userIdList);


    @Query("SELECT SUM(pld.initialLoanAmount) FROM PortLoanDetails pld WHERE pld.isActive =:isActive AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)")
    BigDecimal sumOfInitialLoanAmountOrActivePortNameOrNumberOrPeriod(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber,
                                                                      @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.isActive =:isActive AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfCollectionByActivePortfolioNameOrNumberOrPeriod(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName,
                                                                    @Param("portfolioNumber") String portfolioNumber, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
    @Query("SELECT SUM(pld.amountOutstandingOnDate) FROM PortLoanDetails pld WHERE pld.isActive =:isActive AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)")
    BigDecimal sumOfOutstandingByActivePortfolioNameOrNumberOrPeriod(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber,
                                                                     @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate) AND pld.isActive = :isActive")
    BigDecimal sumOfCollectionByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber,
                                                                                           @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT SUM(pld.amountOutstandingOnDate) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND " +
            "(:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)" +
            "AND pld.isActive = :isActive")
    BigDecimal sumOfOutstandingByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAnsIsActive(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND " +
            "(:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)" +
            "AND pld.isActive = :isActive")
    Long countOfPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber,
                                                                           @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("assignToUserId") Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT SUM(pld.initialLoanAmount) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND " +
            "(:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)" +
            "AND pld.isActive = :isActive")
    BigDecimal sumOfInitialLoanAmountOrPortNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("assignToUserId") Set<Long> userIdList,@Param("isActive") Boolean isActive);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld JOIN PortLoanAssignee pla on pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId In :assignToUserId AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal findSumOfAmountCollectedById(@Param("assignToUserId") Set<Long> assignToUserId, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId JOIN  PaymentHistory ph ON pld.id = ph.portLoanDetailsId WHERE " +
            "pla.assignToUserId =:assignToUserId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)")
    BigDecimal sumOfAmountCollectedByUserId(@Param("assignToUserId") Long assignToUserId,@Param("fromDate") Date fromDate,@Param("toDate") Date toDate,
                                            @Param("portfolioName") String portfolioName,  @Param("portfolioNumber") String portfolioNumber);
    @Query("SELECT COUNT(*) FROM PortLoanDetails pld WHERE pld.loanStatus =:loanStatus AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pld.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pld.creationDate) <= :toDate)" +
            "AND pld.id IN (SELECT pla.portLoanDetailsId FROM PortLoanAssignee pla WHERE pla.assignToUserId =:userId)")
    Long countOfSettledLoansByUserId(@Param("userId") Long userId,@Param("loanStatus") LoanStatus loanStatus,@Param("fromDate") Date fromDate,@Param("toDate") Date toDate,
                                     @Param("portfolioName") String portfolioName,  @Param("portfolioNumber") String portfolioNumber);

    Long countByIsActive(Boolean isActive);
    @Query(value = "SELECT * from port_loan_details pld join port_loan_assignee pla on pld.id = pla.port_loan_details_id WHERE pld.loan_status <>:loanStatus AND pla.assign_to_user_id = :userId order by pld.last_modified_date desc limit  5",nativeQuery = true)
    List<PortLoanDetails> fetchRecentlyUpdatedAccounts(@Param("userId") Long userId, @Param("loanStatus") String loanStatus);

    @Query("SELECT pld.delLoanId FROM PortLoanDetails pld WHERE pld.id = :id")
    String findDelLoanIdById(@Param("id")Long id);
    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.portfolioDetailsId = :portfolioDetailsId AND isActive = true")
    BigDecimal findSumOfAmountCollectedByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.portfolioName = :portfolioName AND pld.portfolioNumber = :portfolioNumber AND isActive = true")
    BigDecimal findSumOfAmountCollectedByPortfolioNameAndNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Transactional
    @Modifying
    @Query("UPDATE PortLoanDetails p SET p.loanStatus = :loanStatus WHERE p.delLoanId = :delLoanId")
    void updateLoanStatusByDelLoanId(LoanStatus loanStatus, String delLoanId);
    Boolean existsByDelLoanIdAndLenderIdAndPortfolioName(String delLoanId, String lenderId,String portfolioName);
    Optional<PortLoanDetails> findByDelLoanIdAndLenderIdAndPortfolioName(String delLoanId, String lenderId,String portfolioName);
    @Query("SELECT COUNT(pd) FROM PortLoanDetails pd WHERE pd.portfolioName = :portfolioName AND pd.portfolioNumber = :portfolioNumber")
    Long countByPortfolioNameAndPortfolioNumber(String portfolioName,String portfolioNumber);

    @Query("SELECT pld.id FROM PortLoanDetails pld WHERE(:portfolioName IS NULL OR pld.portfolioName = :portfolioName) " +
            "AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber)")
    List<Long> findIdByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Query("SELECT DISTINCT(pld.portfolioName) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive = :isActive")
    List<String> findPortfolioNameByAssignToUserIdsAndIsActive(@Param("assignToUserId")Set<Long> userIdList, @Param("isActive") Boolean isActive);

    @Query("SELECT DISTINCT(pld.portfolioNumber) FROM PortLoanDetails pld WHERE pld.portfolioName = :portfolioName AND pld.id In :idList AND pld.isActive = :isActive")
    List<String> findPortfolioNumberByPortfolioNameAndIdInAndIsActive(@Param("portfolioName")String portfolioName,@Param("idList")List<Long> idList,@Param("isActive") Boolean isActive);

    @Query("SELECT SUM(pld.initialLoanAmount) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfInitialLoanAmountGivenByIsActiveAndAssignToUserIdsAndPeriod(@Param("isActive") Boolean isTrue, @Param("assignToUserId") Set<Long> userIdList, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    Long countByIsActiveAndAssignToUserIdsAndPeriod(@Param("isActive")Boolean isActive, @Param("assignToUserId")Set<Long> userIdList, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountOutstandingOnDate) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfAmountOutstandingOnDateByAssignToUserIdsIsActiveAndPeriod(@Param("assignToUserId")Set<Long> userIdList, @Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld JOIN  PortLoanAssignee pla ON pld.id = pla.portLoanDetailsId WHERE pla.assignToUserId IN :assignToUserId AND pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfAmountCollectedByAssignToUserIdsAndIsActiveAndPeriod(@Param("assignToUserId")Set<Long> userIdList, @Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT COUNT(pld) FROM PortLoanDetails pld WHERE pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    Long countByIsActiveAndPeriod(@Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.initialLoanAmount) FROM PortLoanDetails pld WHERE pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfInitialLoanAmountGivenByIsActiveAndPeriod(@Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountCollected) FROM PortLoanDetails pld WHERE pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfAmountCollectedByIsActiveAndPeriod(@Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT SUM(pld.amountOutstandingOnDate) FROM PortLoanDetails pld WHERE pld.isActive = :isActive AND (CAST(:fromDate as date) IS NULL OR DATE(pld.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(pld.creationDate) <= :toDate)")
    BigDecimal sumOfAmountOutstandingOnDateByIsActiveAndPeriod(@Param("isActive") Boolean isTrue, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query("SELECT COALESCE(SUM(COALESCE(pld.amountCollected, 0)), 0) FROM PortLoanDetails pld WHERE pld.id IN :portLoanDetailsId AND pld.isActive = true")
    BigDecimal sumOfAmountCollectedInPortLoanDetailsId(@Param("portLoanDetailsId") List<Long> portLoanDetailsIds);

    List<PortLoanDetails> findAllByIsActive(Boolean isActive);

    List<PortLoanDetails> findAllByPortfolioNameAndIsActive(String portfolioName,Boolean isActive);
    List<PortLoanDetails> findAllByPortfolioName(String portfolioName);
}
