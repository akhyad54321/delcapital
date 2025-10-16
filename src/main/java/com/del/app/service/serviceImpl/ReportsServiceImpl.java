package com.del.app.service.serviceImpl;

import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.InvalidException;
import com.del.app.filters.FilterBuilder;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.ILoanService;
import com.del.app.service.IReportsService;
import com.del.app.service.serviceImpl.specification.ReportsSpecification;
import com.del.app.service.serviceImpl.utils.ReportsServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.service.serviceImpl.utils.async.SendCibilReportDataInQueue;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.del.app.constants.PaginationConstants.*;
import static com.del.app.constants.ReportsMsgConstants.INVALID_LIST_SHOULD_HAVE_VALUE;

@Service
public class ReportsServiceImpl extends ReportsServiceUtils implements IReportsService {

    private static final Logger logger = LogManager.getLogger(ReportsServiceImpl.class);

    @Autowired
    private TaskRequestRepository taskRequestRepository;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;
    @Autowired
    private LoanSettlementRepository loanSettlementRepository;
    @Autowired
    private UserServiceUtils userServiceUtils;
    @Autowired
    CreditBureauReportRepository creditBureauReportRepository;
    @Autowired
    JMSProducer producer;
    @Autowired
    ILoanService loanService;
    @Autowired
    private MasterPortfolioRepository masterPortfolioRepository;

    @Override
    public Page<MyReportsResponse> fetchMyReports(FetchMyReportsRequest fetchMyReportsRequest, TokenResponse tokenResponse) {
        logger.info("ReportsServiceImpl - Inside fetchMyReports method");

        List<MyReportsResponse> myReportsResponseList = new ArrayList<>();

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        List<List<PortLoanAssignee>> portLoanAssignees = userIdSet.stream().map(uid -> portLoanAssigneeRepository.findByAssignToUserId(uid)).collect(Collectors.toList());
        List<Long> portLoanId = new ArrayList<>();
        for (List<PortLoanAssignee> assigneeList : portLoanAssignees) {
            for (PortLoanAssignee assignee : assigneeList) {
                portLoanId.add(assignee.getPortLoanDetailsId());
            }
        }
        Page<PortLoanDetails> page = portLoanDetailsRepository.findAll(ReportsSpecification.fetchMyReports(portLoanId, fetchMyReportsRequest, tokenResponse), fetchMyReportsRequest.getPageable());
        for (PortLoanDetails portLoanDetails : page.getContent()) {
            Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
            PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();
            myReportsResponseList.add(new MyReportsResponse(portLoanDetailsInfo.getBorrowersName(), portLoanDetails.getDelLoanId(),
                    portLoanDetailsInfo.getAddressKycDocument(), portLoanDetailsInfo.getCurrentPhoneNumber(),
                    portLoanDetails.getInitialLoanAmount(), null, null, null,
                    null, null, portLoanDetails.getDateOfLastPayment(), null,
                    null, null, portLoanDetails.getLoanStatus(), portLoanDetails.getLoanSubStatus(),
                    portLoanDetailsInfo.getNocSent().toString()));
        }
        return new PageImpl<>(myReportsResponseList, fetchMyReportsRequest.getPageable(), page.getTotalElements());
    }

