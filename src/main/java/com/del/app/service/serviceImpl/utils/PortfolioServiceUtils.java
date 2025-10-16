package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.PortLoanAssignee;
import com.del.app.entity.PortLoanDetails;
import com.del.app.entity.PortfolioDetails;
import com.del.app.entity.UserRoles;
import com.del.app.enums.Escalation;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.PortUploadType;
import com.del.app.enums.RoleType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.filters.FilterBuilder;
import com.del.app.properties.DocumentPath;
import com.del.app.repository.*;
import com.del.app.request.ManagePortfolioLoanRequest;
import com.del.app.request.ManagePortfolioRequest;
import com.del.app.request.PortfolioNameAndNumber;
import com.del.app.response.PortfolioDetailsResponse;
import com.del.app.response.TokenResponse;
import com.del.app.service.serviceImpl.specification.PortfolioSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.DEL_UNIQUE_ID;
import static com.del.app.utils.ConstantsUtils.*;

public class PortfolioServiceUtils {
    private static final Logger logger = LogManager.getLogger(PortfolioServiceUtils.class);
    @Autowired
    PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    PortfolioDetailsRepository portfolioDetailsRepository;
    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    private DocumentPath documentPath;

    @Autowired
    UserServiceUtils userServiceUtils;

    @Autowired
    UserRolesRepository userRolesRepository;

    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;

    @Autowired
    PortLoanEscalationRepository portLoanEscalationRepository;

    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;

    protected int countRowsWithData(Sheet sheet) {
        logger.info("PortfolioServiceUtils - Inside countRowsWithData method");
        int count = 0;

        for (int rowNum = 1; rowNum <= sheet.getPhysicalNumberOfRows(); rowNum++) {
            Row row = sheet.getRow(rowNum);
            if (row != null) {
                boolean hasData = false;
                for (int cellNum = 0; cellNum < row.getPhysicalNumberOfCells(); cellNum++) {
                    Cell cell = row.getCell(cellNum);
                    if (cell != null && cell.getCellType() != CellType.BLANK) {
                        hasData = true;
                        break;
                    }
                }
                if (hasData)
                    count++;
            }
        }
        return count;
    }

    protected int countHeadersColumn(Sheet sheet) {
        int count = 0;
        Row row = sheet.getRow(0);
        if (row != null) {
            for (int cellNum = 0; cellNum < row.getPhysicalNumberOfCells(); cellNum++) {
                Cell cell = row.getCell(cellNum);
                if (cell != null && cell.getCellType() != CellType.BLANK)
                    count++;
                else
                    break;
            }
        }
        return count;
    }

