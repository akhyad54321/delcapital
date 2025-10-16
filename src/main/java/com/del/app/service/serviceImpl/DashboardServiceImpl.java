package com.del.app.service.serviceImpl;

import com.del.app.cache.PortfolioWiseAmountStatsCache;
import com.del.app.cache.PortfolioYearWiseAmountStatsCache;
import com.del.app.dto.MasterDTO;
import com.del.app.entity.*;
import com.del.app.enums.Gender;
import com.del.app.enums.*;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.*;
import com.del.app.request.DashboardPortfolioRequest;
import com.del.app.request.DashboardTeamPerformanceRequest;
import com.del.app.request.LoanInfoRequest;
import com.del.app.request.RequestStatisticsRequest;
import com.del.app.response.*;
import com.del.app.service.IDashboardService;
import com.del.app.service.serviceImpl.utils.DashboardServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.utils.ConstantsUtils.ZERO;
import static java.util.Map.entry;

@Service
public class DashboardServiceImpl extends DashboardServiceUtils implements IDashboardService {
    private static final Logger logger = LogManager.getLogger(DashboardServiceImpl.class);

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private UserServiceUtils userServiceUtils;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private MasterPortfolioRepository masterPortfolioRepository;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private PortfolioDetailsRepository portfolioDetailsRepository;

    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;

    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;


    @Override
    public RequestStatisticsResponse fetchRequestStatistics(RequestStatisticsRequest requestStatisticsRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("DashboardServiceImpl - Inside fetchRequestStatistics method");
        return getRequestStatistics(requestStatisticsRequest, tokenResponse);
    }

    @Override
    public List<MasterDTO> fetchAllMasters(TokenResponse tokenResponse, MasterType masterType, RoleType roleType) {
        logger.info("DashboardServiceImpl - Inside fetchAllMasters method");

        List<MasterDTO> masterDTOList = new ArrayList<>();

        if (masterType.equals(MasterType.ESCALATION))
            return Arrays.stream(Escalation.values()).map(escalation -> new MasterDTO(escalation.value())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.GENDER))
            return Arrays.stream(Gender.values()).map(gender -> new MasterDTO(gender.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.REQUEST_TYPE)){
            masterDTOList.add(new MasterDTO(RequestType.SETTLEMENT_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.NOC_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.ACCOUNT_SUPPRESSED_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.ACCOUNT_CLOSURE_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.ACCOUNT_SETTLEMENT_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.CHANGE_PROFILE_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.FORGOT_PASSWORD_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.PORTFOLIO_APPROVAL_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.UPDATE_LOAN_DETAILS_REQUEST.name()));
            masterDTOList.add(new MasterDTO(RequestType.DECEASED_ACCOUNT_REQUEST.name()));
            return masterDTOList;
        }

        else if (masterType.equals(MasterType.REQUEST_SUB_TYPE))
            return Arrays.stream(RequestSubType.values()).map(requestSubType -> new MasterDTO(requestSubType.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.APPROVAL_STATUS)){
            masterDTOList.add(new MasterDTO(ApprovalStatus.APPROVED.name()));
            masterDTOList.add(new MasterDTO(ApprovalStatus.REJECTED.name()));
            masterDTOList.add(new MasterDTO(ApprovalStatus.PENDING.name()));
            masterDTOList.add(new MasterDTO(ApprovalStatus.MODIFIED.name()));
            masterDTOList.add(new MasterDTO(ApprovalStatus.SEND_BACK.name()));
            return masterDTOList;
        }
        else if (masterType.equals(MasterType.REQUEST_STATUS_TYPE)){
            masterDTOList.add(new MasterDTO(RequestStatusType.PENDING.name()));
            masterDTOList.add(new MasterDTO(RequestStatusType.CLOSED.name()));
            return masterDTOList;
        }

        else if (masterType.equals(MasterType.PERIOD))
            return Arrays.stream(Period.values()).map(period -> new MasterDTO(period.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.LOAN_STATUS))
            return Arrays.stream(LoanStatus.values()).map(loanStatus -> new MasterDTO(loanStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.OPEN_LOAN_SUB_STATUS))
            return Arrays.stream(OpenLoanSubStatus.values()).map(openLoanSubStatus -> new MasterDTO(openLoanSubStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.CLOSED_LOAN_SUB_STATUS))
            return Arrays.stream(ClosedLoanSubStatus.values()).map(closedLoanSubStatus -> new MasterDTO(closedLoanSubStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.USER_STATUS))
            return Arrays.stream(UserStatus.values()).map(userStatus -> new MasterDTO(userStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.INSTALLMENT_TYPE))
            return Arrays.stream(InstallmentType.values()).map(installmentType -> new MasterDTO(installmentType.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.ROLE))
            return fetchRoleMasterType(tokenResponse);