    @Override
    //TODO: Siddhesh Need to add LastPaymentDate and LastPaymentAmount field in portLoanDetails entity at a time of reconcilation
    public Page<ReportsResponse> fetchReports(AdvancedReportsRequest advancedReportsRequest, TokenResponse tokenResponse, final Pageable pageable) {
        logger.info("ReportsServiceImpl - Inside fetchReports method");
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        List<List<PortLoanAssignee>> portLoanAssignees = userIdSet.stream().map(uid -> portLoanAssigneeRepository.findByAssignToUserId(uid)).collect(Collectors.toList());
        List<Long> portLoanId = new ArrayList<>();
        for (List<PortLoanAssignee> assigneeList : portLoanAssignees) {
            for (PortLoanAssignee assignee : assigneeList) {
                portLoanId.add(assignee.getPortLoanDetailsId());
            }
        }
        Specification<PortLoanDetails> specification = Specification.where(null);
        if (advancedReportsRequest == null || advancedReportsRequest.getPortfolio() == null || advancedReportsRequest.getPortfolio().isEmpty()) {
            Specification<PortLoanDetails> subSpec = new FilterBuilder<PortLoanDetails>()
                    .in(ID, portLoanId)
                    .in(LOAN_STATUS, advancedReportsRequest == null ? null : advancedReportsRequest.getLoanStatuses() == null ? null : advancedReportsRequest.getLoanStatuses().isEmpty() ? null : advancedReportsRequest.getLoanStatuses())
                    .in(LOAN_SUB_STATUS, advancedReportsRequest == null ? null : advancedReportsRequest.getLoanSubStatuses() == null ? null : advancedReportsRequest.getLoanSubStatuses().isEmpty() ? null : advancedReportsRequest.getLoanSubStatuses())
                    .greaterThanOrEqualTo(ZIPCODE, advancedReportsRequest == null ? null : advancedReportsRequest.getZipCodeTo() == null ? null : advancedReportsRequest.getZipCodeFrom())
                    .lessThanOrEqualTo(ZIPCODE, advancedReportsRequest == null ? null : advancedReportsRequest.getZipCodeTo() == null ? null : advancedReportsRequest.getZipCodeTo())
                    .build();
            specification = specification.or(subSpec);
        } else {
            for (PortfolioNameAndNumber portfolioNameAndNumber : advancedReportsRequest.getPortfolio()) {
                Specification<PortLoanDetails> subSpec = new FilterBuilder<PortLoanDetails>()
                        .in(ID, portLoanId)
                        .equals(PORTFOLIO_NAME, portfolioNameAndNumber.getPortfolioName())
                        .equals(PORTFOLIO_NUMBER, portfolioNameAndNumber.getPortfolioNumber())
                        .in(LOAN_STATUS, advancedReportsRequest.getLoanStatuses() == null ? null : advancedReportsRequest.getLoanStatuses().isEmpty() ? null : advancedReportsRequest.getLoanStatuses())
                        .in(LOAN_SUB_STATUS, advancedReportsRequest.getLoanSubStatuses() == null ? null : advancedReportsRequest.getLoanSubStatuses().isEmpty() ? null : advancedReportsRequest.getLoanSubStatuses())
                        .greaterThanOrEqualTo(ZIPCODE, advancedReportsRequest.getZipCodeTo() == null ? null : advancedReportsRequest.getZipCodeFrom())
                        .lessThanOrEqualTo(ZIPCODE, advancedReportsRequest.getZipCodeTo() == null ? null : advancedReportsRequest.getZipCodeTo())
                        .build();
                specification = specification.or(subSpec);
            }
        }
        Page<PortLoanDetails> page = portLoanDetailsRepository.findAll(specification, pageable);
        return page.map(portLoanDetails -> {
            Optional<TaskRequest> taskRequestOptional = taskRequestRepository.findByDelLoanIdAndRequestTypeAndRequestStatus(RequestType.SETTLEMENT_REQUEST, portLoanDetails.getDelLoanId(), ApprovalStatus.APPROVED);
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
            if (taskRequestOptional.isPresent()) {
                TaskRequest taskRequest = taskRequestOptional.get();
                Optional<LoanSettlement> loanSettlementOptional = loanSettlementRepository.findByTaskRequestId(taskRequest.getId());
                if (loanSettlementOptional.isPresent()) {
                    LoanSettlement loanSettlement = loanSettlementOptional.get();
                    return new ReportsResponse(
                            portLoanDetails.getPortfolioName(),
                            portLoanDetails.getPortfolioNumber(),
                            portLoanDetails.getDelLoanId(),
                            portLoanDetails.getDelId(),
                            portLoanDetails.getAssignedStatus(),
                            portLoanDetails.getLoanStatus(),
                            portLoanDetails.getLoanSubStatus(),
                            portLoanDetailsInfo.getCurrentPhoneNumber(),
                            portLoanDetailsInfo.getCurrentPostalAddress(),
                            portLoanDetails.getZipcode(),
                            portLoanDetailsInfo.getAadhaarNumber(),
                            portLoanDetailsInfo.getPanCardNumber(),
                            portLoanDetails.getInitialLoanAmount(),
                            portLoanDetailsInfo.getPenalInterestValue(),
                            portLoanDetailsInfo.getInterestValue(),
                            portLoanDetails.getPrincipalOutstanding(),
                            portLoanDetails.getAmountOutstandingOnDate(),
                            portLoanDetailsInfo.getNoOfPayments(),
                            loanSettlement.getSettlementAmountAgreed(),
                            loanSettlement.getWaiverAmount(),
                            portLoanDetailsInfo.getNocSent(),
                            portLoanDetails.getDateOfLastPayment()
                    );
                } else
                    return getReports(portLoanDetails, portLoanDetailsInfo);
            } else
                return getReports(portLoanDetails, portLoanDetailsInfo);
        });
    }