    protected String savePortfolioFile(MultipartFile file, String fileName, String portfolioName, String portfolioNumber) throws IOException {
        logger.info("PortfolioServiceUtils - Inside savePortfolioFile method");

        if(!Files.exists(Paths.get(documentPath.getPortfolioUploadDocs())))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        if (!Files.exists(Paths.get(documentPath.getPortfolioUploadDocs() + portfolioName))) {
            File newFolder = new File(documentPath.getPortfolioUploadDocs() + portfolioName);
            newFolder.mkdir();
        }

        if (!Files.exists(Paths.get(documentPath.getPortfolioUploadDocs() + portfolioName + "/" + portfolioNumber))) {
            File newFolder = new File(documentPath.getPortfolioUploadDocs() + portfolioName + "/" + portfolioNumber);
            newFolder.mkdir();
        }
        Path path = Paths.get(documentPath.getPortfolioUploadDocs() + portfolioName + "/" +portfolioNumber + "/" + fileName);
        Files.write(path, file.getBytes());
        return path.toString();
    }
    protected String savePortLoanDocsFile(MultipartFile file, String fileName, String portfolioName) throws IOException{
        if(!Files.exists(Paths.get(documentPath.getFileLinkUploadDocs())))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);
        if (!Files.exists(Paths.get(documentPath.getFileLinkUploadDocs() + portfolioName))) {
            File newFolder = new File(documentPath.getFileLinkUploadDocs() + portfolioName);
            newFolder.mkdir();
        }
        Path path = Paths.get(documentPath.getFileLinkUploadDocs() + portfolioName  + "/" + fileName);
        Files.write(path, file.getBytes());
        return path.toString();
    }

    protected List<String> getHeadersList(Sheet sheet){
        logger.info("PortfolioServiceUtils - Inside getHeadersList method");
        List<String> headers = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        if (headerRow != null) {
            for (int i = 0; i < countHeadersColumn(sheet); i++) {
                Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null) {
                    headers.add(cell.getStringCellValue().trim());
                }
            }
        }
        return headers;
    }

    public static List<String> getAllHeadersList(Sheet sheet){
        logger.info("PortfolioServiceUtils - Inside getHeadersList method");
        List<String> headers = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        if (headerRow != null) {
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null) {
                    headers.add(cell.getStringCellValue().trim());
                }
            }
        }
        return headers;
    }

    protected CellStyle yellowCellStyle(Workbook workbook){
        CellStyle yellowCellStyle = workbook.createCellStyle();
        yellowCellStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        yellowCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font yellowBoldFont = workbook.createFont();
        yellowBoldFont.setBold(true);
        yellowCellStyle.setFont(yellowBoldFont);
        return yellowCellStyle;
    }

    protected CellStyle boldFont(Workbook workbook){
        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        CellStyle boldStyle = workbook.createCellStyle();
        boldStyle.setFont(boldFont);
        return boldStyle;
    }

    protected Page<PortfolioDetailsResponse> getManagePortfolioPage(ManagePortfolioRequest managePortfolioRequest, List<Long> allChildUserIdList, Set<PortfolioDetailsResponse> portfolioDetailsResponseSet
            , Pageable pageable, TokenResponse tokenResponse){
        logger.info("PortfolioServiceUtils - Inside getManagePortfolioPage method");
        Specification<PortLoanAssignee> specification = Specification.where(null);
        if (managePortfolioRequest != null && managePortfolioRequest.getPortfolioNameAndNumbers() != null && (!managePortfolioRequest.getPortfolioNameAndNumbers().isEmpty())) {
            for (PortfolioNameAndNumber portfolioNameAndNumber : managePortfolioRequest.getPortfolioNameAndNumbers()) {
                Specification<PortLoanAssignee> subSpec = new FilterBuilder<PortLoanAssignee>()
                        .equals(PORTFOLIO_NAME, portfolioNameAndNumber != null ? portfolioNameAndNumber.getPortfolioName() : null)
                        .equals(PORTFOLIO_NUMBER, portfolioNameAndNumber != null ? portfolioNameAndNumber.getPortfolioNumber() : null)
                        .in(ASSIGN_TO_USER_ID, allChildUserIdList)
                        .build();
                specification = specification.or(subSpec);
            }
        }else {
            Specification<PortLoanAssignee> subSpec = new FilterBuilder<PortLoanAssignee>()
                    .in(ASSIGN_TO_USER_ID, allChildUserIdList)
                    .build();
            specification = specification.or(subSpec);
        }
        List<PortLoanAssignee> portLoanAssigneeList = portLoanAssigneeRepository.findAll(specification);

        portLoanAssigneeList = portLoanAssigneeList.stream().distinct().collect(Collectors.toList());

        for (PortLoanAssignee portLoanAssignee : portLoanAssigneeList) {
            PortfolioDetails portfolioDetails = portfolioDetailsRepository.findByPortfolioNameAndPortfolioNumberAndMaxVersion(portLoanAssignee.getPortfolioName(), portLoanAssignee.getPortfolioNumber());
            if (portfolioDetails.getIsActive() && masterPortfolioRepository.findById(portfolioDetails.getMasterPortfolioId()).get().getIsActive()) {
                portfolioDetailsResponseSet.add(new PortfolioDetailsResponse(portfolioDetails.getId(), portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber(), portfolioDetails.getCreationDate(),
                        portfolioDetails.getExecutionDate(), portfolioDetailsRepository.getSumOfSuccessAccounts(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                        tokenResponse.getAuthority().equals(RoleType.AgentOps.name()) ?
                                portLoanAssigneeRepository.countByAssignToUserIdInAndPortfolioNameAndPortfolioNumberAndPortLoanDetailsIdAndLoanStatusNot(allChildUserIdList, portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber(), LoanStatus.ESCALATED)
                                : portLoanAssigneeRepository.countByAssignToUserIdInAndPortfolioNameAndPortfolioNumber(allChildUserIdList, portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                        portfolioDetails.getVersion(), portfolioDetailsRepository.existsByIsActiveAndPortfolioNameAndPortfolioNumber(Boolean.TRUE, portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                        portfolioDetails.getLastModifiedDate(), Optional.ofNullable(portLoanAssigneeRepository.findSumOfAmountCollectedByPortfolioNameAndNumberAndUserId(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber(), allChildUserIdList)).orElse(BigDecimal.ZERO),
                        portfolioDetails.getMasterPortfolioId()));
            }
        }
        List<PortfolioDetailsResponse> portfolioDetailsResponseList = portfolioDetailsResponseSet.stream()
                .sorted(Comparator.comparing(PortfolioDetailsResponse::getLastModifiedDate).reversed())
                .collect(Collectors.toList());

        return new PageImpl<>(portfolioDetailsResponseList, pageable, portfolioDetailsResponseSet.size());
    }

    protected void isDelLoanIdHeaderExistInFileOld(Long uploadType, Sheet sheet) {
        int cellIndex = 0;
        if (uploadType == PortUploadType.Existing.value())
            cellIndex = sheet.getRow(0).getLastCellNum() - 1;

        String delLoanId = null;

        if (cellIndex >= 0) {
            Cell delLoanIdCell = sheet.getRow(0).getCell(cellIndex);

            if (delLoanIdCell != null && !delLoanIdCell.toString().trim().isEmpty())
                delLoanId = delLoanIdCell.toString();
        }

        if (delLoanId == null || !delLoanId.equalsIgnoreCase(DEL_UNIQUE_ID))
            throw new InvalidException(ERROR_EXCEL_DEL_UNIQUE_ID_NOT_FOUND);
    }

    protected void lastColumnValidation(Long uploadType, Sheet sheet) {
        int cellIndex = 0;
        cellIndex = sheet.getRow(0).getLastCellNum() - 1;

        String cellData = null;
        if (cellIndex >= 0) {
            Cell lastCell = sheet.getRow(0).getCell(cellIndex);

            if (lastCell != null && !lastCell.toString().trim().isEmpty())
                cellData = lastCell.toString();
        }
        //Validation if last column is Error Reasons
        if (cellData != null && cellData.equalsIgnoreCase(ERROR_REASONS))
            throw new InvalidException(ERROR_EXCEL_ERROR_REASONS_FOUND);

        if (uploadType == PortUploadType.New.value()) {
            //Validation if last column is del Unique Id in New
            if (cellData != null && cellData.equalsIgnoreCase(DEL_UNIQUE_ID))
                throw new InvalidException(ERROR_EXCEL_DEL_UNIQUE_ID_FOUND);
        }else if (uploadType == PortUploadType.Existing.value()){
            //Validation if last column does not have del unique Id in Existing
            if (cellData == null || !cellData.equalsIgnoreCase(DEL_UNIQUE_ID))
                throw new InvalidException(ERROR_EXCEL_DEL_UNIQUE_ID_NOT_FOUND);
        }
    }

    // Utility method to check if two dates have the same day
    protected boolean isSameDay(Date date1, Date date2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH)
                && cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }

    protected List<Long> getPortLoanDetailsIdFromSpec(ManagePortfolioLoanRequest managePortfolioLoanRequest, TokenResponse tokenResponse) {

        List<String> escalationRequestList = managePortfolioLoanRequest.getEscalationList();
        List<String> escalationList;

        if (managePortfolioLoanRequest.getEscalation() != null && managePortfolioLoanRequest.getEscalation())
            escalationList = portLoanEscalationRepository.getAllDistinctEscalationCodesByPortfolioNameAndNumber(managePortfolioLoanRequest.getPortfolioName(), managePortfolioLoanRequest.getPortfolioNumber(), Escalation.Zero.value());
        else
            escalationList = portLoanEscalationRepository.getNonEscalatedAccountsByPortfolioNameAndNumber(managePortfolioLoanRequest.getPortfolioName(), managePortfolioLoanRequest.getPortfolioNumber(), Escalation.Zero.value());

        managePortfolioLoanRequest.setEscalationList(escalationList);
        if (escalationRequestList != null && !escalationRequestList.isEmpty())
            managePortfolioLoanRequest.setEscalationList(escalationRequestList);

        Set<Long> assignedToUserIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

        if (tokenResponse.getRoleId() == RoleType.AdminData.value() || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name())
                || tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getRoleId() == RoleType.AdminFinance.value()
                || tokenResponse.getRoleId() == RoleType.TeamLeadFinance.value() || tokenResponse.getRoleId() == RoleType.AgentFinance.value()) {
            assignedToUserIdSet.addAll(userRolesRepository.findAllUserIdByRoleId((long) RoleType.AdminOps.value())
                    .stream()
                    .map(UserRoles::getId)
                    .flatMap(userRoleId -> userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE).stream())
                    .collect(Collectors.toSet()));
        }

        if (managePortfolioLoanRequest.getAssignTo() != null) {
            if (assignedToUserIdSet.contains(managePortfolioLoanRequest.getAssignTo())) {
                assignedToUserIdSet = new HashSet<>();
                assignedToUserIdSet.add(managePortfolioLoanRequest.getAssignTo());
            } else
                throw new NotFoundException(ERROR_USER_NOT_FOUND);
        }

        return portLoanDetailsRepository.findAll(PortfolioSpecification.managePortfolioLoans(managePortfolioLoanRequest, assignedToUserIdSet, tokenResponse))
                .stream()
                .map(PortLoanDetails::getId)
                .collect(Collectors.toList());
    }

    public String moveFileToHistoryAndUploadDocument(String existingFilePath, PortLoanDetails portLoanDetails, MultipartFile files) {
        try {
            Path sourcePath = Paths.get(existingFilePath);
            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName()))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber()))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId()))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId() + "/" + HISTORY))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId() + "/" + HISTORY);
                newFolder.mkdir();
            }
            String targetDirectory = documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId() + "/" + HISTORY;
            Path targetPath = Path.of(targetDirectory);
            String[] parts = existingFilePath.split("/");
            String fileName = parts[parts.length - 1];
            Path targetFile = targetPath.resolve(fileName);
            if (Files.exists(sourcePath)) {
                Files.move(sourcePath, targetFile, StandardCopyOption.REPLACE_EXISTING);
            } else
                throw new NotFoundException(ERROR_MISSING_FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
        String filePath = uploadDocumentServiceUtils.uploadDocuments(files, documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/", portLoanDetails.getDelLoanId());
        return filePath;
    }

}
