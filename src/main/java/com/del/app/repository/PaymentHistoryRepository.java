package com.del.app.repository;

import com.del.app.entity.PaymentDetails;
import com.del.app.entity.PaymentHistory;
import com.del.app.service.servicemapper.IPaymentHistoryAmountMapper;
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
public interface PaymentHistoryRepository extends JpaRepository<PaymentHistory, String>, JpaSpecificationExecutor<PaymentHistory> {

    @Query(value = "SELECT * FROM payment_history p WHERE p.port_loan_details_id = :portLoanDetailsId AND p.payment_reference_id = :paymentReferenceId ORDER BY p.creation_date DESC LIMIT 1", nativeQuery = true)
    Optional<PaymentHistory> findByPortLoanDetailsIdAndPaymentReferenceId(
            @Param("portLoanDetailsId") Long portLoanDetailsId,
            @Param("paymentReferenceId") String paymentReferenceId
    );

    @Query(value = "Select SUM(ph.amount) as amount, ph.portLoanDetailsId as portLoanDetailsId FROM PaymentHistory ph where ph.isTracked = false GROUP BY ph.portLoanDetailsId")
    List<IPaymentHistoryAmountMapper> findTotalAmountAndPortLoanDetailsId();

    @Query(value = "SELECT ph.date_of_payment FROM payment_history ph where ph.port_loan_details_id = :portLoanDetailsId ORDER BY ph.id DESC", nativeQuery = true)
    List<Date> findDateOfPaymentByPortLoanDetailsId(Long portLoanDetailsId);

    @Modifying
    @Transactional
    @Query("UPDATE PaymentHistory ph SET ph.isTracked = true WHERE ph.portLoanDetailsId = :portLoanDetailsId AND ph.isTracked = false")
    void updateIsTrackedForPayment(@Param("portLoanDetailsId") Long portLoanDetailsId);

    @Query(value = "SELECT ph.amount FROM PaymentHistory ph where ph.dateOfPayment = :dateOfPayment AND ph.portLoanDetailsId = :portLoanDetailsId")
    BigDecimal findAmountByDateOfPaymentAndPortLoanDetailsId(@Param("dateOfPayment") Date dateOfPayment, @Param("portLoanDetailsId") Long portLoanDetailsId);

    List<PaymentHistory> findAllByPortLoanDetailsId(Long portLoanDetailsId);

    @Query("SELECT ph FROM PaymentHistory ph " +
            "WHERE ph.portLoanDetailsId = :portLoanDetailsId " +
            "AND (CAST(:startDate as date) IS NULL OR DATE(ph.dateOfPayment) >= :startDate)" +
            "AND (CAST(:endDate as date) IS NULL OR DATE(ph.dateOfPayment) <= :endDate)")
    List<PaymentHistory> findAllByPortLoanDetailsIdAndDateRange(@Param("portLoanDetailsId") Long portLoanDetailsId,
                                                                @Param("startDate") Date startDate,
                                                                @Param("endDate") Date endDate);

    @Query(value = "SELECT TO_CHAR(ph.date_of_payment, 'Month') AS month, SUM(ph.amount) AS amountCollected " +
            "FROM payment_history ph JOIN port_loan_details pld ON ph.port_loan_details_id = pld.id WHERE " +
            "pld.portfolio_name = :portfolioName and pld.is_active = true AND EXTRACT(year FROM ph.date_of_payment) = :year " +
            "GROUP BY TO_CHAR(ph.date_of_payment, 'Month') ORDER BY MIN(ph.date_of_payment)", nativeQuery = true)
    List<Object[]> findTotalAmountCollectedByMonth(@Param("portfolioName") String portfolioName, @Param("year") Integer year);

    @Query(value = "select TO_CHAR(pld.creation_date, 'Month') AS month, sum(pld.amount_outstanding_on_date) AS amountOutstanding " +
            "from port_loan_details pld where pld.id not in (select distinct(ph.port_loan_details_id) from payment_history ph) " +
            "and pld.portfolio_name = :portfolioName AND pld.is_active = true and EXTRACT(year FROM pld.creation_date) =:year " +
            "GROUP BY TO_CHAR(pld.creation_date, 'Month')", nativeQuery = true)
    List<Object[]> findTotalAmountOutStandingNotInPaymentHistory(@Param("portfolioName") String portfolioName, @Param("year") Integer year);

    @Query(value = "select TO_CHAR(pld.creation_date, 'Month') AS month, sum(pld.principal_outstanding) AS principalOutstanding " +
            "from port_loan_details pld where pld.id not in (select distinct(ph.port_loan_details_id) from payment_history ph) " +
            "and pld.portfolio_name = :portfolioName AND pld.is_active = true and EXTRACT(year FROM pld.creation_date) =:year " +
            "GROUP BY TO_CHAR(pld.creation_date, 'Month')", nativeQuery = true)
    List<Object[]> findPrincipalAmountOutstandingNotInPaymentHistory(@Param("portfolioName") String portfolioName, @Param("year") Integer year);