    @Override
    public Page<RequestReportResponse> getRequestReports(Pageable pageable, List<RequestType> requestTypes, List<SeverityType> severityTypes, List<RequestStatusType> requestStatusTypes, Long assignedTo) {
        logger.info("ReportsServiceImpl - Inside getRequestReports method");
        Specification<TaskRequest> specification = new FilterBuilder<TaskRequest>()
                .in(REQUEST_TYPE, requestTypes)
                .in(SEVERITY_TYPE, severityTypes)
                .in(REQUEST_STATUS, requestStatusTypes)
                .equals(ASSIGNED_TO, assignedTo)
                .build();
        Page<TaskRequest> page = taskRequestRepository.findAll(specification, pageable);

        return page.map(taskRequest -> {
            if (taskRequest.getDelLoanId() != null) {
                Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
                PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
                PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
                return new RequestReportResponse(
                        taskRequest.getDelRequestNumber(),
                        taskRequest.getDelLoanId(),
                        taskRequest.getRequestType(),
                        taskRequest.getSeverityType(),
                        taskRequest.getRequestStatus(),
                        taskRequest.getAssignedTo(),
                        CommonUtils.getUsername(taskRequest.getCreatedBy()),
                        taskRequest.getCreationDate(),
                        portLoanDetails.getLenderId(),
                        portLoanDetailsInfo.getBorrowersName(),
                        portLoanDetails.getPortfolioName(),
                        portLoanDetails.getPortfolioNumber()
                );
            } else {
                return new RequestReportResponse(taskRequest.getDelRequestNumber(), taskRequest.getDelLoanId(), taskRequest.getRequestType(), taskRequest.getSeverityType(), taskRequest.getRequestStatus(),
                        taskRequest.getAssignedTo(), CommonUtils.getUsername(taskRequest.getCreatedBy()), taskRequest.getCreationDate());
            }
        });
    }

