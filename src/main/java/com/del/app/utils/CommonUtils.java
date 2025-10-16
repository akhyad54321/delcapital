package com.del.app.utils;

import com.del.app.cache.PortfolioWiseAmountStatsCache;
import com.del.app.cache.PortfolioYearWiseAmountStatsCache;
import com.del.app.dto.AlternateLenderDTO;
import com.del.app.dto.PermissionDTO;
import com.del.app.dto.UserRolesDTO;
import com.del.app.entity.*;
import com.del.app.enums.Gender;
import com.del.app.enums.*;
import com.del.app.enums.Period;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.properties.JwtProperties;
import com.del.app.properties.OTP;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.ValidateOtpRequest;
import com.del.app.response.TokenResponse;
import com.del.app.service.serviceImpl.utils.async.UpdatePortfolioCacheInQueue;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.*;
import static com.del.app.constants.ValidationConstants.*;
import static com.del.app.utils.ConstantsUtils.MASK_REGEX;
import static com.del.app.utils.ConstantsUtils.PORT_EXCEL_DATE_FORMAT;
import static com.del.app.utils.ExcelUtils.convertIntoString;

@Component
public class CommonUtils {

    private static final Logger logger = LogManager.getLogger(CommonUtils.class);
    private static UserPermissionsRepository userPermissionsRepository;
    private static OtpTraceRepository otpTraceRepository;
    private static UserRolesRepository userRolesRepository;
    private static PermissionRepository permissionRepository;
    private static AlternateLenderRepository alternateLenderRepository;
    private static MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    private static JwtProperties properties;
    private static OTP otpPath;
    private static UserRepository userRepository;
    private static DocumentPath documentPath;
    private static PaymentHistoryRepository paymentHistoryRepository;
    private static PortfolioDetailsRepository portfolioDetailsRepository;
    private static JMSProducer producer;

    @Autowired
    public CommonUtils(OtpTraceRepository otpTraceRepository, UserRolesRepository userRolesRepository, PermissionRepository permissionRepository,
                       AlternateLenderRepository alternateLenderRepository, JwtProperties properties, OTP otpPath, UserRepository userRepository,
                       UserPermissionsRepository userPermissionsRepository, MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository,
                       DocumentPath documentPath, PaymentHistoryRepository paymentHistoryRepository, PortfolioDetailsRepository portfolioDetailsRepository,JMSProducer producer) {
        CommonUtils.otpTraceRepository = otpTraceRepository;
        CommonUtils.userRolesRepository = userRolesRepository;
        CommonUtils.permissionRepository = permissionRepository;
        CommonUtils.alternateLenderRepository = alternateLenderRepository;
        CommonUtils.properties = properties;
        CommonUtils.otpPath = otpPath;
        CommonUtils.userRepository = userRepository;
        CommonUtils.userPermissionsRepository = userPermissionsRepository;
        CommonUtils.masterExcelHeadersTemplateRepository = masterExcelHeadersTemplateRepository;
        CommonUtils.documentPath = documentPath;
        CommonUtils.paymentHistoryRepository = paymentHistoryRepository;
        CommonUtils.portfolioDetailsRepository = portfolioDetailsRepository;
        CommonUtils.producer = producer;
    }

    public static UserRolesDTO getUserRolesDTOByUserId(Long userId) {
        Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
        return optionalUserRoles.map(UserRoles::getUserRolesDTO).orElse(null);
    }

    public static List<PermissionDTO> getPermissionDTOByUserId(Long userId) {
        List<UserPermissions> userPermissionsList = userPermissionsRepository.findAllByUserId(userId);
        List<PermissionDTO> permissionDTOList = new ArrayList<>();
        for (UserPermissions userPermissions : userPermissionsList) {
            Permission permission = permissionRepository.findById(userPermissions.getPermissionId()).get();
            PermissionDTO permissionDTO = permission.getPermissionDTO();
            if (userPermissions.getEditAccess() != null)
                permissionDTO.setEditAccess(userPermissions.getEditAccess());
            permissionDTO.setIconUrl(documentPath.getMenuIcon() + permissionDTO.getIconUrl());
            permissionDTOList.add(permissionDTO);
        }
        permissionDTOList.sort(Comparator.comparing(PermissionDTO::getSequenceNumber, Comparator.nullsFirst(Comparator.naturalOrder())));
        return permissionDTOList;
    }