        else if (masterType.equals(MasterType.PERMISSION))
            return permissionRepository.findAll().stream().map(Permission::getMasterDTO).collect(Collectors.toList());

        else if (masterType.equals(MasterType.TEMPLATE))
            return fetchTemplateMasterType(tokenResponse);

        else if (masterType.equals(MasterType.DAYS))
            return Arrays.stream(Days.values()).map(days -> new MasterDTO(days.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.PAYMENT_TEMPLATE))
            return fetchPaymentTemplateMasterType(tokenResponse);

        else if (masterType.equals(MasterType.PAYMENT_STATUS))
            return Arrays.stream(PaymentStatus.values()).map(paymentStatus -> new MasterDTO(paymentStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.TASK_TYPE))
            return Arrays.stream(TaskType.values()).map(taskType -> new MasterDTO(taskType.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.BUREAU_REPORTING))
            return Arrays.stream(BureauReporting.values()).map(bureauReporting -> new MasterDTO(bureauReporting.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.TASK_STATUS))
            return Arrays.stream(TaskStatus.values()).map(taskStatus -> new MasterDTO(taskStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.RANGE_TYPE))
            return Arrays.stream(RangeType.values()).map(rangeType -> new MasterDTO(rangeType.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.LOAN_SUB_STATUS))
            return Arrays.stream(LoanSubStatus.values()).map(loanSubStatus -> new MasterDTO(loanSubStatus.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.AMOUNT_TYPE))
            return Arrays.stream(AmountType.values()).map(amountType -> new MasterDTO(amountType.name())).collect(Collectors.toList());

        else if (masterType.equals(MasterType.TIME_LINE_TYPE))
            return Arrays.stream(TimeLineType.values()).map(timeLineType -> new MasterDTO(timeLineType.name())).collect(Collectors.toList());