    @Override
    public Page<ReportsResponse> fetchDailyReports(List<String> portfolioName, List<String> portfolioNumber, List<LoanStatus> loanStatuses, List<LoanSubStatus> loanSubStatuses, TokenResponse tokenResponse, Pageable pageable) {
        logger.info("ReportsServiceImpl - Inside fetchDailyReports method");
        Specification<PortLoanDetails> specification = new FilterBuilder<PortLoanDetails>()
                .in(LOAN_STATUS, loanStatuses)
                .in(LOAN_SUB_STATUS, loanSubStatuses)
                .in(PORTFOLIO_NAME, portfolioName)
                .in(PORTFOLIO_NUMBER, portfolioNumber)
                .build();
        Page<PortLoanDetails> page = portLoanDetailsRepository.findAll(specification, pageable);
        return page.map(portLoanDetails -> {
            Optional<TaskRequest> taskRequestOptional = taskRequestRepository.findByDelLoanIdAndRequestTypeAndRequestStatus(
                    RequestType.SETTLEMENT_REQUEST,
                    portLoanDetails.getDelLoanId(),
                    ApprovalStatus.APPROVED
            );
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
            if (taskRequestOptional.isPresent()) {
                TaskRequest taskRequest = taskRequestOptional.get();
                Optional<LoanSettlement> loanSettlementOptional = loanSettlementRepository.findByTaskRequestId(taskRequest.getId());
                if (loanSettlementOptional.isPresent()) {
                    LoanSettlement loanSettlement = loanSettlementOptional.get();
                    return new ReportsResponse(
                            portLoanDetails.getPortfolioName(),
                            portLoanDetails.getPortfolioNumber(),
                            portLoanDetails.getDelLoanId(),
                            portLoanDetails.getDelId(),
                            portLoanDetails.getAssignedStatus(),
                            portLoanDetails.getLoanStatus(),
                            portLoanDetails.getLoanSubStatus(),
                            portLoanDetailsInfo.getCurrentPhoneNumber(),
                            portLoanDetailsInfo.getCurrentPostalAddress(),
                            portLoanDetails.getZipcode(),
                            portLoanDetailsInfo.getAadhaarNumber(),
                            portLoanDetailsInfo.getPanCardNumber(),
                            portLoanDetails.getInitialLoanAmount(),
                            portLoanDetailsInfo.getPenalInterestValue(),
                            portLoanDetailsInfo.getInterestValue(),
                            portLoanDetails.getPrincipalOutstanding(),
                            portLoanDetails.getAmountOutstandingOnDate(),
                            portLoanDetailsInfo.getNoOfPayments(),
                            loanSettlement.getSettlementAmountAgreed(),
                            loanSettlement.getWaiverAmount(),
                            portLoanDetailsInfo.getNocSent(),
                            portLoanDetails.getDateOfLastPayment()
                    );
                } else
                    return getReports(portLoanDetails, portLoanDetailsInfo);
            } else
                return getReports(portLoanDetails, portLoanDetailsInfo);
        });
    }