    public static List<AlternateLenderDTO> getAlternateLenderDTO(String lenderCode) {

        List<AlternateLender> alternateLenderList = alternateLenderRepository.findAllByLenderCodeAndIsDeleted(lenderCode, Boolean.FALSE);

        if (!alternateLenderList.isEmpty())
            return alternateLenderList.stream().map(AlternateLender::getAlternateLenderDTO).collect(Collectors.toList());
        return Collections.emptyList();
    }

    public static Boolean validateOtp(ValidateOtpRequest validateOtpRequest) {
        logger.info("CommonUtils - Inside validateOtp method");
        OtpTrace otpTrace = otpTraceRepository.findByUuidAndOtpAndIsValidated(validateOtpRequest.getUuid(), validateOtpRequest.getOtp(), Boolean.FALSE);
        if (Objects.isNull(otpTrace))
            return Boolean.FALSE;
        else {
            Optional<OtpTrace> optionalOtpTrace = otpTraceRepository.findFirstByUserIdAndTypeOrderByIdDesc(otpTrace.getUserId(), NotificationType.valueOf(validateOtpRequest.getNotificationType()));
            if (optionalOtpTrace.isEmpty())
                throw new InvalidException(ERROR_INVALID_SECURITY_CODE);
            if (!otpTrace.getUuid().equals(optionalOtpTrace.get().getUuid()))
                throw new InvalidException(ERROR_INVALID_SECURITY_CODE);
            if (ChronoUnit.MILLIS.between(getLocalDateTime(otpTrace.getCreationDate()), LocalDateTime.now()) > otpPath.getOtpExpiry())
                throw new InvalidException(ERROR_EXPIRED_SECURITY_CODE);
            otpTrace.setIsValidated(Boolean.TRUE);
            otpTraceRepository.save(otpTrace);
            return Boolean.TRUE;
        }
    }

    public static LocalDateTime getLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    public static LocalDate getLocalDate(Date date) {
        if (date == null)
            return null;
        Instant instant = date.toInstant();
        return LocalDate.ofInstant(instant, ZoneId.systemDefault());
    }

    public static String encodePassword(String password) {
        password = BCrypt.hashpw(password, BCrypt.gensalt());
        return password;
    }

    public static boolean checkPassword(String password, String dbPassword) {
        return BCrypt.checkpw(password, dbPassword);
    }

    public static TokenResponse getTokenResponse(String token) {
        Claims claims = Jwts.parser().setSigningKey(properties.getSecretKey()).parseClaimsJws(token.substring(7)).getBody();
        return new TokenResponse(Long.valueOf(claims.get(CLAIM_USERID).toString()), Long.valueOf(claims.get(CLAIM_USER_ROLE_ID).toString()), claims.get(CLAIM_EMAIL).toString(),
                claims.get(CLAIM_FULLNAME).toString(), claims.get(CLAIM_USERNAME).toString(), claims.get(CLAIM_AUTHORITIES).toString(), Long.valueOf(claims.get(CLAIM_ROLE_ID).toString()));
    }

    public static RoleType getRoleNew(String role) {
        if (role.equals(RoleType.SuperAdmin.name()) || role.equals("101"))
            return RoleType.SuperAdmin;

        else if (role.equals(RoleType.AgentData.name()) || role.equals("102"))
            return RoleType.AgentData;
        else if (role.equals(RoleType.TeamLeadData.name()) || role.equals("103"))
            return RoleType.TeamLeadData;
        else if (role.equals(RoleType.AdminData.name()) || role.equals("104"))
            return RoleType.AdminData;

        else if (role.equals(RoleType.AgentOps.name()) || role.equals("105"))
            return RoleType.AgentOps;
        else if (role.equals(RoleType.TeamLeadOps.name()) || role.equals("106"))
            return RoleType.TeamLeadOps;
        else if (role.equals(RoleType.AdminOps.name()) || role.equals("107"))
            return RoleType.AdminOps;

        else if (role.equals(RoleType.AgentFinance.name()) || role.equals("108"))
            return RoleType.AgentFinance;
        else if (role.equals(RoleType.TeamLeadFinance.name()) || role.equals("109"))
            return RoleType.TeamLeadFinance;
        else if (role.equals(RoleType.AdminFinance.name()) || role.equals("110"))
            return RoleType.AdminFinance;

        else if (role.equals(RoleType.AdminTech.name()) || role.equals("111"))
            return RoleType.AdminTech;

        return null;
    }