         else
            throw new BadRequestException(ERROR_INVALID_MASTER_TYPE);
    }

    @Override
    public UserStatisticsResponse getUserStatistics(List<RoleType> roleType, TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside getUserStatistics method");
        if (tokenResponse.getRoleId() == RoleType.AdminTech.value())
            return getUserStatistics(roleType);
        else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    @Override
    public DashboardPortfolioResponse fetchDashboardPortfolioResponse(Date fromDate, Date toDate, TokenResponse tokenResponse) throws ParseException {
        logger.info("DashboardServiceImpl - Inside fetchDashboardPortfolioResponse method");

        if (fromDate != null) {
            fromDate = CommonUtils.getFormattedDate(fromDate);
            if (!CommonUtils.isCorrectDateFormat(fromDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (toDate != null) {
                toDate = CommonUtils.getFormattedDate(toDate);

                if (!CommonUtils.isCorrectDateFormat(toDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(fromDate, toDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            return new DashboardPortfolioResponse(
                    portfolioDetailsRepository.countByIsActiveAndUploadTypeAndCreationDate(true, PortUploadType.New, fromDate, toDate),
                    portfolioDetailsRepository.countByIsActiveAndUploadTypeAndCreationDate(false, PortUploadType.New, fromDate, toDate),
                    taskRequestRepository.findCountOfTaskByRequestTypeAndApprovalStatusAndPeriod(RequestType.PORTFOLIO_APPROVAL_REQUEST, fromDate, toDate, ApprovalStatus.REJECTED),
                    taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.PORTFOLIO_APPROVAL_REQUEST, null, null, fromDate, toDate)
            );
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminData.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())) {
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
            return new DashboardPortfolioResponse(
                    portfolioDetailsRepository.countByIsActiveAndUploadTypeAndCreationDate(true, PortUploadType.New, fromDate, toDate),
                    portfolioDetailsRepository.countByIsActiveAndUploadTypeAndCreationDate(false, PortUploadType.New, fromDate, toDate),
                    taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndApprovalStatusAndPeriodAndUserIds(RequestType.PORTFOLIO_APPROVAL_REQUEST, null, fromDate, toDate, ApprovalStatus.REJECTED, userIdSet),
                    taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.PORTFOLIO_APPROVAL_REQUEST, null, fromDate, toDate, userIdSet));
        }
        throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
    }

    @Override
    public DashboardPortStatisticsResponse fetchPortfolioStatistics(TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside fetchPortfolioStatistics method");
        BigDecimal defaultValue = BigDecimal.ZERO;
        BigDecimal amountCollected = BigDecimal.ZERO;
        BigDecimal amountOutstanding = BigDecimal.ZERO;
        BigDecimal percentageOfAmountCollected = BigDecimal.ZERO;
        BigDecimal percentageOfAmountOutstanding = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PortfolioStatisticsResponse> portfolioStatisticsResponseList = new ArrayList<>();
        List<LoanStatisticsResponse> loanStatisticsResponseList = new ArrayList<>();
        List<TotalAmountCollectedResponse> totalAmountCollectedResponseList = new ArrayList<>();

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())) {
            Long totalCountOfPortfolio = portLoanDetailsRepository.countByIsActive(Boolean.TRUE);

            loanStatisticsResponseList = portLoanDetailsRepository.findDistinctLoanStatus().stream()
                    .map(loanStatus -> {
                        Long countOfLoanStatus = portLoanDetailsRepository.countByLoanStatusAndIsActive(loanStatus, Boolean.TRUE);
                        if (countOfLoanStatus != ZERO) {
                            BigDecimal percentageOfLoanStatus = BigDecimal.valueOf(countOfLoanStatus)
                                    .divide(BigDecimal.valueOf(totalCountOfPortfolio), 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            return new LoanStatisticsResponse(loanStatus.name(), percentageOfLoanStatus, countOfLoanStatus);
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            amountCollected = portLoanDetailsRepository.sumOfTotalCollectionOfActivePortfolios(Boolean.TRUE);
            amountCollected = amountCollected != null ? amountCollected : defaultValue;

            amountOutstanding = portLoanDetailsRepository.sumOfTotalOutstandingOfActivePortfolios(Boolean.TRUE);
            amountOutstanding = amountOutstanding != null ? amountOutstanding : defaultValue;

            if (amountCollected.compareTo(defaultValue) != 0 && amountOutstanding.compareTo(defaultValue) != 0) {
                totalAmount = amountCollected.add(amountOutstanding);
                percentageOfAmountCollected = amountCollected.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                percentageOfAmountOutstanding = amountOutstanding.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                totalAmountCollectedResponseList.add(new TotalAmountCollectedResponse(AMOUNT_COLLECTED, percentageOfAmountCollected, amountCollected));
                totalAmountCollectedResponseList.add(new TotalAmountCollectedResponse(AMOUNT_OUTSTANDING, percentageOfAmountOutstanding, amountOutstanding));
            }

            return new DashboardPortStatisticsResponse(
                    totalCountOfPortfolio,
                    loanStatisticsResponseList,
                    totalAmountCollectedResponseList,
                    totalAmount
            );
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
            Long totalCountOfPortfolio = portLoanDetailsRepository.countByAssignToUserIdsIn(userIdSet);

            loanStatisticsResponseList = portLoanDetailsRepository.findDistinctLoanStatusByAssignToUserIdsAndIsActive(userIdSet,Boolean.TRUE).stream()
                    .map(loanStatus -> {
                        Long countOfLoanStatus = portLoanDetailsRepository.countByLoanStatusAndAssignToUserIdsInAndIsActive(loanStatus, userIdSet,Boolean.TRUE);
                        if (countOfLoanStatus != ZERO) {
                            BigDecimal percentageOfLoanStatus = BigDecimal.valueOf(countOfLoanStatus)
                                    .divide(BigDecimal.valueOf(totalCountOfPortfolio), 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            return new LoanStatisticsResponse(loanStatus.name(), percentageOfLoanStatus, countOfLoanStatus);
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            amountCollected = portLoanDetailsRepository.sumOfTotalCollectionOfPortfoliosByAssignToUserIdsAndIsActive(userIdSet,Boolean.TRUE);
            amountOutstanding = portLoanDetailsRepository.sumOfTotalOutstandingOfPortfoliosByAssignToUserIdsAndIsActive(userIdSet,Boolean.TRUE);
            amountCollected = amountCollected != null ? amountCollected : defaultValue ;
            amountOutstanding = amountOutstanding != null ? amountOutstanding : defaultValue;
            if (amountCollected.compareTo(defaultValue) != 0 && amountOutstanding.compareTo(defaultValue) != 0) {
                totalAmount = amountCollected.add(amountOutstanding);
                percentageOfAmountCollected = amountCollected.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                percentageOfAmountOutstanding = amountOutstanding.divide(totalAmount, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                totalAmountCollectedResponseList.add(new TotalAmountCollectedResponse(AMOUNT_COLLECTED, percentageOfAmountCollected, amountCollected));
                totalAmountCollectedResponseList.add(new TotalAmountCollectedResponse(AMOUNT_OUTSTANDING, percentageOfAmountOutstanding, amountOutstanding));
            }

            return new DashboardPortStatisticsResponse(
                    totalCountOfPortfolio,
                    loanStatisticsResponseList,
                    totalAmountCollectedResponseList,
                    totalAmount
            );
        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    @Override
    public DashboardPortLoansResponse fetchDashboardPortfolioLoans(DashboardPortfolioRequest dashboardPortfolioRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("DashboardServiceImpl - Inside fetchDashboardPortfolioLoans method");

        Date fromDate = dashboardPortfolioRequest.getFromDate();
        Date toDate = dashboardPortfolioRequest.getToDate();
        BigDecimal defaultValue = BigDecimal.ZERO;
        List<TotalNoOfLoanAccountResponse> totalNoOfLoanAccountResponseList = new ArrayList<>();
        List<InitialLoanAmountResponse> initialLoanAmountResponseList = new ArrayList<>();
        List<TotalCollectionResponse> totalCollectionResponseList = new ArrayList<>();
        List<TotalOutstandingResponse> totalOutstandingResponseList = new ArrayList<>();

        if (fromDate != null) {
            fromDate = CommonUtils.getFormattedDate(fromDate);
            if (!CommonUtils.isCorrectDateFormat(fromDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (toDate != null) {
                toDate = CommonUtils.getFormattedDate(toDate);

                if (!CommonUtils.isCorrectDateFormat(toDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(fromDate, toDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        if (dashboardPortfolioRequest.getRangeType() != null && fromDate != null) {
            toDate = CommonUtils.calculateEndDate(fromDate, dashboardPortfolioRequest.getRangeType());
            if (Boolean.FALSE.equals(CommonUtils.calculateEndDate(fromDate, toDate, dashboardPortfolioRequest.getRangeType())))
                throw new InvalidException(ERROR_INVALID_DATE_RANGE);
        }

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())) {
            Long totalCountOfPortfolio = portLoanDetailsRepository.countByIsActiveAndPeriod(Boolean.TRUE, fromDate, toDate);
            BigDecimal totalInitialLoanAmountGiven = portLoanDetailsRepository.sumOfInitialLoanAmountGivenByIsActiveAndPeriod(Boolean.TRUE, fromDate, toDate);
            BigDecimal totalAmountCollected = portLoanDetailsRepository.sumOfAmountCollectedByIsActiveAndPeriod(Boolean.TRUE, fromDate, toDate);
            BigDecimal totalAmountOutstanding = portLoanDetailsRepository.sumOfAmountOutstandingOnDateByIsActiveAndPeriod(Boolean.TRUE, fromDate, toDate);
            List<String> portfolioNameList = masterPortfolioRepository.findAllPortfolioName(Boolean.TRUE);
            for (String portfolioName : portfolioNameList) {

                Optional<BigDecimal> optionalAmountCollected = Optional.of(Optional.ofNullable(
                        portLoanDetailsRepository.sumOfCollectionByActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE, portfolioName, null, fromDate, toDate)
                ).orElse(defaultValue));
                optionalAmountCollected
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal collectionPercentage = amount
                                    .divide(totalAmountCollected, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalCollectionResponseList.add(new TotalCollectionResponse(portfolioName, amount, collectionPercentage));
                        });

                Optional<BigDecimal> optionalAmountOutstanding = Optional.of(Optional.ofNullable(
                        portLoanDetailsRepository.sumOfOutstandingByActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE, portfolioName, null, fromDate, toDate)
                ).orElse(defaultValue));
                optionalAmountOutstanding
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal outstandingPercentage = amount
                                    .divide(totalAmountOutstanding, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalOutstandingResponseList.add(new TotalOutstandingResponse(portfolioName, amount, outstandingPercentage));
                        });

                Optional<BigDecimal> optionalInitialLoanAmountGiven = Optional.of(Optional.ofNullable(
                        portLoanDetailsRepository.sumOfInitialLoanAmountOrActivePortNameOrNumberOrPeriod(Boolean.TRUE, portfolioName, null, fromDate, toDate)
                ).orElse(defaultValue));
                optionalInitialLoanAmountGiven
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal initialLoanAmountPercentage = amount
                                    .divide(totalInitialLoanAmountGiven, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            initialLoanAmountResponseList.add(new InitialLoanAmountResponse(portfolioName, amount, initialLoanAmountPercentage));
                        });

                Optional<Long> optionalTotalNoOfLoan = Optional.of(Optional.ofNullable(
                        portLoanDetailsRepository.countActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE, portfolioName, null, fromDate, toDate)
                ).orElse(ZERO));
                optionalTotalNoOfLoan
                        .filter(noOfLoans -> !noOfLoans.equals(ZERO))
                        .ifPresent(noOfLoans -> {
                            BigDecimal noOfLoansPercentage = BigDecimal.valueOf(noOfLoans)
                                    .divide(BigDecimal.valueOf(totalCountOfPortfolio), 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalNoOfLoanAccountResponseList.add(new TotalNoOfLoanAccountResponse(portfolioName, noOfLoans, noOfLoansPercentage));
                        });
            }
            return new DashboardPortLoansResponse(totalNoOfLoanAccountResponseList, initialLoanAmountResponseList, totalCollectionResponseList, totalOutstandingResponseList, totalCountOfPortfolio, totalInitialLoanAmountGiven, totalAmountCollected, totalAmountOutstanding);

        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
            Long totalCountOfPortfolio = portLoanDetailsRepository.countByIsActiveAndAssignToUserIdsAndPeriod(Boolean.TRUE, userIdSet, fromDate, toDate);
            BigDecimal totalInitialLoanAmountGiven = portLoanDetailsRepository.sumOfInitialLoanAmountGivenByIsActiveAndAssignToUserIdsAndPeriod(Boolean.TRUE, userIdSet, fromDate, toDate);
            BigDecimal totalAmountCollected = portLoanDetailsRepository.sumOfAmountCollectedByAssignToUserIdsAndIsActiveAndPeriod(userIdSet, Boolean.TRUE, fromDate, toDate);
            BigDecimal totalAmountOutstanding = portLoanDetailsRepository.sumOfAmountOutstandingOnDateByAssignToUserIdsIsActiveAndPeriod(userIdSet, Boolean.TRUE, fromDate, toDate);

            List<String> portfolioNameList = portLoanDetailsRepository.findPortfolioNameByAssignToUserIdsAndIsActive(userIdSet, Boolean.TRUE);
            for (String portfolioName : portfolioNameList) {

                Optional<BigDecimal> optionalAmountCollected = Optional.of(Optional.ofNullable(portLoanDetailsRepository.sumOfCollectionByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(portfolioName, null, fromDate, toDate, userIdSet, Boolean.TRUE)).orElse(defaultValue));
                optionalAmountCollected
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal collectionPercentage = amount
                                    .divide(totalAmountCollected, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalCollectionResponseList.add(new TotalCollectionResponse(portfolioName, amount, collectionPercentage));
                        });

                Optional<BigDecimal> optionalAmountOutstanding = Optional.of(Optional.ofNullable(portLoanDetailsRepository.sumOfOutstandingByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAnsIsActive(portfolioName, null, fromDate, toDate, userIdSet,Boolean.TRUE)).orElse(defaultValue));
                optionalAmountOutstanding
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal collectionPercentage = amount
                                    .divide(totalAmountOutstanding, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalOutstandingResponseList.add(new TotalOutstandingResponse(portfolioName, amount, collectionPercentage));
                        });

                Optional<BigDecimal> optionalInitialLoanAmount = Optional.of(Optional.ofNullable(portLoanDetailsRepository.sumOfInitialLoanAmountOrPortNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(portfolioName, null, fromDate, toDate, userIdSet,Boolean.TRUE)).orElse(defaultValue));
                optionalInitialLoanAmount
                        .filter(amount -> amount.compareTo(BigDecimal.ZERO) != 0)
                        .ifPresent(amount -> {
                            BigDecimal initialLoanAmountPercentage = amount
                                    .divide(totalInitialLoanAmountGiven, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            initialLoanAmountResponseList.add(new InitialLoanAmountResponse(portfolioName, amount, initialLoanAmountPercentage));
                        });

                Optional<Long> optionalTotalNoOfLoan = Optional.ofNullable(portLoanDetailsRepository.countOfPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(portfolioName, null, fromDate, toDate, userIdSet,Boolean.TRUE));
                optionalTotalNoOfLoan
                        .filter(count -> !count.equals(ZERO))
                        .ifPresent(count -> {
                            BigDecimal noOfLoansPercentage = BigDecimal.valueOf(count)
                                    .divide(BigDecimal.valueOf(totalCountOfPortfolio), 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            totalNoOfLoanAccountResponseList.add(new TotalNoOfLoanAccountResponse(portfolioName, count, noOfLoansPercentage));
                        });
            }
            return new DashboardPortLoansResponse(totalNoOfLoanAccountResponseList, initialLoanAmountResponseList, totalCollectionResponseList, totalOutstandingResponseList, totalCountOfPortfolio, totalInitialLoanAmountGiven, totalAmountCollected, totalAmountOutstanding);

        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    @Override
    public DashboardTeamPerformanceResponse fetchTeamPerformance(DashboardTeamPerformanceRequest dashboardTeamPerformanceRequest, TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside fetchTeamPerformance method");
        List<Map.Entry<String, BigDecimal>> teamPerformanceCollection = new ArrayList<>();
        BigDecimal defaultValue = BigDecimal.ZERO;
        BigDecimal collectedAmount;
        Date fromDate = dashboardTeamPerformanceRequest.getFromDate();
        Date toDate = dashboardTeamPerformanceRequest.getToDate();
        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            if (dashboardTeamPerformanceRequest.getUserId() != null) {
                Long userId = dashboardTeamPerformanceRequest.getUserId();
                Long roleId = userRolesRepository.findRoleIdByUserId(userId);
                if (roleId == null) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                if (roleId != RoleType.AdminOps.value()) {
                    throw new BadRequestException(ERROR_INVALID_ROLE_TYPE);
                }
                Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
                if (optionalUserRoles.isEmpty()) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                UserRoles userRoles = optionalUserRoles.get();
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(), null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoles.getId()), collectedAmount));
                return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
            }
            List<UserRoles> userRolesList = userRolesRepository.findAllByRoleId((long) RoleType.AdminOps.value());
            List<Long> userRoleIdList = userRolesList.stream().map(UserRoles::getId).collect(Collectors.toList());
            for (Long userRoleId : userRoleIdList) {
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoleId), collectedAmount));
            }
            return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name())) {
            if (dashboardTeamPerformanceRequest.getUserId() != null) {
                Long userId = dashboardTeamPerformanceRequest.getUserId();
                Long roleId = userRolesRepository.findRoleIdByUserId(userId);
                if (roleId == null) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                if (roleId != RoleType.TeamLeadOps.value()) {
                    throw new BadRequestException(ERROR_INVALID_ROLE_TYPE);
                }
                Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
                if (optionalUserRoles.isEmpty()) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                UserRoles userRoles = optionalUserRoles.get();
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(), null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoles.getId()), collectedAmount));
                return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
            }
            List<UserRoles> parentUserIdList = userRolesRepository.findAllByParentUserId(tokenResponse.getUserId());
            List<Long> userRoleIdList = parentUserIdList.stream().map(UserRoles::getId).collect(Collectors.toList());
            for (Long userRoleId : userRoleIdList) {
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoleId), collectedAmount));
            }
            return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            if (dashboardTeamPerformanceRequest.getUserId() != null) {
                Long userId = dashboardTeamPerformanceRequest.getUserId();
                Long roleId = userRolesRepository.findRoleIdByUserId(userId);
                if (roleId == null) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                if (roleId != RoleType.AgentOps.value()) {
                    throw new BadRequestException(ERROR_INVALID_ROLE_TYPE);
                }
                Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
                if (optionalUserRoles.isEmpty()) {
                    throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
                }
                UserRoles userRoles = optionalUserRoles.get();
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(), null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoles.getId()), collectedAmount));
                return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
            }
            List<UserRoles> parentUserIdList = userRolesRepository.findAllByParentUserId(tokenResponse.getUserId());
            List<Long> userRoleIdList = parentUserIdList.stream().map(UserRoles::getId).collect(Collectors.toList());
            for (Long userRoleId : userRoleIdList) {
                Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE);
                collectedAmount = paymentHistoryRepository.findSumOfAmountCollectedByUserId(userIdSet, fromDate, toDate);
                collectedAmount = collectedAmount != null ? collectedAmount : defaultValue;
                if (!collectedAmount.equals(defaultValue))
                    teamPerformanceCollection.add(entry(userRepository.findUsernameByUserId(userRoleId), collectedAmount));
            }
            return new DashboardTeamPerformanceResponse(teamPerformanceCollection);
        } else
            throw new NotFoundException(ERROR_INVALID_ROLE_TYPE);
    }

    @Override
    public LoanInfoResponse fetchLoanInfo(LoanInfoRequest loanInfoRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("DashboardServiceImpl - Inside fetchLoanInfo method");
        String portfolioName = loanInfoRequest.getPortfolioName();
        String portfolioNumber = loanInfoRequest.getPortfolioNumber();
        Date fromDate = loanInfoRequest.getFromDate();
        Date toDate = loanInfoRequest.getToDate();
        if (fromDate != null) {
            fromDate = CommonUtils.getFormattedDate(fromDate);
            if (!CommonUtils.isCorrectDateFormat(fromDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (toDate != null) {
                toDate = CommonUtils.getFormattedDate(toDate);

                if (!CommonUtils.isCorrectDateFormat(toDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(fromDate, toDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        Long directTransferRequest = taskRequestRepository.countByRequestTypeAndAssignedTo(tokenResponse.getUserId(), RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST, fromDate, toDate, portfolioName, portfolioNumber);
        BigDecimal totalCollectionDone = portLoanDetailsRepository.sumOfAmountCollectedByUserId(tokenResponse.getUserId(), fromDate, toDate, portfolioName, portfolioNumber);
        Long closedAccount = portLoanAssigneeRepository.countOfClosedAccountsByUserId(tokenResponse.getUserId(), LoanStatus.CLOSED, fromDate, toDate, portfolioName, portfolioNumber);
        Long settledAccount = portLoanDetailsRepository.countOfSettledLoansByUserId(tokenResponse.getUserId(), LoanStatus.SETTLED, fromDate, toDate, portfolioName, portfolioNumber);
        Long nocCertificateSent = portLoanDetailsInfoRepository.countOfNocSentByUserId(tokenResponse.getUserId(), Boolean.TRUE, fromDate, toDate, portfolioName, portfolioNumber);
        Long settlementOffersReleased = taskRequestRepository.countOfSettlementOfferReleased(RequestType.SETTLEMENT_REQUEST, ApprovalStatus.APPROVED, tokenResponse.getUserId(), fromDate, toDate, portfolioName, portfolioNumber);
        return new LoanInfoResponse(directTransferRequest, totalCollectionDone, closedAccount, settledAccount, settlementOffersReleased, nocCertificateSent);
    }

    @Override
    public List<RecentlyUpdatedAccountsResponse> fetchRecentlyUpdatedAccounts(TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside fetchRecentlyUpdatedAccounts method");

        List<PortLoanDetails> portLoanDetailsList = portLoanDetailsRepository.fetchRecentlyUpdatedAccounts(tokenResponse.getUserId(), LoanStatus.ESCALATED.name());
        return portLoanDetailsList.stream().map(portLoanDetails -> (new RecentlyUpdatedAccountsResponse(portLoanDetails.getDelLoanId(), portLoanDetails.getLenderId(), portLoanDetailsInfoRepository.findBorrowersNameByPortLoanDetailsId(portLoanDetails.getId()), portLoanDetails.getPortfolioName(), portLoanDetails.getPortfolioNumber(), portLoanDetails.getInitialLoanAmount()))).collect(Collectors.toList());
    }

    @Override
    public FinanceDashBoardResponse fetchPaymentInfo(TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside fetchPaymentInfo method");
        List<PaymentStatus> suspenseList = List.of(PaymentStatus.SUSPENSE);
        List<PaymentStatus> operationResolvedList = List.of(PaymentStatus.PAYMENT_DIRECT_TRANSFER_MATCH);
        List<PaymentStatus> financeResolvedList = List.of(PaymentStatus.PAYMENT_GATEWAY_MATCH, PaymentStatus.ORIGINAL_LENDER_SETTLEMENT_MATCH, PaymentStatus.MANUAL_MATCH, PaymentStatus.LEDGER_TRANSFER);

        FinanceDashBoardResponse financeDashBoardResponse = new FinanceDashBoardResponse();
        financeDashBoardResponse.setPendingSuspenseEntries(paymentAccountStatementRepository.getCountByPaymentStatus(suspenseList));
        financeDashBoardResponse.setResolvedThroughFinanceTeam(paymentAccountStatementRepository.getCountByPaymentStatus(financeResolvedList));
        financeDashBoardResponse.setResolvedThroughOperationTeam(paymentAccountStatementRepository.getCountByPaymentStatus(operationResolvedList));

        financeDashBoardResponse.setBankStatementAllRecordsUploaded(paymentDetailsRepository.findtotalAccountsByTemplateId(tokenResponse.getUserId().toString(), PAYMENT_ACCOUNT_STATEMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setBankStatementSuccessfulRecords(paymentDetailsRepository.findSuccessAccountsByTemplateId(tokenResponse.getUserId().toString(), PAYMENT_ACCOUNT_STATEMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setBankStatementErrorRecords(paymentDetailsRepository.findErrorAccountsByTemplateId(tokenResponse.getUserId().toString(), PAYMENT_ACCOUNT_STATEMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setBankStatementDuplicateRecords(paymentDetailsRepository.findDuplicateAccountsByTemplateId(tokenResponse.getUserId().toString(), PAYMENT_ACCOUNT_STATEMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setBankStatementTemplateId((long) TemplateType.PAYMENT_ACCOUNT_STATEMENT.value());
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        Set<String> setOfUserId = userIdSet.stream().map(String::valueOf).collect(Collectors.toSet());

        financeDashBoardResponse.setPaymentGatewayAllRecordsUploaded(paymentDetailsRepository.findPaymentGatewayTotalAccountsByTemplateId(setOfUserId, PAYMENT_GATEWAY_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setPaymentGatewaySuccessfulRecords(paymentDetailsRepository.findPaymentGatewaySuccessAccountsByTemplateId(setOfUserId, PAYMENT_GATEWAY_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setPaymentGatewayErrorRecords(paymentDetailsRepository.findPaymentGatewayErrorAccountsByTemplateId(setOfUserId, PAYMENT_GATEWAY_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setPaymentGatewayDuplicateRecords(paymentDetailsRepository.findPaymentGatewayDuplicateAccountsByTemplateId(setOfUserId, PAYMENT_GATEWAY_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setPaymentGatewayTemplateId((long) TemplateType.PAYMENT_GATEWAY.value());

        financeDashBoardResponse.setOriginalLenderAllRecordsUploaded(paymentDetailsRepository.findPaymentGatewayTotalAccountsByTemplateId(setOfUserId, PAYMENT_ORIGINAL_LENDER_SETTLTMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setOriginalLenderSuccessfulRecords(paymentDetailsRepository.findPaymentGatewaySuccessAccountsByTemplateId(setOfUserId, PAYMENT_ORIGINAL_LENDER_SETTLTMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setOriginalLenderErrorRecords(paymentDetailsRepository.findPaymentGatewayErrorAccountsByTemplateId(setOfUserId, PAYMENT_ORIGINAL_LENDER_SETTLTMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setOriginalLenderDuplicateRecords(paymentDetailsRepository.findPaymentGatewayDuplicateAccountsByTemplateId(setOfUserId, PAYMENT_ORIGINAL_LENDER_SETTLTMENT_TEMPLATE_ID, LocalDate.now().toString()));
        financeDashBoardResponse.setOriginalLenderTemplateId((long) TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value());

        return financeDashBoardResponse;
    }

    @Override
    public Map<String, AmountStatisticsResponse> fetchPortfolioWiseAmountStatistics(TimeLineType timeLineType) {
        logger.info("DashboardServiceImpl - Inside fetchPortfolioWiseAmountStatistics method");
        return PortfolioWiseAmountStatsCache.getPortfolioAmountStats(timeLineType);
    }

    @Override
    public YearWiseAmountStatistics fetchYearWiseAmountStatistics(String portfolioName, Integer year, TokenResponse tokenResponse) {
        logger.info("DashboardServiceImpl - Inside fetchYearWiseAmountStatistics method");
        return new YearWiseAmountStatistics(PortfolioYearWiseAmountStatsCache.getPortfolioMapByPortfolionameAndYear(portfolioName,year));
    }
}