    @Query(value = "select * from payment_history ph JOIN port_loan_details pld on pld.id = ph.port_loan_details_id " +
            "where pld.portfolio_name = :portfolioName and pld.is_active = true and EXTRACT(year FROM ph.date_of_payment) = :year order by EXTRACT(month FROM ph.date_of_payment) , ph.port_loan_details_id", nativeQuery = true)
    List<PaymentHistory> findAllByPortfolioNameAndYear(@Param("portfolioName") String portfolioName, @Param("year") Integer year);

    @Query("SELECT SUM(ph.amount) FROM PaymentHistory ph JOIN PortLoanAssignee pla on ph.portLoanDetailsId = pla.portLoanDetailsId WHERE pla.assignToUserId In :assignToUserId AND (CAST(:fromDate as date) IS NULL OR DATE(ph.dateOfPayment) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(ph.dateOfPayment) <= :toDate)")
    BigDecimal findSumOfAmountCollectedByUserId(@Param("assignToUserId") Set<Long> assignToUserId, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);

    @Query(value = "SELECT pld.portfolioName, SUM(ph.amount) AS amountCollected " +
            "FROM PaymentHistory ph JOIN PortLoanDetails pld ON ph.portLoanDetailsId = pld.id WHERE " +
            "pld.portfolioName IN (select distinct (mp.portfolioName) from MasterPortfolio mp) and pld.isActive = true AND " +
            "(CAST(:startDate as date) IS NULL OR DATE(ph.dateOfPayment) >= :startDate) AND " +
            "(CAST(:endDate as date) IS NULL OR DATE(ph.dateOfPayment) <= :endDate) " +
            "GROUP BY pld.portfolioName")
    List<Object[]> getPortfolioWiseTotalAmountCollectedList(@Param("startDate") Date startDate,
                                                            @Param("endDate") Date endDate);

    @Query(value = "select pld.portfolio_name , sum(pld.amount_outstanding_on_date) AS amountOutstanding " +
            "from port_loan_details pld where pld.id not in (select distinct(ph.port_loan_details_id) from payment_history ph) " +
            "and pld.portfolio_name IN (select distinct (mp.portfolio_name) from master_portfolio mp) AND pld.is_active = true and " +
            "(CAST(:startDate as date) IS NULL OR DATE(pld.creation_date) >= :startDate) AND " +
            "(CAST(:endDate as date) IS NULL OR DATE(pld.creation_date) <= :endDate) " +
            "GROUP BY pld.portfolio_name",nativeQuery = true)
    List<Object[]> getPortfolioWiseTotalAmountOutstandingList(@Param("startDate") Date startDate,
                                                          @Param("endDate") Date endDate);

    @Query(value = "select pld.portfolio_name , sum(pld.principal_outstanding) AS principalOutstanding " +
            "from port_loan_details pld where pld.id not in (select distinct(ph.port_loan_details_id) from payment_history ph) " +
            "and pld.portfolio_name IN (select distinct (mp.portfolio_name) from master_portfolio mp) AND pld.is_active = true and " +
            "(CAST(:startDate as date) IS NULL OR DATE(pld.creation_date) >= :startDate) AND " +
            "(CAST(:endDate as date) IS NULL OR DATE(pld.creation_date) <= :endDate) " +
            "GROUP BY pld.portfolio_name",nativeQuery = true)
    List<Object[]> getPortfolioWiseTotalPrincipalOutstandingList(@Param("startDate") Date startDate,
                                                             @Param("endDate") Date endDate);
    @Query(value = "select * from payment_history ph JOIN port_loan_details pld on pld.id = ph.port_loan_details_id " +
            "where pld.portfolio_name IN (select distinct (mp.portfolio_name) from master_portfolio mp) and " +
            "pld.is_active = true and (CAST(:startDate as date) IS NULL OR DATE(pld.creation_date) >= :startDate) AND " +
            "(CAST(:endDate as date) IS NULL OR DATE(pld.creation_date) <= :endDate) " +
            "order by ph.date_of_payment , ph.port_loan_details_id", nativeQuery = true)
    List<PaymentHistory> findAllInRange(@Param("startDate") Date startDate,
                                        @Param("endDate") Date endDate);

    @Query("SELECT ph FROM PaymentHistory ph WHERE ph.portLoanDetailsId =:portLoanDetailsId")
    List<PaymentHistory> findAllPaymentHistory(@Param("portLoanDetailsId") Long portLoanDetailsId);

}