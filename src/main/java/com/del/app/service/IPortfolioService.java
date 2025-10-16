package com.del.app.service;

import com.del.app.dto.*;
import com.del.app.entity.PortSuccessLoans;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.PortUploadType;
import com.del.app.enums.UploadErrorType;
import com.del.app.exception.NotFoundException;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.servicemapper.IOriginalLenderMapper;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

public interface IPortfolioService {
    MasterPortfolioDTO addMasterPortfolio(AddMasterPortfolioRequest addMasterPortfolioRequest, TokenResponse tokenResponse);

    MasterPortfolioDTO editMasterPortfolio(long masterPortfolioId, EditMasterPortfolioRequest editMasterPortfolioRequest,TokenResponse tokenResponse);

    PortfolioUploadResponse uploadPortfolio(PortfolioDetailsRequest portfolioDetailsRequest, MultipartFile file, TokenResponse tokenResponse)
            throws InvalidFormatException, IOException, ExecutionException, InterruptedException, ParseException;

    PortfolioUploadResponse uploadPortLoanDocDetails(String portfolioName, String templateId, MultipartFile file, TokenResponse tokenResponse) throws IOException;

    List<PortfolioNumberResponse> masterPortfolioNumberByPortfolioName(String portfolioName);

    void validateExcelHeader(Long templateId, MultipartFile file, Long uploadType) throws IOException;

    List<MasterExcelTemplateDTO> getAllUploadTemplate();

    List<PortUploadType> fetchAllPortfolioUploadType();

    Page<PortLoanErrorDTO> fetchErrorRecords(Long portJobDetailsId, UploadErrorType uploadErrorType, Pageable pageable) throws NotFoundException;

    Page<PortSuccessLoans> fetchSuccessRecords(Long portJobDetailsId, final Pageable pageable) throws NotFoundException;

    List<PortJobDetailsResponse> fetchPortfolioUploadStatusByJobStatus(String status, TokenResponse tokenResponse);

    Page<PortfolioDetailsResponse> managePortfolio(final Pageable pageable, ManagePortfolioRequest managePortfolioRequest, TokenResponse tokenResponse);

    AdditionalRecordsResponse additionalRecords(String portfolioName, String portfolioNumber, BigDecimal version, Date cutOffDate, Date executionDate, MultipartFile file,TokenResponse tokenResponse) throws InvalidFormatException, IOException, ExecutionException, InterruptedException;

    void unAssignPortfolioLoan(UnAssignedPortLoanRequest unAssignedPortLoanRequest, TokenResponse tokenResponse);

    Page<MasterPortfolioResponse> searchPortfolioMaster(List<String> portfolioNameList, List<String> portfolioNumberList, List<String> createdByList, Pageable pageable);

    List<PortfolioNameAndNumberResponse> fetchPortfolioNameAndNumber(TokenResponse tokenResponse);
    List<IOriginalLenderMapper> fetchPortfolioNameAndLenderCode(TokenResponse tokenResponse);

    void assignPortLoansToUser(AssignPortLoanToUserRequest assignPortLoanToUserRequest, TokenResponse tokenResponse);

    Page<ManagePortfolioLoansResponse> managePortfolioLoans(ManagePortfolioLoanRequest managePortfolioLoanRequest, TokenResponse tokenResponse) throws ParseException;

    PortfolioVersionAndDateResponse fetchVersionAndDate(PortfolioVersionRequest portfolioVersionRequest);

    Page<MasterPortfolioDTO> manageMasterPortfolio(final Pageable pageable, ManageMasterPortRequest manageMasterPortRequestList);

    List<String> createdByNames();

    Page<PortfolioUploadStatusResponse> getPortfolioUploadStatus(final Pageable pageable, PortfolioUploadStatusRequest portfolioUploadStatusRequest, TokenResponse tokenResponse);

    List<String> portfolioCreatedByNames();

    MasterPortfolioDTO getMasterPortfolioById(Long id);

    MasterPortfolioNumberResponse fetchPortfolioNumbers(String portfolioName);

    PortfolioNameResponse fetchMasterPortfolioNames();

    List<UserNameAndUserIdResponse> getAssignedTo(String portfolioName, String portfolioNumber, TokenResponse tokenResponse);

    IntermediaryResponse fetchIntermediaryCode();

