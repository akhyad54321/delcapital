package com.del.app.repository;

import com.del.app.entity.PortLoanEscalation;
import com.del.app.enums.Escalation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortLoanEscalationRepository extends JpaRepository<PortLoanEscalation,Long> {
    Optional<PortLoanEscalation> findByDelLoanId(String delLoanId);

    // except value which is passed in escalation code
    @Query("SELECT DISTINCT(ple.escalation) FROM PortLoanEscalation ple WHERE (ple.portfolioName = :portfolioName OR :portfolioName IS NULL) AND (ple.portfolioNumber = :portfolioNumber OR :portfolioNumber IS NULL) AND ple.escalation !=:escalationCode")
    List<String> getAllDistinctEscalationCodesByPortfolioNameAndNumber(@Param("portfolioName") String portfolioName,
                                                                       @Param("portfolioNumber") String portfolioNumber,
                                                                       @Param("escalationCode") String escalationCode);
    @Query("SELECT DISTINCT(ple.escalation) FROM PortLoanEscalation ple WHERE (ple.portfolioName = :portfolioName OR :portfolioName IS NULL) AND (ple.portfolioNumber = :portfolioNumber OR :portfolioNumber IS NULL) AND ple.escalation =:escalationCode")
    List<String> getNonEscalatedAccountsByPortfolioNameAndNumber(@Param("portfolioName") String portfolioName,
                                                                 @Param("portfolioNumber") String portfolioNumber,
                                                                 @Param("escalationCode") String escalationCode);


    @Query(value = "SELECT ple.escalation FROM port_loan_escalation ple WHERE ple.del_loan_id =:delLoanId",nativeQuery = true)
    String findEscalationCodeByDelLoanId(@Param("delLoanId") String delLoanId);

    @Modifying
    @Transactional
    @Query("DELETE from PortLoanEscalation where portfolioDetailsId = :portfolioDetailsId")
    void deleteByPortfolioDetailsId(@Param("portfolioDetailsId") Long portfolioDetailsId);

    @Query("SELECT ple.escalation FROM PortLoanEscalation ple WHERE ple.delLoanId =:delLoanId")
    String fetchEscalationByDelLoanId(@Param("delLoanId") String delLoanId);

    @Modifying
    @Transactional
    @Query("UPDATE PortLoanEscalation ple SET ple.comment = :newComment, ple.escalation = :newEscalation, ple.escalatedBy = :escalatedBy, " +
            "ple.escalatedDate = :escalatedDate WHERE ple.delLoanId = :delLoanId")
    void updateEscalationByDelLoanId(@Param("newComment") String comment, @Param("newEscalation") String escalation,
                                     @Param("delLoanId")String deLoanId, @Param("escalatedBy")Long escalatedBy, @Param("escalatedDate") Date escalatedDate);

    @Query("SELECT COUNT(ple) FROM PortLoanEscalation ple WHERE ple.escalation != :escalation AND ple.delLoanId IN (SELECT pld.delLoanId FROM PortLoanDetails pld WHERE pld.id IN :portLoanDetailsIdList)")
    Long countByEscalationNotAndDelLoanIdList(@Param("escalation") String escalation,@Param("portLoanDetailsIdList") List<Long> portLoanDetailsIdList);

    Long countByEscalationNot(String escalation);
}
