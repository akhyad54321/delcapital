package com.del.app.repository;

import com.del.app.entity.TaskRequest;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.RequestStatusType;
import com.del.app.enums.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TaskRequestRepository extends JpaRepository<TaskRequest, Long>, JpaSpecificationExecutor<TaskRequest> {
    Optional<TaskRequest> findTopByOrderByIdDesc();
    Optional<TaskRequest> findByDelRequestNumber(String delRequestNumber);
    Optional<TaskRequest> findByDelRequestNumberAndApplicationNo(String delRequestNumber,String applicationNo);

    Optional<TaskRequest> findTopByDelLoanIdOrderByApplicationNoDesc(String delLoanId);

    @Query("SELECT tr from TaskRequest tr where tr.requestType = :requestType AND tr.delLoanId = :delLoanId AND (tr.approvalStatus != 'REJECTED' OR tr.approvalStatus IS NULL)")
    List<TaskRequest> findByDelLoanIdAndRequestType(@Param("delLoanId") String delLoanId, @Param("requestType") RequestType requestType);

    @Query("SELECT tr FROM TaskRequest tr WHERE tr.requestType =:requestType AND tr.delLoanId =:delLoanId AND tr.requestStatus = 'PENDING'")
    Optional<TaskRequest> findByDelLoanIdAndRequestTypeAndRequestStatus(@Param("requestType") RequestType requestType, @Param("delLoanId") String delLoanId);

    @Query("SELECT tr from TaskRequest tr where tr.requestType = :requestType AND tr.delLoanId = :delLoanId AND tr.approvalStatus = :approvalStatus")
    Optional<TaskRequest> findByDelLoanIdAndRequestTypeAndRequestStatus(@Param("requestType") RequestType requestType,@Param("delLoanId") String delLoanId,@Param("approvalStatus") ApprovalStatus approvalStatus);

    @Query("SELECT tr from TaskRequest tr where tr.requestType = :requestType AND tr.delLoanId = :delLoanId")
    Optional<TaskRequest> findByDelLoanIdAndRequestType(@Param("requestType") RequestType requestType,@Param("delLoanId") String delLoanId);

    Optional<TaskRequest> findByDelRequestNumberAndRequestType(@Param("delRequestNumber") String delRequestNumber, @Param("requestType") RequestType requestType);

    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.requestType = :requestType AND (:requestStatus IS NULL OR tr.requestStatus = :requestStatus) AND (CAST(:fromDate as date) IS NULL OR DATE(tr.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(tr.creationDate) <= :toDate) AND tr.assignedTo IN :userIdSet")
    Long findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(@Param("requestType") RequestType requestType, @Param("requestStatus") RequestStatusType requestStatus , @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("userIdSet") Set<Long> userIdSet);

    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.requestType = :requestType AND (:requestStatus IS NULL OR tr.requestStatus = :requestStatus) AND (CAST(:fromDate as date) IS NULL OR DATE(tr.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(tr.creationDate) <= :toDate) AND tr.approvalStatus = :approvalStatus AND tr.assignedTo IN :userIdSet")
    Long findCountOfTaskByRequestTypeAndRequestStatusAndApprovalStatusAndPeriodAndUserIds(@Param("requestType") RequestType requestType, @Param("requestStatus") RequestStatusType requestStatus , @Param("fromDate") Date fromDate, @Param("toDate") Date toDate,@Param("approvalStatus") ApprovalStatus approvalStatus, @Param("userIdSet") Set<Long> userIdSet);
    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.requestType = :requestType AND (:requestStatus IS NULL OR tr.requestStatus = :requestStatus) AND (CAST(:fromDate as date) IS NULL OR DATE(tr.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(tr.creationDate) <= :toDate) AND tr.approvalStatus != :approvalStatus AND tr.assignedTo IN :userIdSet")
    Long findCountOfTaskByRequestTypeAndRequestStatusAndApprovalStatusNotAndPeriodAndUserIds(@Param("requestType") RequestType requestType, @Param("requestStatus") RequestStatusType requestStatus , @Param("fromDate") Date fromDate, @Param("toDate") Date toDate,@Param("approvalStatus") ApprovalStatus approvalStatus, @Param("userIdSet") Set<Long> userIdSet);
    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.requestType = :requestType " +
            "AND (:requestStatus IS NULL OR tr.requestStatus = :requestStatus) " +
            "AND (:assignedTo IS NULL OR tr.assignedTo = :assignedTo) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(tr.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(tr.creationDate) <= :toDate)")
    Long findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(@Param("requestType") RequestType requestType, @Param("requestStatus") RequestStatusType requestStatus,
                                                               @Param("assignedTo") Long assignedTo , @Param("fromDate") Date fromDate,
                                                               @Param("toDate") Date toDate);

    Boolean existsByDelLoanIdAndRequestTypeAndApprovalStatusAndRequestStatus(String delLoanId, RequestType requestType, ApprovalStatus approvalStatus, RequestStatusType requestStatusType);
    Boolean existsByDelLoanIdAndRequestTypeAndRequestStatusNot(String delLoanId, RequestType requestType,RequestStatusType requestStatusType);

    Boolean existsByDelLoanIdAndRequestTypeInAndRequestStatusNot(String delLoanId, List<RequestType> requestTypeList,RequestStatusType requestStatusType);
    Set<TaskRequest> findByDelRequestNumberIn(Set<String> delRequestNumberSet);

    Boolean existsByDelRequestNumber(String delRequestNumber);

    Boolean existsByIdAndRequestStatusAndRequestType(Long id, RequestStatusType requestStatusType, RequestType requestType);
    List<TaskRequest> findAllDelRequestNumberByAssignedTo(Long userId);

    Boolean existsByAssignedToAndRequestTypeAndRequestStatus(Long userId, RequestType requestType, RequestStatusType requestStatusType);
    Optional<TaskRequest> findByDelLoanIdAndRequestTypeAndApprovalStatusAndRequestStatus(String delLoanId,RequestType requestType,ApprovalStatus approvalStatus,RequestStatusType requestStatusType);
    @Query("SELECT COUNT(t) FROM TaskRequest t WHERE t.requestType = :requestType AND t.approvalStatus = :approvalStatus")
    Long findCountByRequestTypeAndApprovalStatus(@Param("requestType") RequestType requestType, @Param("approvalStatus") ApprovalStatus approvalStatus);

    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.assignedTo =:assignedToUserId AND tr.requestType =:requestType " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(tr.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(tr.creationDate) <= :toDate)" +
            "AND tr.delLoanId IN (SELECT pld.delLoanId FROM PortLoanDetails pld WHERE (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND " +
            "(:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber))")
    Long countByRequestTypeAndAssignedTo(@Param("assignedToUserId") Long assignedToUserId, @Param("requestType") RequestType requestType,
                                         @Param("fromDate") Date fromDate,@Param("toDate") Date toDate,
                                         @Param("portfolioName") String portfolioName,  @Param("portfolioNumber") String portfolioNumber);

    @Query("SELECT COUNT(*) FROM TaskRequest tr JOIN PortLoanDetails pld on pld.delLoanId = tr.delLoanId WHERE tr.requestType =:requestType AND tr.approvalStatus = :approvalStatus " +
            "AND tr.assignedTo =:userId AND (:portfolioName IS NULL OR pld.portfolioName = :portfolioName) AND (:portfolioNumber IS NULL OR pld.portfolioNumber = :portfolioNumber) " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(tr.lastModifiedDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(tr.lastModifiedDate) <= :toDate)")
    Long countOfSettlementOfferReleased(@Param("requestType") RequestType requestType,@Param("approvalStatus") ApprovalStatus approvalStatus,@Param("userId") Long userId,
                                        @Param("fromDate") Date fromDate, @Param("toDate") Date toDate, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);
    @Query("SELECT COUNT(tr) FROM TaskRequest tr WHERE tr.requestType = :requestType  AND (CAST(:fromDate as date) IS NULL OR DATE(tr.creationDate) >= :fromDate) AND (CAST(:toDate as date) IS NULL OR DATE(tr.creationDate) <= :toDate) AND tr.approvalStatus = :approvalStatus")
    Long findCountOfTaskByRequestTypeAndApprovalStatusAndPeriod(@Param("requestType") RequestType requestType, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate,@Param("approvalStatus") ApprovalStatus approvalStatus);

    Boolean existsByDelRequestNumberAndApprovalStatusIn(String delRequestNumber,List<ApprovalStatus> approvalStatusList);

    Optional<TaskRequest> findByDelLoanId(String delLoanId);

    List<TaskRequest> findAllByRequestType(RequestType requestType);

    @Modifying
    @Transactional
    @Query("UPDATE TaskRequest e SET e.approvalStatus = :approvalStatus, e.requestStatus = :requestStatus WHERE e.delRequestNumber = :delRequestNumber")
    void updateTaskRequestByDelRequestNumber(@Param("delRequestNumber") String delRequestNumber, @Param("requestStatus") RequestStatusType requestStatus, @Param("approvalStatus") ApprovalStatus approvalStatus);
}