    IntermediaryResponse addIntermediary(IntermediaryRequest intermediaryRequest,TokenResponse response);

    IntermediariesResponse getIntermediaries();

    LenderResponse fetchLenderCode();

    TemplateDownloadResponse templateDownload(Long templateId,Boolean additionalUpload, TokenResponse tokenResponse) throws IOException;

    LendersResponse getLenderCodeAndPortfolioName();

    PortfolioApprovalDTO editPortfolioApproval(Long portfolioApprovalId, EditPortfolioApprovalRequest editPortfolioApprovalRequest, TokenResponse tokenResponse);

    Page<PortfolioApprovalDTO> fetchAllPortfolioApproval(final Pageable pageable, Long portfolioDetailsId, String verifiedBy, List<ApprovalStatus> statusList);

    List<AlternateLenderDTO> getMasterPortfolioByLenderCode(String lenderCode);

    AddCommentAndAttachmentsResponse addCommentAndAttachments(String delLoanId, String comment, List<MultipartFile> files, TokenResponse tokenResponse) throws IOException;

    TemplateDownloadResponse downloadAttachments(String attachmentId, Boolean isLoanRelated) throws IOException;

    String updateEscalationCode(UpdateEscalationCodeRequest updateEscalationCodeRequest,TokenResponse tokenResponse);

    EscalationCodeResponse fetchEscalationCodes(String portfolioName,String portfolioNumber);
    EscalationCodeResponse fetchEscalationCodesByDelLoanId(FetchEscalationByDelLoanIdRequest fetchEscalationByDelLoanIdRequest,TokenResponse tokenResponse);
    Page<PortfolioDetailsResponse> managePortfolioVersionDetails(Pageable pageable, ManagePortfolioVersionDetailsRequest managePortfolioVersionDetailsRequest, TokenResponse tokenResponse);

    List<PortfolioVersionResponse> fetchVersionsByPortfolioNamesAndNumbers(PortfolioNamesAndNumbersRequest portfolioNamesAndNumbersRequest);

    Page<ManagePortfolioLoansResponse> managePortfolioHistoryLoans(Pageable pageable, ManagePortfolioHistoryLoansRequest managePortfolioHistoryLoansRequest, TokenResponse tokenResponse);

    PortfolioDetailsResponse fetchPortDetailsByDelRequestNumber(String delRequestNumber, TokenResponse tokenResponse);

    LenderIdResponse getLenderIdByPortfolioName(String portfolioName, String lenderId);
    DelLoanIdResponse getDelLoanIdByLenderIdAndLenderName(String lenderId, String lenderName);

    PortLoanEscalationResponse fetchUpdatedEscalationCode(String delLoanId);
    void updateEscalationCodeByDelLoanId(UpdateEscalationRequest updateEscalationRequest, TokenResponse tokenResponse);
    Page<PortLoanDocDetailsDTO> fetchLoanDocsSuccessRecords(Long portJobDetailsId, final Pageable pageable) throws NotFoundException;

    Page<PortLoanDocDetailsErrorDTO> fetchErrorRecordsOfPortLoanDocDetails(Long portJobDetailsId, UploadErrorType uploadErrorType, Pageable pageable) throws NotFoundException;
    PortLoanAssigneeJobDetailsDTO fetchAssignPortLoansCounts(Long masterPortfolioId);

    void closeAssignPortLoansStatus(Long masterPortfolioId);
    List<PortfolioNameNumberAndMasterPortfolioIdResponse> fetchPortfolioNameNumberAndMasterPortfolioId(TokenResponse tokenResponse);

    AllAttachmentsResponse getAllAttachment(Long portLoanDetailsId);

    void unSuppressPortLoans(UnSuppressPortLoansRequest unsuppressPortLoansRequest, TokenResponse tokenResponse);

    PortLoanAmountsResponse PortLoanAmounts(PortLoanAmountsRequest portLoanAmountsRequest, TokenResponse tokenResponse);
    DeceasedAccountResponse setOwnershipIndicatorAsDeceased(String delLoanId, TokenResponse tokenResponse);

    void updateDocument(String id,String docType,MultipartFile files);

    List<UserNameAndUserIdResponse> fetchLastModifiedUserDetailsOfDeceased(String portfolioNumber,String portfolioName);
}