    public static Gender getGender(String gender) {
        if (gender.equals(Gender.Male.name()))
            return Gender.Male;
        else if (gender.equals(Gender.Female.name()))
            return Gender.Female;
        else if (gender.equals(Gender.Others.name()))
            return Gender.Others;
        return null;
    }

    public static String getName(String firstName, String lastName) {
        return firstName + " " + lastName;
    }

    public static String getDelRequestNumberFormat(String date, Long sequence) {
        return String.format("DEL-" + date + "-" + getSequenceFormat(sequence));
    }

    public static String getSequenceFormat(Long sequence) {
        return String.format("%03d", sequence);
    }

    public static String getTaskNumberFormat(Long sequence) {
        return String.format("TASK-" + getSequenceFormat(sequence));
    }

    public static String getSequenceFormatOfEscalationCode(Long sequence) {
        return String.format("%02d", sequence);
    }

    public static ModeOfPayment getModeOfPayment(String mode) {
        if (mode.equals(ModeOfPayment.Lumpsum.name()))
            return ModeOfPayment.Lumpsum;
        else if (mode.equals(ModeOfPayment.Installment.name()))
            return ModeOfPayment.Installment;
        else if (mode.equals(ModeOfPayment.Customized.name()))
            return ModeOfPayment.Customized;
        else if (mode.equals(ModeOfPayment.EMI.name()))
            return ModeOfPayment.EMI;
        return null;
    }

    public static RequestType getRequestType(String requestType) {
        if (requestType.equals(RequestType.SETTLEMENT_REQUEST.name()))
            return RequestType.SETTLEMENT_REQUEST;
        else if (requestType.equals(RequestType.NOC_REQUEST.name()))
            return RequestType.NOC_REQUEST;
        else if (requestType.equals(RequestType.DATA_REQUEST.name()))
            return RequestType.DATA_REQUEST;
        else if (requestType.equals(RequestType.USER_CREATION_REQUEST.name()))
            return RequestType.USER_CREATION_REQUEST;
        else if (requestType.equals(RequestType.CHANGE_REQUEST.name()))
            return RequestType.CHANGE_REQUEST;
        else if (requestType.equals(RequestType.ACCESS_REPORT_REQUEST.name()))
            return RequestType.ACCESS_REPORT_REQUEST;
        else if (requestType.equals(RequestType.ACCOUNT_SETTLEMENT_REQUEST.name()))
            return RequestType.ACCOUNT_SETTLEMENT_REQUEST;
        else if (requestType.equals(RequestType.ACCOUNT_CLOSURE_REQUEST.name()))
            return RequestType.ACCOUNT_CLOSURE_REQUEST;
        else if (requestType.equals(RequestType.OTHERS.name()))
            return RequestType.OTHERS;

        return null;
    }

    public static RequestStatusType getRequestStatusType(String requestStatusType) {
        if (requestStatusType.equals(RequestStatusType.PENDING.name()))
            return RequestStatusType.PENDING;
        else if (requestStatusType.equals(RequestStatusType.CLOSED.name()))
            return RequestStatusType.CLOSED;
        else if (requestStatusType.equals(RequestStatusType.REOPEN.name()))
            return RequestStatusType.REOPEN;
        return null;
    }

    public static SeverityType getSeverityType(String severityType) {
        if (severityType.equals(SeverityType.LOW.name()))
            return SeverityType.LOW;
        else if (severityType.equals(SeverityType.MEDIUM.name()))
            return SeverityType.MEDIUM;
        else if (severityType.equals(SeverityType.HIGH.name()))
            return SeverityType.HIGH;
        return null;
    }

