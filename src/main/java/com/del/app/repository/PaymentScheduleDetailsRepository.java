package com.del.app.repository;

import com.del.app.entity.PaymentScheduleDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface PaymentScheduleDetailsRepository extends JpaRepository<PaymentScheduleDetails,Long> {

    @Query(value = "SELECT psd FROM PaymentScheduleDetails psd " +
            "WHERE psd.loanSettlementId = :loanSettlementId " +
            "AND (psd.expectedDate <= CURRENT_DATE) " +
            "AND (psd.isSettled IS NULL OR psd.isSettled = FALSE) " +
            "ORDER BY psd.id")
    List<PaymentScheduleDetails> findAllByLoanSettlementId(@Param("loanSettlementId") Long loanSettlementId);

    @Query(value = "SELECT SUM(expectedAmount) FROM PaymentScheduleDetails psd " +
            "WHERE psd.loanSettlementId = :loanSettlementId " +
            "AND (psd.expectedDate <= :expectedDate) ")
    BigDecimal getTotalExpectedAmountTillGivenDate(@Param("loanSettlementId") Long loanSettlementId, @Param("expectedDate") Date expectedDate);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentScheduleDetails psd SET psd.isSettled = true,psd.settlementDate = :settlementDate WHERE psd.loanSettlementId = :loanSettlementId " +
            "AND (psd.expectedDate <= :expectedDate)" +
            "AND (psd.isSettled IS NULL OR psd.isSettled = FALSE)")
    void updatePaymentSchedulesForPendingPayment(@Param("loanSettlementId") Long loanSettlementId, @Param("settlementDate") Date settlementDate, @Param("expectedDate") Date expectedDate);

    @Query(value = "SELECT SUM(expectedAmount) FROM PaymentScheduleDetails psd " +
            "WHERE psd.loanSettlementId = :loanSettlementId ")
    BigDecimal getTotalExpectedAmount(@Param("loanSettlementId") Long loanSettlementId);
    List<PaymentScheduleDetails> findAllByPortLoanDetailsId(Long portLoanDetailsId);

    @Query(value = "SELECT count(psd) " +
            "FROM PaymentScheduleDetails psd " +
            "WHERE psd.portLoanDetailsId = :portLoanDetailsId " +
            "AND (psd.isSettled IS NULL OR psd.isSettled = FALSE)")
    Long countAllPaymentScheduleDetailsNotSettledByPortLoanDetailsId(@Param("portLoanDetailsId") Long portLoanDetailsId);

    @Query(value = "SELECT count(psd) " +
            "FROM PaymentScheduleDetails psd " +
            "WHERE psd.portLoanDetailsId = :portLoanDetailsId " +
            "AND (psd.expectedDate < :expectedDate)" +
            "AND (psd.isSettled IS NULL OR psd.isSettled = FALSE)")
    Long countAllPaymentScheduleDetailsNotSettledBeforeExpectedDateByPortLoanDetailsId(@Param("portLoanDetailsId") Long portLoanDetailsId, @Param("expectedDate") Date expectedDate);

    @Query(value = "SELECT psd.expected_date FROM payment_schedule_details psd WHERE psd.port_loan_details_id = :portLoanDetailsId AND" +
            "(psd.is_settled IS NULL OR psd.is_settled = FALSE) ORDER BY psd.expected_date LIMIT 1",nativeQuery = true)
    Date findFirstExpectedDateIsSettledFalse(@Param("portLoanDetailsId") Long portLoanDetailsId);

    Boolean existsByPortLoanDetailsId(Long portLoanDetailsId);

    Boolean existsByPortLoanDetailsIdAndIsSettled(Long portLoanDetailsId, Boolean isSettled);
}
