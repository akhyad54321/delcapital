package com.del.app.controller;

import com.del.app.dto.MasterPortfolioDTO;
import com.del.app.dto.ResponseDTO;
import com.del.app.entity.BureauAccountType;
import com.del.app.enums.*;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.BureauAccountTypeRepository;
import com.del.app.request.*;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.service.IPortfolioService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.HttpUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.model.IDocType;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_CONTENT_TYPE;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_EXTENSION;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;
import static com.del.app.utils.ConstantsUtils.*;

@RestController
@RequestMapping("/v1/portfolio")
public class PortfolioController {
    private static final Logger logger = LogManager.getLogger(PortfolioController.class);
    @Autowired
    IPortfolioService portfolioService;

    @PostMapping("/add-master-portfolio")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> addMasterPortfolio(@RequestBody @Valid AddMasterPortfolioRequest addMasterPortfolioRequest, HttpServletRequest request) {
        logger.info("PortfolioController - Inside addMasterPortfolio");
        MasterPortfolioDTO masterPortfolioDTO = portfolioService.addMasterPortfolio(addMasterPortfolioRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        String successMessage = MSG_MASTER_PORTFOLIO_DETAILS_ADDED;
        successMessage = successMessage.replace("$PORTFOLIONAME$", masterPortfolioDTO.getPortfolioName()).replace("$PORTFOLIONUMBER$", masterPortfolioDTO.getPortfolioNumber());
        return ResponseEntityUtils.get(masterPortfolioDTO, successMessage);
    }

    @PostMapping("/edit-master-portfolio")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> editMasterPortfolio(@RequestParam(name = "masterPortfolioId") Long masterPortfolioId, @RequestBody @Valid EditMasterPortfolioRequest editMasterPortfolioRequest,HttpServletRequest request) {
        logger.info("PortfolioController - Inside editMasterPortfolio method");
        MasterPortfolioDTO masterPortfolioDTO = portfolioService.editMasterPortfolio(masterPortfolioId, editMasterPortfolioRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        String successMessage = MSG_MASTER_PORTFOLIO_DETAILS_UPDATED;
        successMessage = successMessage.replace("$PORTFOLIONAME$", masterPortfolioDTO.getPortfolioName()).replace("$PORTFOLIONUMBER$", masterPortfolioDTO.getPortfolioNumber());
        return ResponseEntityUtils.get(masterPortfolioDTO, successMessage);
    }
    @PostMapping("/fetch-version-and-date")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchVersionAndDate(@RequestBody @Valid PortfolioVersionRequest portfolioVersionRequest) {
        logger.info("PortfolioController - Inside fetchVersionAndDate");
        return ResponseEntityUtils.get(portfolioService.fetchVersionAndDate(portfolioVersionRequest), MSG_PORTFOLIO_NUMBERS_FETCHED);
    }

    @PostMapping("/upload-portfolio")
    @PreAuthorize("hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - TeamLeadData, AgentData ONLY. Upload type: 1-NEW, 2-Existing, 3-Additional, 4-Lender Loan Documents")
    public ResponseEntity<ResponseDTO> uploadPortfolio(@RequestPart(value = "uploadType", required = false) String uploadType,
                                                       @RequestPart(value = "portfolioName", required = false) String portfolioName,
                                                       @RequestPart(value = "portfolioNumber", required = false) String portfolioNumber,
                                                       @RequestPart(value = "version", required = false) String version,
                                                       @RequestPart(value = "cutOffDate", required = false) String cutOffDate,
                                                       @RequestPart(value = "executionDate", required = false) String executionDate,
                                                       @RequestPart(value = "templateId", required = false) String templateId,
                                                       @RequestPart(name = "file", required = false) MultipartFile file,
                                                       HttpServletRequest request) throws Exception {
        logger.info("PortfolioController - Inside uploadPortfolio");

        if (uploadType == null)
            throw new NotFoundException(ERROR_PORTFOLIO_UPLOAD_TYPE_NOT_FOUND);

        if (portfolioName == null)
            throw new NotFoundException(ERROR_PORTFOLIO_NAME_NOT_FOUND);

        if (!portfolioName.matches("[a-zA-Z]+"))
            throw new BadRequestException(ERROR_PORTFOLIO_NAME_INCORRECT);

        if (portfolioNumber == null)
            throw new NotFoundException(ERROR_PORTFOLIO_NUMBER_NOT_FOUND);

        if (!portfolioNumber.matches("\\d{2}"))
            throw new BadRequestException(ERROR_PORTFOLIO_NUMBER_INCORRECT);

        if (version == null)
            throw new BadRequestException(ERROR_VERSION_NOT_FOUND);

        if (!version.matches(VERSION_REGEX))
            throw new BadRequestException(ERROR_VERSION_NAME_INCORRECT);

        if (templateId == null)
            throw new NotFoundException(ERROR_NULL_TEMPLATE_ID);

        if (file == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        if (!file.getOriginalFilename().endsWith(KEY_EXCEL_FILE_EXTENSION) || !file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);

        if (cutOffDate == null)
            throw new NotFoundException(ERROR_CUT_OFF_DATE);

        if (executionDate == null)
            throw new NotFoundException(ERROR_EXECUTION_DATE);

        return ResponseEntityUtils.get(portfolioService.uploadPortfolio(new PortfolioDetailsRequest(Long.valueOf(uploadType), portfolioNumber, portfolioName, new BigDecimal(version),
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(cutOffDate),
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(executionDate),
                        Long.valueOf(templateId)), file, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_PORTFOLIO_DETAILS_UPLOADED);
    }
    @PostMapping("/port-loan-doc-upload")
    @PreAuthorize("hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> portLoanDocUpload(@RequestPart(value = "portfolioName", required = false) String portfolioName,
                                                         @RequestPart(value = "templateId", required = false) String templateId,
                                                         @RequestPart(name = "file", required = false) MultipartFile file,
                                                         HttpServletRequest request) throws Exception{
        logger.info("PortfolioController - Inside portLoanDocUpload");
        return ResponseEntityUtils.get(portfolioService.uploadPortLoanDocDetails(portfolioName,templateId,file,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_PORTFOLIO_LOAN_DOC_DETAILS_UPLOADED);


    }

    @GetMapping("/master/{portfolioName}/all-portfolio-numbers")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> masterPortfolioNumberByPortfolioName(@PathVariable String portfolioName) {
        logger.info("PortfolioController - Inside masterPortfolioNumberByPortfolioName method");
        return ResponseEntityUtils.get(portfolioService.masterPortfolioNumberByPortfolioName(portfolioName), MSG_MASTER_PORTFOLIO_NUMBERS_FETCHED);
    }

    @PostMapping("/validate-header")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') " +
            "or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData," +
            "AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> validateExcelHeader(@RequestPart String templateId,
                                                           @RequestPart("file") MultipartFile file,
                                                           @RequestPart(required = false) String uploadType) throws IOException {
        logger.info("PortfolioController - Inside validateExcelHeader");
        portfolioService.validateExcelHeader(Long.valueOf(templateId), file, Objects.nonNull(uploadType) ? Long.valueOf(uploadType) : null);
        return ResponseEntityUtils.get(null, MSG_EXCEL_HEADER_VALIDATED);
    }

    @GetMapping("/get-all-upload-template")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') " +
            "or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData," +
            "AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> getAllUploadTemplate() {
        logger.info("PortfolioController - Inside getAllUploadTemplate");
        return ResponseEntityUtils.get(portfolioService.getAllUploadTemplate(), MSG_TEMPLATE_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-error-records/{portJobDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchErrorRecords(@PathVariable(name = "portJobDetailsId", required = true) Long portJobDetailsId
            , @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType, Pageable pageable) {
        logger.info("PortfolioController - Inside fetchErrorRecords method");
        return ResponseEntityUtils.get(portfolioService.fetchErrorRecords(portJobDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-all-portfolio-upload-type")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchAllPortfolioUploadType() {
        logger.info("PortfolioController - Inside fetchAllPortfolioUploadType");
        return ResponseEntityUtils.get(portfolioService.fetchAllPortfolioUploadType(), MSG_PORTFOLIO_UPLOAD_TYPE_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-success-records/{portJobDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchSuccessRecords(@PathVariable(name = "portJobDetailsId", required = true) Long portJobDetailsId,
                                                           final Pageable pageable) {
        logger.info("PortfolioController - Inside fetchSuccessRecords method");
        return ResponseEntityUtils.get(portfolioService.fetchSuccessRecords(portJobDetailsId, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/fetch-portfolio-upload-status-by-jobstatus")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioUploadStatusByJobStatus(@RequestParam String status, HttpServletRequest request) {
        logger.info("PortfolioController - Inside fetchPortfolioUploadStatusByJobStatus");
        return ResponseEntityUtils.get(portfolioService.fetchPortfolioUploadStatusByJobStatus(status, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORT_JOB_DETAILS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/additional-records")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> additionalRecords(@RequestPart(value = "portfolioName", required = false) String portfolioName,
                                                         @RequestPart(value = "portfolioNumber", required = false) String portfolioNumber,
                                                         @RequestPart(value = "version", required = false) String version,
                                                         @RequestPart(value = "cutOffDate", required = false) String cutOffDate,
                                                         @RequestPart(value = "executionDate", required = false) String executionDate,
                                                         @RequestPart(name = "file", required = false) MultipartFile file,
                                                         HttpServletRequest request) throws Exception {
        logger.info("PortfolioController - Inside additionalRecords");

        if (portfolioName == null)
            throw new NotFoundException(ERROR_PORTFOLIO_NAME_NOT_FOUND);

        if (!portfolioName.matches(PORTFOLIO_NAME_REGEX))
            throw new BadRequestException(ERROR_PORTFOLIO_NAME_INCORRECT);

        if (portfolioNumber == null)
            throw new NotFoundException(ERROR_PORTFOLIO_NUMBER_NOT_FOUND);

        if (!portfolioNumber.matches(PORTFOLIO_NUMBER_REGEX))
            throw new BadRequestException(ERROR_PORTFOLIO_NUMBER_INCORRECT);

        if (version == null)
            throw new BadRequestException(ERROR_VERSION_NOT_FOUND);

        if (!version.matches(VERSION_REGEX))
            throw new BadRequestException(ERROR_VERSION_NAME_INCORRECT);

        if (cutOffDate == null)
            throw new NotFoundException(ERROR_CUT_OFF_DATE);

        if (executionDate == null)
            throw new NotFoundException(ERROR_EXECUTION_DATE);

        if (file == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        if (!file.getOriginalFilename().endsWith(KEY_EXCEL_FILE_EXTENSION) || !file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);

        return ResponseEntityUtils.get(portfolioService.additionalRecords(portfolioName, portfolioNumber, new BigDecimal(version), new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(cutOffDate), new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(cutOffDate), file, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_DETAILS_UPLOADED);
    }


    @PostMapping("/manage-portfolio")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance')  or hasRole('AgentFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> managePortfolio(final Pageable pageable,
                                                       @RequestBody @Nullable ManagePortfolioRequest managePortfolioRequest
            , HttpServletRequest request) {
        logger.info("PortfolioController - Inside managePortfolio method");
        return ResponseEntityUtils.get(portfolioService.managePortfolio(pageable, managePortfolioRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_DETAILS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/manage-portfolio-version-details")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> managePortfolioVersionDetails(final Pageable pageable,
                                                                     @RequestBody @Valid ManagePortfolioVersionDetailsRequest managePortfolioVersionDetailsRequest,
                                                                     HttpServletRequest request) {
        logger.info("PortfolioController - Inside managePortfolioVersionDetails method");
        return ResponseEntityUtils.get(portfolioService.managePortfolioVersionDetails(pageable, managePortfolioVersionDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_VERSION_DETAILS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/manage-portfolio-history-loans")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> managePortfolioHistoryLoans(final Pageable pageable,
                                                                     @RequestBody @Valid ManagePortfolioHistoryLoansRequest managePortfolioHistoryLoansRequest,
                                                                     HttpServletRequest request) {
        logger.info("PortfolioController - Inside managePortfolioHistoryLoans method");
        return ResponseEntityUtils.get(portfolioService.managePortfolioHistoryLoans(pageable, managePortfolioHistoryLoansRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_HISTORY_LOANS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/fetch-portfolio-versions-by-portfolio-names-and-numbers")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchVersionNamesByPortfolioNamesAndNumbers(@RequestBody @Valid PortfolioNamesAndNumbersRequest portfolioNamesAndNumbersRequest) {
        logger.info("PortfolioController - Inside fetchVersionNamesByPortfolioNamesAndNumbers");
        return ResponseEntityUtils.get(portfolioService.fetchVersionsByPortfolioNamesAndNumbers(portfolioNamesAndNumbersRequest), MSG_PORTFOLIO_VERSION_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/unassign-portfolio-loan")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> unAssignPortfolioLoan(@RequestBody @Valid UnAssignedPortLoanRequest unAssignedPortLoanRequest, HttpServletRequest request) {
        logger.info("UserController - Inside unAssignPortfolioLoan method");
        portfolioService.unAssignPortfolioLoan(unAssignedPortLoanRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_PORTFOLIOLOAN_UNASSIGNED);
    }

    @GetMapping("/search-portfolio-master")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> searchPortfolioMaster(final Pageable pageable, @RequestParam(required = false, name = "portfolioName") List<String> portfolioNameList,
                                                             @RequestParam(required = false, name = "portfolioNumber") List<String> portfolioNumberList,
                                                             @RequestParam(required = false, name = "createdBy") List<String> createdByList) {
        logger.info("PortfolioController - Inside searchPortfolioMaster method");
        return ResponseEntityUtils.get(portfolioService.searchPortfolioMaster(portfolioNameList, portfolioNumberList, createdByList, pageable), MSG_MASTER_PORTFOLIO_DETAILS_FETCHED);
    }

    @GetMapping("/master/fetch-portfolio-name-and-number")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')" +
            "or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, " +
            "AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioNameAndNumber(HttpServletRequest request) {
        logger.info("PortfolioController - Inside fetchPortfolioNameAndNumber method");
        return ResponseEntityUtils.get(portfolioService.fetchPortfolioNameAndNumber(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_NAMES_AND_NUMBER_FETCHED);
    }
    @GetMapping("/master/fetch-portfolio-name-and-lender-code")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioNameAndLenderCode(HttpServletRequest request) {
        logger.info("PortfolioController - Inside fetchPortfolioNameAndLenderCode method");
        return ResponseEntityUtils.get(portfolioService.fetchPortfolioNameAndLenderCode(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ORIGINAL_LENDER_AND_LENDER_CODE_FETCHED);
    }

    @PostMapping("/assign-port-loans-to-user")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> assignPortLoansToUser(@RequestBody @Valid AssignPortLoanToUserRequest assignPortLoanToUserRequest, HttpServletRequest request) {
        logger.info("PortfolioController - Inside assignPortLoansToUser method");
        portfolioService.assignPortLoansToUser(assignPortLoanToUserRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_PORTFOLIO_LOAN_ASSIGNED_SUCCESSFULLY);
    }

    @PostMapping("/unsuppress-port-loans")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> unSuppressPortLoans(@RequestBody @Valid UnSuppressPortLoansRequest unsuppressPortLoansRequest, HttpServletRequest request) {
        logger.info("PortfolioController - Inside unSuppressPortLoans method");
        portfolioService.unSuppressPortLoans(unsuppressPortLoansRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_PORTFOLIO_LOAN_UNSUPPRESSED_SUCCESSFULLY);
    }

    @GetMapping("/manage-portfolio-loans")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance')  or hasRole('AgentFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> managePortfolioLoans(Pageable pageable,
                                                            @RequestParam(required = false, name = "assignTo") Long assignTo,
                                                            @RequestParam(required = false, name = "portfolioName") String portfolioName,
                                                            @RequestParam(required = false, name = "portfolioNumber") String portfolioNumber,
                                                            HttpServletRequest request,
                                                            @RequestParam(required = false, name = "zipcodeFrom") Long zipcodeFrom,
                                                            @RequestParam(required = false, name = "zipcodeTo") Long zipcodeTo,
                                                            @RequestParam(required = false, name = "borrowerName") String borrowerName,
                                                            @RequestParam(required = false, name = "delLoanId") String delLoanId,
                                                            @RequestParam(required = false, name = "assignedStatus") AssignedStatus assignedStatus,
                                                            @RequestParam(required = false, name = "escalationList") List<String> escalationList,
                                                            @RequestParam(required = false, name = "sortBy") String sortBy,
                                                            @RequestParam(required = false, name = "sortOrder") OrderByEnum sortOrder,
                                                            @RequestParam(required = false, name = "restructured") String restructured,
                                                            @RequestParam(required = false, name = "escalation" , defaultValue = "false") Boolean escalation,
                                                            @RequestParam(required = false, name = "loanStatus") LoanStatus loanStatus,
                                                            @RequestParam(required = false, name = "lenderId") String lenderId,
                                                            @RequestParam(required = false, name = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                            @RequestParam(required = false, name = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
                                                            @RequestParam(required = false, name = "isSuppressed", defaultValue = "false") Boolean isSuppressed,
                                                            @RequestParam(required = false, name = "amountType") AmountType amountType,
                                                            @RequestParam(required = false, name = "amountFrom") BigDecimal amountFrom,
                                                            @RequestParam(required = false, name = "amountTo") BigDecimal amountTo,
                                                            @RequestParam(required = false, name = "loanSubStatus")LoanSubStatus loanSubStatus,
                                                            @RequestParam(required = false, name = "ownershipIndicator") OwnershipIndicator ownershipIndicator,
                                                            @RequestParam(required = false, name = "lastModifiedBy") Long lastModifiedBy) throws ParseException {
        logger.info("PortfolioController - Inside managePortfolioLoans method");
        return ResponseEntityUtils.get(portfolioService.managePortfolioLoans(new ManagePortfolioLoanRequest(pageable, assignTo, loanStatus, portfolioName, portfolioNumber, zipcodeFrom, zipcodeTo, borrowerName, delLoanId, assignedStatus, escalationList, escalation, sortBy, sortOrder, restructured, lenderId, isSuppressed, amountType, amountFrom, amountTo, loanSubStatus, ownershipIndicator, lastModifiedBy), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_LOAN_ACCOUNT_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/port-loan-amounts")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance')  or hasRole('AgentFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> PortLoanAmounts(@RequestBody PortLoanAmountsRequest portLoanAmountsRequest, HttpServletRequest request){
        logger.info("PortfolioController - Inside PortLoanAmounts method");
        return ResponseEntityUtils.get(portfolioService.PortLoanAmounts(portLoanAmountsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_LOAN_AMOUNTS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/manage-master-portfolio")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> manageMasterPortfolio(final Pageable pageable,
                                                             @RequestBody @Nullable ManageMasterPortRequest manageMasterPortRequest) {
        logger.info("PortfolioController - Inside manageMasterPortfolio method");
        return ResponseEntityUtils.get(portfolioService.manageMasterPortfolio(pageable, manageMasterPortRequest), MSG_MASTER_PORTFOLIO_DETAILS_FETCHED);
    }

    @GetMapping("/master/created-by")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> createdByNames() {
        logger.info("PortfolioController - Inside createdByNames method");
        return ResponseEntityUtils.get(portfolioService.createdByNames(), MSG_DISTINCT_CREATED_BY_NAMES);
    }

    @PostMapping("/get-portfolio-upload-status")
    @PreAuthorize("hasRole('TeamLeadData') or hasRole('AgentData') OR hasRole('AdminData')")
    @ApiOperation(value = "Auth - TeamLeadData, AgentData, AdminData ONLY")
    public ResponseEntity<ResponseDTO> getPortfolioUploadStatus(final Pageable pageable, @RequestBody @Nullable PortfolioUploadStatusRequest portfolioUploadStatusRequest, HttpServletRequest request) {
        logger.info("PortfolioController - Inside getPortfolioUploadStatus method");
        return ResponseEntityUtils.get(portfolioService.getPortfolioUploadStatus(pageable, portfolioUploadStatusRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORT_JOB_DETAILS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/created-by")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> portfolioCreatedByNames() {
        logger.info("PortfolioController - Inside portfolioCreatedByNames method");
        return ResponseEntityUtils.get(portfolioService.portfolioCreatedByNames(), MSG_DISTINCT_CREATED_BY_NAMES);
    }

    @GetMapping("/master-portfolio/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> getMasterPortfolioById(@PathVariable("id") Long id) {
        logger.info("PortfolioController - Inside getMasterPortfolioById method");
        return ResponseEntityUtils.get(portfolioService.getMasterPortfolioById(id), MSG_MASTER_PORTFOLIO_DETAILS_FETCHED);

    }

    @GetMapping("/master/{portfolioName}/portfolio-number")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioNumbers(@PathVariable String portfolioName) {
        logger.info("PortfolioController - Inside fetchPortfolioNumbers method");
        return ResponseEntityUtils.get(portfolioService.fetchPortfolioNumbers(portfolioName), MSG_PORTFOLIO_NUMBERS_FETCHED);
    }

    @GetMapping("/master/fetch-portfolio-names")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchMasterPortfolioNames() {
        logger.info("PortfolioController - Inside fetchMasterPortfolioNames method");
        return ResponseEntityUtils.get(portfolioService.fetchMasterPortfolioNames(), MSG_MASTER_PORTFOLIO_NAMES_FETCHED);
    }

    @GetMapping("/assigned-to")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance')  or hasRole('AgentFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> getAssignedTo(@RequestParam String portfolioName,
                                                     @RequestParam String portfolioNumber,
                                                     HttpServletRequest request) {
        logger.info("PortfolioController - Inside getAssignedTo method");
        return ResponseEntityUtils.get(portfolioService.getAssignedTo(portfolioName, portfolioNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ASSIGNED_TO_FETCHED);
    }

    @GetMapping("/master/fetch-intermediary-code")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchIntermediaryCode() {
        logger.info("PortfolioController - Inside fetchIntermediaryCode method");
        return ResponseEntityUtils.get(portfolioService.fetchIntermediaryCode(), MSG_INTERMEDIARY_CODE_FETCHED);
    }

    @PostMapping("/master/add-intermediary")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> addIntermediary(@RequestBody @Valid IntermediaryRequest intermediaryRequest,HttpServletRequest request) {
        logger.info("PortfolioController - Inside addIntermediary method");
        return ResponseEntityUtils.get(portfolioService.addIntermediary(intermediaryRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_INTERMEDIARY_ADDED);
    }

    @GetMapping("/master/intermediaries")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> getIntermediaries() {
        logger.info("PortfolioController - Inside getIntermediaries method");
        return ResponseEntityUtils.get(portfolioService.getIntermediaries(), MSG_LIST_OF_INTERMEDIARIES_FETCHED);
    }

    @GetMapping("/master/fetch-lender-code")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchLenderCode() {
        logger.info("PortfolioController - Inside fetchLenderCode method");
        return ResponseEntityUtils.get(portfolioService.fetchLenderCode(), MSG_LENDER_CODE_FETCHED);
    }

    @GetMapping("/template/download/{templateId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance TeamLeadData, AgentData, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> templateDownload(@PathVariable("templateId") Long templateId,@RequestParam("additionalUpload") Boolean additionalUpload, HttpServletRequest request) throws IOException {
        logger.info("PortfolioController - Inside templateDownload method");
        TemplateDownloadResponse downloadResponse = portfolioService.templateDownload(templateId, additionalUpload, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }
    @GetMapping("/master/lenders")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> getLenders() {
        logger.info("PortfolioController - Inside getLenderCodeAndLenderName method");
        return ResponseEntityUtils.get(portfolioService.getLenderCodeAndPortfolioName(), MSG_LENDER_NAME_AND_LENDER_CODE_FETCHED);

    }

    @GetMapping("/master/alternate-lenders/{lenderCode}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData ONLY")
    public ResponseEntity<ResponseDTO> getMasterPortfolioByLenderCode(@PathVariable("lenderCode") String lenderCode) {
        logger.info("PortfolioController - Inside getMasterPortfolioByLenderCode method");
        return ResponseEntityUtils.get(portfolioService.getMasterPortfolioByLenderCode(lenderCode), MSG_ALTERNATE_LENDERS_FETCHED);

    }

    @PostMapping("/comment")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance') ")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminFinance, TeamLeadFinance, AgentFinance, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> addCommentAndAttachments(@RequestPart(name = "delLoanId") String delLoanId,
                                                                @RequestPart(name = "comment") String comment,
                                                                @RequestPart(name = "files", required = false) MultipartFile[] files,
                                                                HttpServletRequest request) throws IOException {
        logger.info("PortfolioController - Inside addCommentAndAttachments method");

        if(files != null && files.length > 10)
            throw new InvalidException(ERROR_UPLOAD_DOCUMENT_LIMIT_EXCEEDED);
        return ResponseEntityUtils.get(portfolioService.addCommentAndAttachments(delLoanId, comment, files == null ? null : Arrays.asList(files), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_COMMENTS_AND_ATTACHMENT_ADDED_SUCCESSFULLY);
    }

    @GetMapping("/download/{attachmentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance') ")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminFinance, TeamLeadFinance, AgentFinance, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<byte[]> downloadAttachments(@PathVariable String attachmentId,
                                                      @RequestParam Boolean isLoanRelated) throws IOException {
        logger.info("PortfolioController - Inside downloadAttachments method");
        TemplateDownloadResponse downloadResponse = portfolioService.downloadAttachments(attachmentId, isLoanRelated);
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/view/{attachmentId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance') ")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminFinance, TeamLeadFinance, AgentFinance, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<byte[]> viewAttachment(@PathVariable String attachmentId,
                                                 @RequestParam Boolean isLoanRelated) throws IOException {
        logger.info("PortfolioController - Inside viewAttachment method");
        TemplateDownloadResponse downloadResponse = portfolioService.downloadAttachments(attachmentId, isLoanRelated);
        return HttpUtils.fileViewResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @PostMapping("/update/escalation")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> updateEscalationCode(@RequestBody @Valid UpdateEscalationCodeRequest updateEscalationCodeRequest, HttpServletRequest request) {
        logger.info("PortfolioController - Inside updateEscalationCode method");
        return ResponseEntityUtils.get(portfolioService.updateEscalationCode(updateEscalationCodeRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ESCALATION_CODE_SUCCESS);
    }

    @GetMapping("/fetch-escalation-codes")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchEscalationCodes(@RequestParam("portfolioName") String portfolioName,@RequestParam("portfolioNumber") String portfolioNumber) {
        logger.info("PortfolioController - Inside fetchEscalationCodes method");
        return ResponseEntityUtils.get(portfolioService.fetchEscalationCodes(portfolioName,portfolioNumber), MSG_ESCALATION_CODES_FETCHED_SUCCESSFULLY);
    }


    @PostMapping("/fetch-escalation-codes-by-del-loan-id")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchEscalationCodesByDelLoanId(@RequestBody @Valid FetchEscalationByDelLoanIdRequest fetchEscalationByDelLoanIdRequest,
                                                                       HttpServletRequest request) {
        logger.info("PortfolioController - Inside fetchEscalationCodesByDelLoanId method");
        return ResponseEntityUtils.get(portfolioService.fetchEscalationCodesByDelLoanId(fetchEscalationByDelLoanIdRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ESCALATION_CODES_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/lender-id/{portfolioName}")
    public ResponseEntity<ResponseDTO> getLenderIdByPortfolioName(@PathVariable("portfolioName") String portfolioName, @RequestParam(name = "lenderId") String lenderId){
        logger.info("PortfolioController - Inside getLenderIdByPortfolioName method");
        return ResponseEntityUtils.get(portfolioService.getLenderIdByPortfolioName(portfolioName, lenderId), MSG_LENDER_ID_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-del-loan-id-by-lender-name-and-id")
    public ResponseEntity<ResponseDTO> fetchDelLoanIdByLenderNameAndId(@RequestParam(name = "lenderId") String lenderId,@RequestParam(name = "lenderName") String lenderName){
        logger.info("PortfolioController - Inside fetchDelLoanIdByLenderNameAndId method");
        return ResponseEntityUtils.get(portfolioService.getDelLoanIdByLenderIdAndLenderName(lenderId, lenderName), MSG_DEL_LOAN_ID_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-updated-escalation-code")
    public ResponseEntity<ResponseDTO> fetchUpdatedEscalationCode(@RequestParam(name = "delLoanId") String delLoanId){
        logger.info("PortfolioController - Inside fetchUpdatedEscalationCode method");
        return ResponseEntityUtils.get(portfolioService.fetchUpdatedEscalationCode(delLoanId), MSG_ESCALATION_CODE_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/update-escalation-code")
    @ApiOperation(value = "This Activity is been Tracked.")
    public ResponseEntity<ResponseDTO> updateEscalationCodeByDelLoanId(@RequestBody @Valid UpdateEscalationRequest updateEscalationRequest, HttpServletRequest request){
        logger.info("PortfolioController - Inside updateEscalationCodeByDelLoanId method");
        portfolioService.updateEscalationCodeByDelLoanId(updateEscalationRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null,MSG_ESCALATION_CODE_UPDATED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-loan-docs-success-records")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanDocsSuccessRecords(@RequestParam("portJobDetailsId") Long portJobDetailsId, final Pageable pageable) {
        logger.info("PortfolioController - Inside fetchLoanDocsSuccessRecords method");
        return ResponseEntityUtils.get(portfolioService.fetchLoanDocsSuccessRecords(portJobDetailsId, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-port-loan-doc-details-error-records/{portJobDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchErrorRecordsOfPortLoanDocDetails(@PathVariable(name = "portJobDetailsId", required = true) Long portJobDetailsId
            , @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType, Pageable pageable) {
        logger.info("PortfolioController - Inside fetchErrorRecordsOfPortLoanDocDetails method");
        return ResponseEntityUtils.get(portfolioService.fetchErrorRecordsOfPortLoanDocDetails(portJobDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/count-assign-port-loans")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchAssignPortLoansCounts(@RequestParam Long masterPortfolioId) {
        logger.info("PortfolioController - Inside fetchAssignPortLoansCounts method");
        return ResponseEntityUtils.get(portfolioService.fetchAssignPortLoansCounts(masterPortfolioId), MSG_PORTFOLIO_LOAN_ASSIGNED_COUNT_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/close-assign-port-loans-status")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> closeAssignPortLoansStatus(@RequestParam Long masterPortfolioId) {
        logger.info("PortfolioController - Inside closeAssignPortLoansStatus method");
        portfolioService.closeAssignPortLoansStatus(masterPortfolioId);
        return ResponseEntityUtils.get(null, MSG_CLOSE_PORTFOLIO_LOAN_ASSIGNED_STATUS_SUCCESSFULLY);
    }

    @GetMapping("/master/fetch-portfolio-name-number-and-master-portfolio-id")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')" +
            "or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, " +
            "AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioNameNumberAndMasterPortfolioId(HttpServletRequest request) {
        logger.info("PortfolioController - Inside fetchPortfolioNameNumberAndMasterPortfolioId method");
        return ResponseEntityUtils.get(portfolioService.fetchPortfolioNameNumberAndMasterPortfolioId(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PORTFOLIO_NAMES_NUMBER_AND_MASTER_PORTFOLIO_ID_FETCHED);
    }

    @GetMapping("/get-all-uploaded-documents")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps')  or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('TeamLeadOps') or hasRole('AgentOps')"+
            "or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, " +
            "AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")    public ResponseEntity<ResponseDTO> getFileLinkDocument(@RequestParam ("portLoanDetailsId") Long portLoanDetailsId) {
        logger.info("PortfolioController - Inside getFileLinkDocument method");
        return ResponseEntityUtils.get(portfolioService.getAllAttachment(portLoanDetailsId), MSG_UPLOADED_DOCUMENT_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/set-ownership-indicator-to-deceased")
    @PreAuthorize("hasRole('AdminOps') or hasRole('AdminData')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - AdminOps, AdminData ONLY")
    public ResponseEntity<ResponseDTO> setOwnershipIndicatorAsDeceased(@RequestParam ("delLoanId") String delLoanId,
                                                                       HttpServletRequest request){
        logger.info("PortfolioController - Inside setOwnershipIndicatorAsDeceased method");
        return ResponseEntityUtils.get(portfolioService.setOwnershipIndicatorAsDeceased(delLoanId,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_OWNERSHIP_INDICATOR_CHANGED_TO_DECEASED_SUCCESSFULLY);
    }

    @PostMapping("/update-document")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps')  or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('TeamLeadOps') or hasRole('AgentOps')" +
            "or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, " +
            "AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> updateDocument(@RequestPart(name = "id") String id,
                                                      @RequestPart(name = "docType") String docType,
                                                      @RequestPart(name = "files" , required = false) MultipartFile files) {
        logger.info("PortfolioController - Inside updateDocument method");
        if (files == null)
            throw new NotFoundException(ERROR_MISSING_FILE);
        portfolioService.updateDocument(id, docType, files);
        return ResponseEntityUtils.get(null, MSG_UPDATED_DOCUMENT_SUCCESSFULLY);
    }

    @GetMapping("/fetch-last-modified-users-of-deceased")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance')  or hasRole('AgentFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchLastModifiedUserDetailsOfDeceased(@RequestParam String portfolioNumber,@RequestParam String portfolioName){
        logger.info("PortfolioController - Inside fetchLastModifiedUserDetailsOfDeceased method");
        return ResponseEntityUtils.get(portfolioService.fetchLastModifiedUserDetailsOfDeceased(portfolioNumber,portfolioName),MSG_FETCH_LAST_MODIFIED_DETAILS_SUCCESSFULLY);
    }
}