    public static JobStatus getJobStatus(String status) {
        if (status.equals(JobStatus.INPROGRESS.name()))
            return JobStatus.INPROGRESS;
        else if (status.equals(JobStatus.COMPLETED.name()))
            return JobStatus.COMPLETED;
        return null;
    }

    public static Date getDate(LocalDate date) {
        return Date.from(date.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Long getParentUserId(Long userId) {
        logger.info("CommonUtils - Inside getParentUserId method");

        Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
        UserRoles userRoles = optionalUserRoles.get();

        if (getRoleNew(userRoles.getRoleId().toString()) == RoleType.SuperAdmin || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminTech
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminData || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminOps
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminFinance)
            return userRoles.getUserId();

        else if (getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminTech
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminData || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminOps
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AdminFinance) {
            List<UserRoles> adminDataList = userRolesRepository.findAllByRoleId((long) RoleType.SuperAdmin.value());
            return adminDataList.get(0).getUserId();

        } else if (getRoleNew(userRoles.getRoleId().toString()) == RoleType.TeamLeadData || getRoleNew(userRoles.getRoleId().toString()) == RoleType.TeamLeadOps
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.TeamLeadFinance) {
            Long teamLeadParentUserId = userRoles.getParentUserId();
            Optional<UserRoles> adminParentUserRoles = userRolesRepository.findByUserId(teamLeadParentUserId);

            if (adminParentUserRoles.isEmpty())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

            return adminParentUserRoles.get().getUserId();

        } else if (getRoleNew(userRoles.getRoleId().toString()) == RoleType.AgentData || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AgentOps
                || getRoleNew(userRoles.getRoleId().toString()) == RoleType.AgentFinance) {
            Long agentParentUserId = userRoles.getParentUserId();
            Optional<UserRoles> teamLeadUserRoles = userRolesRepository.findByUserId(agentParentUserId);

            if (teamLeadUserRoles.isEmpty())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

            Long teamLeadParentUserId = teamLeadUserRoles.get().getParentUserId();
            Optional<UserRoles> adminParentUserRoles = userRolesRepository.findByUserId(teamLeadParentUserId);

            if (adminParentUserRoles.isEmpty())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

            return adminParentUserRoles.get().getUserId();

        } else throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
    }

    public static boolean validateFields(String fieldValue, String regexValue) {
        return fieldValue.matches(regexValue);
    }

    public static void validateAndThrowException(Object object, String regex, String exception) {
        if (object != null && !validateFields(object.toString(), regex))
            throw new InvalidException(exception);
    }


    public static String formatDateField(Cell cell) throws ParseException {

        if (cell.getCellType().equals(CellType.NUMERIC) && DateUtil.isCellDateFormatted(cell))
            return new SimpleDateFormat(ISO_DATE_FORMAT).format(new SimpleDateFormat(DATE_FORMAT).parse(cell.toString()));
        else if (cell.getCellType() == CellType.STRING || cell.getCellType().equals(CellType.NUMERIC)) {
            String cellValue = null;

            String customFormat = cell.getCellStyle().getDataFormatString();
            if (customFormat.startsWith(PRE_GREGORIAN_DATE_FORMAT) && customFormat.endsWith(POST_GREGORIAN_DATE_FORMAT)) {
                return new SimpleDateFormat(ISO_DATE_FORMAT).format(DateUtil.getJavaDate((long) cell.getNumericCellValue()));
            } else {
                if (cell.getCellType() == CellType.STRING)
                    cellValue = cell.getStringCellValue();
                else if (cell.getCellType() == CellType.NUMERIC)
                    cellValue = convertIntoString(cell.getRow(), cell.getColumnIndex());
            }

            for (String dateFormat : ConstantsUtils.dateFormats) {
                if (dateFormat.equals(PORT_EXCEL_DATE_FORMAT)) {
                    int day = Integer.parseInt(cellValue.substring(0, 2));
                    int month = Integer.parseInt(cellValue.substring(2, 4));
                    int year = Integer.parseInt(cellValue.substring(4));
                    if (month > 12 || year < 1900 || day > getDaysInMonth(year, month))
                        throw new InvalidException(ERROR_INVALID_DATE);
                }
                try {
                    SimpleDateFormat inputFormat = new SimpleDateFormat(dateFormat);
                    inputFormat.setLenient(false);  // Enforce strict parsing
                    if (cellValue.length() == dateFormat.length())
                        return new SimpleDateFormat(ISO_DATE_FORMAT).format(inputFormat.parse(cellValue));
                } catch (ParseException ignored) {
                }
            }
        }
        throw new InvalidException(ERROR_INVALID_DATE);
    }

    public static int getDaysInMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }


    public static ApprovalStatus getApprovalStatusType(String approvalStatusType) {
        if (approvalStatusType.equalsIgnoreCase(ApprovalStatus.APPROVED.name()))
            return ApprovalStatus.APPROVED;
        else if (approvalStatusType.equalsIgnoreCase(ApprovalStatus.REJECTED.name()))
            return ApprovalStatus.REJECTED;
        else if (approvalStatusType.equalsIgnoreCase(ApprovalStatus.PENDING.name()))
            return ApprovalStatus.PENDING;
        return null;
    }

    public static User getUserById(Optional<Long> userId) {
        if (userId.isPresent()) {
            Optional<User> optionalUser = userRepository.findById(userId.get());
            return optionalUser.orElse(null);
        }
        return null;
    }

    public static String getUsername(String userId) {
        Optional<User> optionalUser = userRepository.findById(Long.valueOf(userId));
        return optionalUser.map(User::getUsername).orElse(null);
    }

    public static LoanStatus getLoanStatus(String loanStatus) {
        if (loanStatus.equalsIgnoreCase(LoanStatus.OPEN.name()))
            return LoanStatus.OPEN;
        else if (loanStatus.equalsIgnoreCase(LoanStatus.CLOSED.name()))
            return LoanStatus.CLOSED;
        else if (loanStatus.equalsIgnoreCase(LoanStatus.SETTLED.name()))
            return LoanStatus.SETTLED;
        else if (loanStatus.equalsIgnoreCase(LoanStatus.SUPPRESSED.name()))
            return LoanStatus.SUPPRESSED;
        return null;
    }

    public static LoanSubStatus getLoanSubstatus(String loanSubStatus) {
        if (loanSubStatus == null)
            return null;
        else if (loanSubStatus.equalsIgnoreCase(LoanSubStatus.PARTIALLY_PAID.name()))
            return LoanSubStatus.PARTIALLY_PAID;
        else if (loanSubStatus.equalsIgnoreCase(LoanSubStatus.NIL_NO_PAYMENT.name()))
            return LoanSubStatus.NIL_NO_PAYMENT;
        else if (loanSubStatus.equalsIgnoreCase(LoanSubStatus.PARTIALLY_PAID_AND_CLOSED.name()))
            return LoanSubStatus.PARTIALLY_PAID_AND_CLOSED;
        else if (loanSubStatus.equalsIgnoreCase(LoanSubStatus.FULL_PAID_AND_CLOSED.name()))
            return LoanSubStatus.FULL_PAID_AND_CLOSED;
        else if (loanSubStatus.equalsIgnoreCase(LoanSubStatus.NIL_PAYMENT_AND_CLOSED.name()))
            return LoanSubStatus.NIL_PAYMENT_AND_CLOSED;
        return null;
    }


    public static String getRoleByUserId(Long userId) {
        Long roleId = userRolesRepository.findRoleIdByUserId(userId);
        return getRoleNew(roleId.toString()).name();
    }

    public static Date getFormattedDate(Date date) throws ParseException {
        return new SimpleDateFormat(ISO_DATE_FORMAT).parse(date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime().format(DateTimeFormatter.ofPattern(ISO_DATE_FORMAT)));
    }

    public static boolean isCorrectDateFormat(Date fromDate, Date toDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(ISO_DATE_FORMAT);
        if (fromDate != null)
            return dateFormat.format(fromDate).equals(dateFormat.format(fromDate));
        else if (fromDate != null && toDate != null)
            return dateFormat.format(fromDate).equals(dateFormat.format(fromDate).toString()) &&
                    dateFormat.format(toDate).equals(dateFormat.format(toDate).toString());
        else
            return false;
    }

    public static boolean isToDateAfterFromDate(Date fromDate, Date toDate) {
        return fromDate != null && toDate != null && !toDate.before(fromDate);
    }

    public static BureauReporting getBureauReportingStatus(String bureauReporting) {

        switch (bureauReporting.trim().toUpperCase()) {
            case "OPEN":
                return BureauReporting.OPEN;
            case "SETTLED":
                return BureauReporting.SETTLED;
            case "CLOSED":
                return BureauReporting.CLOSED;
            case "SOLD":
                return BureauReporting.SOLD;
            default:
                return null;
        }
    }

    public static Map<String, Long> getExcelHeaderTemplateMap(Long templateId) {
        Map<String, Long> excelHeaderTemplateMap = new HashMap<>();

        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findByTemplateId(templateId);
        masterExcelHeadersTemplateList.forEach(masterExcelHeadersTemplate -> excelHeaderTemplateMap.put(masterExcelHeadersTemplate.getKeyName(), masterExcelHeadersTemplate.getExcelColumnNumber()));

        return excelHeaderTemplateMap;
    }

    public static String formatDelId(Long delId) {
        return delId.toString().length() != 4 ? String.format("%04d", Integer.parseInt(delId.toString())) : delId.toString();
    }

    public static String mask(String inputString) {
        if (inputString == null) return inputString;
        int length = inputString.length();
        if (length <= 4) {
            return inputString;
        }
        return inputString.replaceFirst(MASK_REGEX, "$1".replaceAll(".", "*") + "$2");
    }

    public static Boolean calculateEndDate(Date fromDate, Date toDate, String rangeType) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fromDate);