    @Override
    public Page<PrincipalRecoveredResponse> fetchPrincipalRecoveredReports(PrincipalRecoveredRequest principalRecoveredRequest, TokenResponse tokenResponse, Pageable pageable) {
        logger.info("ReportsServiceImpl - Inside fetchPrincipalRecoveredReports method");
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        List<List<PortLoanAssignee>> portLoanAssignees = userIdSet.stream().map(uid -> portLoanAssigneeRepository.findByAssignToUserId(uid)).collect(Collectors.toList());
        List<Long> portLoanId = new ArrayList<>();
        for (List<PortLoanAssignee> assigneeList : portLoanAssignees) {
            for (PortLoanAssignee assignee : assigneeList) {
                portLoanId.add(assignee.getPortLoanDetailsId());
            }
        }
        Specification<PortLoanDetails> specification = Specification.where(null);
        if (principalRecoveredRequest == null || principalRecoveredRequest.getPortfolio() == null || principalRecoveredRequest.getPortfolio().isEmpty()) {
            Specification<PortLoanDetails> subSpec = new FilterBuilder<PortLoanDetails>()
                    .in(ID, portLoanId)
                    .in(LOAN_STATUS, principalRecoveredRequest == null ? null : principalRecoveredRequest.getLoanStatuses() == null ? null : principalRecoveredRequest.getLoanStatuses().isEmpty() ? null : principalRecoveredRequest.getLoanStatuses())
                    .in(LOAN_SUB_STATUS, principalRecoveredRequest == null ? null : principalRecoveredRequest.getLoanSubStatuses() == null ? null : principalRecoveredRequest.getLoanSubStatuses().isEmpty() ? null : principalRecoveredRequest.getLoanSubStatuses())
                    .greaterThanOrEqualTo(ZIPCODE, principalRecoveredRequest == null ? null : principalRecoveredRequest.getZipCodeTo() == null ? null : principalRecoveredRequest.getZipCodeFrom())
                    .lessThanOrEqualTo(ZIPCODE, principalRecoveredRequest == null ? null : principalRecoveredRequest.getZipCodeTo() == null ? null : principalRecoveredRequest.getZipCodeTo())
                    .build();
            specification = specification.or(subSpec);
        } else {
            for (PortfolioNameAndNumber portfolioNameAndNumber : principalRecoveredRequest.getPortfolio()) {
                Specification<PortLoanDetails> subSpec = new FilterBuilder<PortLoanDetails>()
                        .in(ID, portLoanId)
                        .equals(PORTFOLIO_NAME, portfolioNameAndNumber.getPortfolioName())
                        .equals(PORTFOLIO_NUMBER, portfolioNameAndNumber.getPortfolioNumber())
                        .in(LOAN_STATUS, principalRecoveredRequest.getLoanStatuses() == null ? null : principalRecoveredRequest.getLoanStatuses().isEmpty() ? null : principalRecoveredRequest.getLoanStatuses())
                        .in(LOAN_SUB_STATUS, principalRecoveredRequest.getLoanSubStatuses() == null ? null : principalRecoveredRequest.getLoanSubStatuses().isEmpty() ? null : principalRecoveredRequest.getLoanSubStatuses())
                        .greaterThanOrEqualTo(ZIPCODE, principalRecoveredRequest.getZipCodeTo() == null ? null : principalRecoveredRequest.getZipCodeFrom())
                        .lessThanOrEqualTo(ZIPCODE, principalRecoveredRequest.getZipCodeTo() == null ? null : principalRecoveredRequest.getZipCodeTo())
                        .build();
                specification = specification.or(subSpec);
            }
        }
        Page<PortLoanDetails> page = portLoanDetailsRepository.findAll(specification, pageable);
        return page.map(portLoanDetails -> {
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
            return new PrincipalRecoveredResponse(portLoanDetails.getPortfolioName(),
                    portLoanDetails.getPortfolioNumber(),
                    portLoanDetailsInfo.getBorrowersName(),
                    portLoanDetails.getDelLoanId(),
                    portLoanDetails.getLenderId(), portLoanDetailsInfo.getCurrentPhoneNumber(),
                    portLoanDetails.getInitialLoanAmount(),
                    portLoanDetails.getPrincipalOutstanding(),
                    portLoanDetails.getAmountOutstandingOnDate(), null, null, null, null,
                    portLoanDetails.getZipcode(),
                    portLoanDetails.getLoanStatus(),
                    portLoanDetails.getLoanSubStatus(),
                    portLoanDetailsInfo.getNocSent());
        });
    }


    @Override
    public CreditBureauReportResponse sendCibilReport(CibilReportRequest cibilReportRequest) {
        logger.info("ReportsServiceImpl - Inside sendCibilReport method");

        Long batchNo;
        List<DpdResponse> dpdResponseList = new ArrayList<>();

        if (cibilReportRequest.getDelUniqueIdList() == null || cibilReportRequest.getDelUniqueIdList().isEmpty())
            throw new InvalidException(INVALID_LIST_SHOULD_HAVE_VALUE);

        batchNo = creditBureauReportRepository.findMaxBatchNo();

        batchNo = (batchNo == null) ? 1L : batchNo + 1L;

        for (String delUniqueId : cibilReportRequest.getDelUniqueIdList())
            dpdResponseList.add(loanService.getDpdForLoan(delUniqueId));
        for (DpdResponse dpdResponse : dpdResponseList)
            producer.uploadCibilReportRecord(new SendCibilReportDataInQueue(dpdResponse.getDelUniqueId(), batchNo, dpdResponse.getDpd()));

        return new CreditBureauReportResponse(batchNo, dpdResponseList);
    }

    @Override
    @Scheduled(cron = "0 0 0 ? * MON")
    @Scheduled(cron = "0 0 0 1 * ?")
    public void generateCibilReport() throws IOException {
        logger.info("ReportsServiceImpl - Inside generateCibilReport method");
        List<String> masterPortfolioList = masterPortfolioRepository.findDistinctByPortfolioName();
        if (!masterPortfolioList.isEmpty()) {
            for (String portfolioName : masterPortfolioList)
                saveCibilFile(portfolioName);
        }
    }
}