        Date expectedToDate;

        switch (rangeType) {
            case "DAILY":
                // For daily, the end date is the same as the start date
                expectedToDate = calendar.getTime();
                break;
            case "WEEKLY":
                // For weekly, add 6 days to the start date, but ensure it's not in the future
                calendar.add(Calendar.DAY_OF_MONTH, 6);
                expectedToDate = calendar.getTime();
                expectedToDate = expectedToDate.after(new Date()) ? new Date() : expectedToDate;
                break;
            case "MONTHLY":
                // For monthly, add 30 days to the start date, but ensure it's not in the future
                calendar.add(Calendar.DAY_OF_MONTH, 29);
                expectedToDate = calendar.getTime();
                expectedToDate = expectedToDate.after(new Date()) ? new Date() : expectedToDate;
                break;
            default:
                throw new InvalidException(ERROR_INCORRECT_RANGE_TYPE);
        }

        return compareDates(expectedToDate, toDate);
    }

    public static boolean compareDates(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        // Compare only the year, month, and day of the two dates
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    public static Date calculateEndDate(Date fromDate, String rangeType) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fromDate);

        Date toDate;

        switch (rangeType) {
            case "DAILY":
                // For daily, the end date is the same as the start date
                toDate = calendar.getTime();
                break;
            case "WEEKLY":
                // For weekly, add 6 days to the start date, but ensure it's not in the future
                calendar.add(Calendar.DAY_OF_MONTH, 6);
                toDate = calendar.getTime();
                toDate = toDate.after(new Date()) ? new Date() : toDate;
                break;
            case "MONTHLY":
                // For monthly, add 30 days to the start date, but ensure it's not in the future
                calendar.add(Calendar.DAY_OF_MONTH, 29);
                toDate = calendar.getTime();
                toDate = toDate.after(new Date()) ? new Date() : toDate;
                break;
            default:
                throw new InvalidException(ERROR_INCORRECT_RANGE_TYPE);
        }

        return toDate;
    }

    public static void init() {
        PortfolioWiseAmountStatsCache.loadPortfolioWiseAmountStatistics();
        PortfolioYearWiseAmountStatsCache.loadPortfolioWiseAmountStatistics();
    }

    public static void updateCacheAtUploadPortLoanDetails(Long portfolioDetailsId) {
        producer.updatePortfolioCache(new UpdatePortfolioCacheInQueue(portfolioDetailsRepository.findById(portfolioDetailsId).get().getPortfolioName()));
    }

    public static String changeCaseOfGender(String gender){
        return gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase();
    }
}