package com.del.app.service.serviceImpl.utils;


import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.exception.UnsupportedDocumentException;
import com.del.app.properties.DelLoansProperties;
import com.del.app.properties.DocumentPath;
import com.del.app.repository.*;
import com.del.app.request.CustomizedSettlementRequest;
import com.del.app.request.DelLoansRequest;
import com.del.app.request.EmiCalculatorRequest;
import com.del.app.request.UploadKycDocRequest;
import com.del.app.response.*;
import com.del.app.service.IUploadDocumentService;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.INVALID_MODE_OF_PAYMENT;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.ZERO;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.*;
import static com.del.app.utils.CommonUtils.validateFields;
import static com.del.app.utils.ConstantsUtils.*;

@Component
public class DelLoanServiceUtils {

    private static final Logger logger = LogManager.getLogger(DelLoanServiceUtils.class);

    @Autowired
    private PortLoanKycDetailsTempRepository portLoanKycDetailsTempRepository;
    @Autowired
    private IUploadDocumentService uploadDocumentService;
    @Autowired
    private DocumentPath documentPath;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PortLoanKycDetailsRepository portLoanKycDetailsRepository;
    @Autowired
    private PortLoanEscalationRepository portLoanEscalationRepository;
    @Autowired
    private DelLoansProperties delLoansProperties;
    @Autowired
    private TaskRequestServiceUtils taskRequestServiceUtils;
    @Autowired
    private LoanSettlementRepository loanSettlementRepository;
    @Autowired
    private CustomizedSettlementRepository customizedSettlementRepository;

    protected LumpsumCalculatorResponse calculateLumpsumAmount(EmiCalculatorRequest emiCalculatorRequest,LocalDate startDate,Boolean forView) {
        logger.info("DelLoanServiceUtils - Inside calculateLumpsumAmount method");

        validateInterestRate(emiCalculatorRequest.getInterestRate());

        long numberOfDays = (Boolean.TRUE.equals(forView))
                ? ChronoUnit.DAYS.between(startDate, emiCalculatorRequest.getDate())
                : ChronoUnit.DAYS.between(LocalDate.now(), emiCalculatorRequest.getDate());

        BigDecimal interestAmount = (emiCalculatorRequest.getAmountDisbursed()
                .multiply(emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN))
                .multiply(BigDecimal.valueOf(numberOfDays))
                .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_DOWN));

        return new LumpsumCalculatorResponse(emiCalculatorRequest.getDate(), emiCalculatorRequest.getAmountDisbursed(), numberOfDays, interestAmount, emiCalculatorRequest.getAmountDisbursed().add(interestAmount));
    }

    protected List<InstallmentCalculatorResponse> calculateInstallmentSchedules(EmiCalculatorRequest emiCalculatorRequest) {
        logger.info("DelLoanServiceUtils - Inside calculateInstallmentSchedules method");

        if (emiCalculatorRequest.getDate() == null)
            throw new InvalidException(ERROR_PROVIDE_PAYMENT_DATE);

        if (emiCalculatorRequest.getLoanTenure() == null || emiCalculatorRequest.getLoanTenure() == 0)
            throw new InvalidException(ERROR_LOAN_TENURE_CAN_NOT_BE_NULL);

        validateInterestRate(emiCalculatorRequest.getInterestRate());

        LocalDate startDate = emiCalculatorRequest.getDate();
        LocalDate endDate = startDate.plusMonths(emiCalculatorRequest.getLoanTenure());

        List<InstallmentCalculatorResponse> installmentCalculatorResponseList = new ArrayList<>();

        if (startDate.getDayOfMonth() == TWENTY_NINE || startDate.getDayOfMonth() == THIRTY || startDate.getDayOfMonth() == THIRTY_ONE)
            throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_START_DATE);

        long noOfMonths = ChronoUnit.MONTHS.between(startDate, endDate);

        BigDecimal principalAmount = emiCalculatorRequest.getAmountDisbursed().divide(BigDecimal.valueOf(noOfMonths), 2, RoundingMode.HALF_DOWN);
        LocalDate paymentDate = startDate;
        BigDecimal principalOutstandingAmount = emiCalculatorRequest.getAmountDisbursed();
        BigDecimal x = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal y = x.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
        BigDecimal interestAmount = principalOutstandingAmount.multiply(y).setScale(2, RoundingMode.HALF_UP);

        for (int i = 1; i <= noOfMonths; i++) {

            InstallmentCalculatorResponse installmentCalculatorResponse = new InstallmentCalculatorResponse();

            installmentCalculatorResponse.setPaymentDate(paymentDate);
            installmentCalculatorResponse.setPrincipalOutstandingAmount(principalOutstandingAmount);
            installmentCalculatorResponse.setEmiAmount(principalAmount.add(interestAmount));
            installmentCalculatorResponse.setPrincipalAmount(principalAmount);
            installmentCalculatorResponse.setInterestAmount(interestAmount);
            BigDecimal principalOutStandingAfterPayment = principalOutstandingAmount.subtract(principalAmount);

            if (principalOutStandingAfterPayment.compareTo(BigDecimal.valueOf(0)) <= 0)
                installmentCalculatorResponse.setPrincipalOutStandingAfterPayment(BigDecimal.valueOf(0));
            else
                installmentCalculatorResponse.setPrincipalOutStandingAfterPayment(principalOutstandingAmount.subtract(principalAmount));

            paymentDate = paymentDate.plusMonths(1);
            principalOutstandingAmount = principalOutstandingAmount.subtract(principalAmount);
            x = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            y = x.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
            interestAmount = principalOutstandingAmount.multiply(y).setScale(2, RoundingMode.HALF_UP);
            installmentCalculatorResponseList.add(installmentCalculatorResponse);
        }
        return installmentCalculatorResponseList;
    }

    protected List<InstallmentCalculatorResponse> calculateEmiSchedules(EmiCalculatorRequest emiCalculatorRequest) {
        logger.info("DelLoanServiceUtils - Inside calculateEmiSchedules method");

        if (emiCalculatorRequest.getDate() == null)
            throw new InvalidException(ERROR_PROVIDE_PAYMENT_DATE);

        if (emiCalculatorRequest.getLoanTenure() == null || emiCalculatorRequest.getLoanTenure() == 0)
            throw new InvalidException(ERROR_LOAN_TENURE_CAN_NOT_BE_NULL);

        LocalDate startDate = emiCalculatorRequest.getDate();
        LocalDate endDate = startDate.plusMonths(emiCalculatorRequest.getLoanTenure());

        validateInterestRate(emiCalculatorRequest.getInterestRate());

        List<InstallmentCalculatorResponse> installmentCalculatorResponseList = new ArrayList<>();

        if (startDate.getDayOfMonth() == TWENTY_NINE || startDate.getDayOfMonth() == THIRTY || startDate.getDayOfMonth() == THIRTY_ONE)
            throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_START_DATE);

        long noOfMonths = ChronoUnit.MONTHS.between(startDate, endDate);

        BigDecimal monthlyEmiAmount = getMonthlyEmiAmount(noOfMonths, emiCalculatorRequest);

        LocalDate paymentDate = startDate;
        BigDecimal principalOutstandingAmount = emiCalculatorRequest.getAmountDisbursed();
        BigDecimal x = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal y = x.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
        BigDecimal interestAmount = principalOutstandingAmount.multiply(y).setScale(2, RoundingMode.HALF_UP);
        BigDecimal principalAmount = monthlyEmiAmount.subtract(interestAmount);
        BigDecimal emiAmount;
        BigDecimal principalOutStandingAfterPayment;

        long count = 1;

        for (int i = 1; i <= noOfMonths; i++) {
            InstallmentCalculatorResponse installmentCalculatorResponse = new InstallmentCalculatorResponse();

            installmentCalculatorResponse.setPaymentDate(paymentDate);
            installmentCalculatorResponse.setPrincipalOutstandingAmount(principalOutstandingAmount);
            installmentCalculatorResponse.setInterestAmount(interestAmount);

            if (monthlyEmiAmount.subtract(interestAmount).compareTo(principalOutstandingAmount) > 0)
                installmentCalculatorResponse.setPrincipalAmount(principalOutstandingAmount);
            else
                installmentCalculatorResponse.setPrincipalAmount(principalAmount);

            emiAmount = BigDecimal.valueOf(installmentCalculatorResponse.getPrincipalAmount().add(installmentCalculatorResponse.getInterestAmount()).setScale(0, RoundingMode.DOWN).intValue());
            installmentCalculatorResponse.setEmiAmount(emiAmount);

            if (count == noOfMonths)
                installmentCalculatorResponse.setPrincipalOutStandingAfterPayment(installmentCalculatorResponse.getPrincipalOutstandingAmount().add(installmentCalculatorResponse.getInterestAmount()).subtract(installmentCalculatorResponse.getEmiAmount()));
            else {
                principalOutStandingAfterPayment = principalOutstandingAmount.subtract(principalAmount);
                installmentCalculatorResponse.setPrincipalOutStandingAfterPayment(principalOutStandingAfterPayment);
            }

            paymentDate = paymentDate.plusMonths(1);
            principalOutstandingAmount = principalOutstandingAmount.subtract(principalAmount);
            x = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            y = x.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
            interestAmount = principalOutstandingAmount.multiply(y).setScale(2, RoundingMode.HALF_UP);
            principalAmount = monthlyEmiAmount.subtract(interestAmount);

            installmentCalculatorResponseList.add(installmentCalculatorResponse);
            count++;
        }
        return installmentCalculatorResponseList;
    }

    protected List<CustomizedCalculatorResponse> calculateCustomizedSchedules(EmiCalculatorRequest emiCalculatorRequest,LocalDate startDate,Boolean forView) {
        logger.info("DelLoanServiceUtils - Inside calculateCustomizedSchedules method");

        if (emiCalculatorRequest.getCustomizedCalculatorRequestList() == null || emiCalculatorRequest.getCustomizedCalculatorRequestList().isEmpty())
            throw new InvalidException(ERROR_REQUEST_IS_NULL);

        validateInterestRate(emiCalculatorRequest.getInterestRate());

        BigDecimal totalCustomizedAmountAgreed = new BigDecimal(0);
        List<CustomizedCalculatorResponse> customizedCalculatorResponseList = new ArrayList<>();

        totalCustomizedAmountAgreed = totalCustomizedAmountAgreed.add(emiCalculatorRequest.getCustomizedCalculatorRequestList().stream()
                .map(CustomizedSettlementRequest::getInstallmentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        if (emiCalculatorRequest.getAmountDisbursed().compareTo(totalCustomizedAmountAgreed) != 0)
            throw new InvalidException(ERROR_SUM_OF_CUSTOMIZED_AGREED_AMOUNT + emiCalculatorRequest.getAmountDisbursed());

        LocalDate previous;
        if (Boolean.TRUE.equals(forView))
            previous = startDate;
        else
            previous = LocalDate.now();

        BigDecimal previousPrincipalOutStanding = emiCalculatorRequest.getAmountDisbursed();
        BigDecimal previousPrincipalAmount = BigDecimal.ZERO;
        BigDecimal totalInterestCollected = BigDecimal.ZERO;
        long count = 1;

        for (CustomizedSettlementRequest request : emiCalculatorRequest.getCustomizedCalculatorRequestList()) {

            CustomizedCalculatorResponse customizedCalculatorResponse = new CustomizedCalculatorResponse();
            customizedCalculatorResponse.setPaymentDate(request.getInstallmentDate());
            long timePastLastPaymentDate = ChronoUnit.DAYS.between(previous, request.getInstallmentDate());
            previous = request.getInstallmentDate();
            customizedCalculatorResponse.setTimePastLastPayment(timePastLastPaymentDate);
            customizedCalculatorResponse.setPrincipalOutstandingAmount(previousPrincipalOutStanding.subtract(previousPrincipalAmount));
            previousPrincipalOutStanding = customizedCalculatorResponse.getPrincipalOutstandingAmount();

            BigDecimal x = BigDecimal.valueOf(timePastLastPaymentDate);
            BigDecimal y = customizedCalculatorResponse.getPrincipalOutstandingAmount().multiply(x);
            BigDecimal interestRate = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);
            BigDecimal z = y.multiply(interestRate).divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_DOWN);
            customizedCalculatorResponse.setInterestAmount(z);
            totalInterestCollected = totalInterestCollected.add(customizedCalculatorResponse.getInterestAmount());
            customizedCalculatorResponse.setPrincipalAmount(request.getInstallmentAmount().subtract(z));
            previousPrincipalAmount = customizedCalculatorResponse.getPrincipalAmount();
            customizedCalculatorResponse.setPrincipalOutStandingAfterPayment(customizedCalculatorResponse.getPrincipalOutstandingAmount().subtract(customizedCalculatorResponse.getPrincipalAmount()));

            if (count == emiCalculatorRequest.getCustomizedCalculatorRequestList().size())
                customizedCalculatorResponse.setEmiAmount(request.getInstallmentAmount().add(totalInterestCollected));
            else
                customizedCalculatorResponse.setEmiAmount(request.getInstallmentAmount());

            customizedCalculatorResponseList.add(customizedCalculatorResponse);
            count++;
        }
        return customizedCalculatorResponseList;
    }

    protected BigDecimal getMonthlyEmiAmount(long noOfMonths, EmiCalculatorRequest emiCalculatorRequest) {
        logger.info("DelLoanServiceUtils - Inside getMonthlyEmiAmount method");

        BigDecimal amountDisbursed = emiCalculatorRequest.getAmountDisbursed();

        BigDecimal interestRate = emiCalculatorRequest.getInterestRate().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_DOWN);

        BigDecimal interestRatePerMonth = interestRate.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);

        double x = 1L + interestRatePerMonth.doubleValue();

        BigDecimal y = BigDecimal.valueOf(Math.pow(x, noOfMonths));

        BigDecimal numerator = amountDisbursed.multiply(interestRatePerMonth).multiply(y);
        BigDecimal denominator = y.subtract(BigDecimal.valueOf(1));
        return numerator.divide(denominator, 0, RoundingMode.CEILING);
    }

    protected String uploadDocument(UploadKycDocRequest uploadKycDocRequest) {
        logger.info("DelLoanServiceUtils - Inside uploadDocument method");

        Pattern pattern;
        Matcher matcher;
        PortLoanKycDetailsTemp portLoanKycDetailsTemp = new PortLoanKycDetailsTemp();

        String nameAsPerDocument = uploadKycDocRequest.getNameAsPerDocument();
        String docAttachmentNo = uploadKycDocRequest.getDocAttachmentNo();
        String kycDocType = uploadKycDocRequest.getKycDocType();
        String documentNumber = uploadKycDocRequest.getDocumentNumber();
        String documentName = uploadKycDocRequest.getDocumentName();
        String vidNumber = uploadKycDocRequest.getVidNumber();
        String validTill = uploadKycDocRequest.getValidTill();
        MultipartFile file = uploadKycDocRequest.getFile();

        if (Boolean.TRUE.equals(portLoanKycDetailsTempRepository.existsByDocAttachmentNoAndKycDocType(docAttachmentNo, KycDocType.valueOf(kycDocType))))
            portLoanKycDetailsTempRepository.deleteByDocAttachmentNoAndKycDocType(docAttachmentNo, KycDocType.valueOf(kycDocType));

        if (!(kycDocType.equals(KycDocType.AADHAAR_CARD.name()) || kycDocType.equals(KycDocType.VOTER_ID.name()) || kycDocType.equals(KycDocType.PAN_CARD.name()) || kycDocType.equals(KycDocType.PASSPORT.name()) || kycDocType.equals(KycDocType.DRIVING_LICENSE.name()) || kycDocType.equals(KycDocType.OTHER_DOCUMENT.name())))
            throw new InvalidException(ERROR_INVALID_KYC_DOCUMENT_TYPE);

        portLoanKycDetailsTemp.setKycDocType(KycDocType.valueOf(kycDocType));

        pattern = Pattern.compile(NAME_REGEX);
        matcher = pattern.matcher(nameAsPerDocument.trim());
        if (!matcher.matches()) {
            throw new InvalidException(ERROR_INVALID_NAME_AS_PER_DOCUMENT);
        }
        portLoanKycDetailsTemp.setNameAsPerDocument(nameAsPerDocument.trim());

        if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.AADHAAR_CARD)) {

            pattern = Pattern.compile(AADHAR_CARD_NUMBER_REGEX);
            matcher = pattern.matcher(documentNumber.trim());
            if (!matcher.matches()) {
                throw new InvalidException(ERROR_INVALID_AADHAAR_NUMBER);
            }
            portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());
            portLoanKycDetailsTemp.setVidNumber(vidNumber == null ? null : vidNumber.trim());

        } else if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.PAN_CARD)) {

            pattern = Pattern.compile(PAN_CARD_REGEX);
            matcher = pattern.matcher(documentNumber.trim());
            if (!matcher.matches()) {
                throw new InvalidException(ERROR_INVALID_PAN_CARD_NUMBER);
            }
            portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());

        } else if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.DRIVING_LICENSE) ||
                portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.PASSPORT) ||
                portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.VOTER_ID)) {

            if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.DRIVING_LICENSE)) {

                if (!validateFields(documentNumber.replaceAll(SPECIAL_CHARS2_REGEX, EMPTY_STRING), DRIVING_LICENSE_REGEX)) {
                    throw new InvalidException(ERROR_INVALID_DRIVING_LICENCE_NUMBER);
                }
                portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());

            } else if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.PASSPORT)) {

                pattern = Pattern.compile(PASSPORT_NUMBER_REGEX);
                matcher = pattern.matcher(documentNumber.trim());
                if (!matcher.matches()) {
                    throw new InvalidException(ERROR_INVALID_PASSPORT_NUMBER);
                }
                portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());

            } else {
                pattern = Pattern.compile(VOTER_ID_REGEX);
                matcher = pattern.matcher(documentNumber.trim());
                if (!matcher.matches()) {
                    throw new InvalidException(ERROR_INVALID_VOTER_ID_NUMBER);
                }
                portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());
            }

            portLoanKycDetailsTemp.setValidTill(CommonUtils.getDate(LocalDate.parse(validTill)));

        } else if (portLoanKycDetailsTemp.getKycDocType().equals(KycDocType.OTHER_DOCUMENT)) {
            portLoanKycDetailsTemp.setDocumentName(documentName.trim());
            portLoanKycDetailsTemp.setDocumentNumber(documentNumber.trim());
        }

        if (docAttachmentNo != null)
            portLoanKycDetailsTemp.setDocAttachmentNo(docAttachmentNo);
        else
            portLoanKycDetailsTemp.setDocAttachmentNo(UUID.randomUUID().toString());

        if (file != null) {
            if (!Files.exists(Paths.get(documentPath.getLoanDocs())))
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

            if (!(Objects.equals(file.getContentType(), JPEG_CONTENT_TYPE) || Objects.equals(file.getContentType(), PDF_CONTENT_TYPE)))
                throw new UnsupportedDocumentException(UNSUPPORTED_KYC_DOC_FILE_TYPE);

            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + TEMPORARY_FOLDER_NAME))) {
                File newFolder = new File(documentPath.getLoanDocs() + TEMPORARY_FOLDER_NAME);
                newFolder.mkdir();
            }
            String filePath = uploadDocumentService.upload(file, documentPath.getLoanDocs(), TEMPORARY_FOLDER_NAME);
            portLoanKycDetailsTemp.setDocPath(filePath);
        }
        portLoanKycDetailsTempRepository.save(portLoanKycDetailsTemp);
        return portLoanKycDetailsTemp.getDocAttachmentNo();
    }

    protected EmiCalculatorResponse getTotalPrincipalAmountAndInterestAmount(List<InstallmentCalculatorResponse> installmentCalculatorResponseList) {
        logger.info("DelLoanServiceUtils - Inside getTotalPrincipalAmountAndInterestAmount method");
        BigDecimal totalPrincipalAmount = new BigDecimal(0);
        BigDecimal totalInterestedCollected = new BigDecimal(0);

        totalPrincipalAmount = totalPrincipalAmount.add(installmentCalculatorResponseList.stream()
                .map(InstallmentCalculatorResponse::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        totalInterestedCollected = totalInterestedCollected.add(installmentCalculatorResponseList.stream()
                .map(InstallmentCalculatorResponse::getInterestAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return new EmiCalculatorResponse(totalPrincipalAmount, totalInterestedCollected);

    }

    protected void validateInterestRate(BigDecimal interestRate) {
        logger.info("DelLoanServiceUtils - Inside validateInterestRate method");
        if (interestRate.compareTo(BigDecimal.valueOf(0)) == 0 ||
                interestRate.toString().startsWith(STRING_ZERO) ||
                interestRate.compareTo(BigDecimal.valueOf(99)) > 0)
            throw new InvalidException(ERROR_INVALID_INTEREST_RATE);
    }

    protected PortLoanDetails setPortLoanDetails(DelLoansRequest delLoansRequest, TokenResponse tokenResponse) {
        logger.info("DelLoanServiceUtils - Inside setPortLoanDetails method");
        PortLoanDetails portLoanDetails = new PortLoanDetails();
        portLoanDetails.setDateOfLoanDisbursal(CommonUtils.getDate(LocalDate.now()));
        portLoanDetails.setDelId(DELCAPITAL_DEL_ID);
        portLoanDetails.setGender(String.valueOf(delLoansRequest.getGender()).trim());
        portLoanDetails.setIntermediaryCode(DELCAPITAL_DEFAULT);
        portLoanDetails.setLenderCode(DELCAPITAL_DEFAULT);
        portLoanDetails.setLoanStatus(LoanStatus.OPEN);
        portLoanDetails.setLoanSubStatus(LoanSubStatus.NIL_NO_PAYMENT);
        portLoanDetails.setPortfolioName(delLoansProperties.getOriginalLender());
        portLoanDetails.setPortfolioNumber(DELCAPITAL_DEFAULT);
        portLoanDetails.setRestructured(DELCAPITAL_DEFAULT);
        portLoanDetails.setUserId(tokenResponse.getUserId());
        portLoanDetails.setZipcode(Long.valueOf(delLoansRequest.getZipcode()));
        portLoanDetails.setInitialLoanAmount(delLoansRequest.getEmiCalculatorRequest().getAmountDisbursed());
        portLoanDetails.setPrincipalOutstanding(delLoansRequest.getEmiCalculatorRequest().getAmountDisbursed());
        portLoanDetails.setIsActive(Boolean.TRUE);
        portLoanDetails.setIsDelLoan(Boolean.TRUE);
        String delLoanId = getDelLoanId(portLoanDetails);
        portLoanDetails.setDelLoanId(delLoanId);
        portLoanDetails.setLenderId(portLoanDetails.getDelLoanId());
        return portLoanDetails;
    }

    protected String getDelLoanId(PortLoanDetails portLoanDetails) {
        logger.info("DelLoanServiceUtils - Inside getDelLoanId method");
        String delLoanIdPrefix = portLoanDetails.getLenderCode() + "-" + portLoanDetails.getIntermediaryCode() + "-" + portLoanDetails.getPortfolioNumber();
        Long eCount = 0L;
        if (Boolean.TRUE.equals(portLoanDetailsRepository.existsByPortfolioName(portLoanDetails.getPortfolioName())))
            eCount = portLoanDetailsRepository.findMaxDelLoanIdByPortfolioName(portLoanDetails.getPortfolioName());
        String eSeqNo = String.format("A%04d", ++eCount);
        StringBuilder delLoanId = new StringBuilder(delLoanIdPrefix).append("-").append(portLoanDetails.getRestructured()).append("-").append(eSeqNo).append("-").append(portLoanDetails.getDelId());
        portLoanDetails.setESeqNo(eSeqNo);
        return String.valueOf(delLoanId);
    }

    protected PortLoanDetailsInfo setPortLoanDetailsInfo(DelLoansRequest delLoansRequest, PortLoanDetails portLoanDetails, Long userId) {
        logger.info("DelLoanServiceUtils - Inside setPortLoanDetailsInfo method");

        PortLoanDetailsInfo portLoanDetailsInfo = new PortLoanDetailsInfo();

        for (KycDocType kycDocType : delLoansRequest.getKycDocTypes()) {

            if (kycDocType.equals(KycDocType.AADHAAR_CARD)) {
                Optional<PortLoanKycDetailsTemp> optionalPortLoanKycDetailsTemp = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(delLoansRequest.getDocAttachmentNo(), KycDocType.AADHAAR_CARD);
                if (optionalPortLoanKycDetailsTemp.isEmpty())
                    throw new InvalidException(ERROR_LOAN_KYC_DOCUMENT_IS_NOT_PRESENT);
                portLoanDetailsInfo.setAadhaarNumber(Long.valueOf(optionalPortLoanKycDetailsTemp.get().getDocumentNumber().trim()));
            }

            if (kycDocType.equals(KycDocType.PASSPORT)) {
                Optional<PortLoanKycDetailsTemp> optionalPortLoanKycDetailsTemp = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(delLoansRequest.getDocAttachmentNo(), KycDocType.PASSPORT);
                if (optionalPortLoanKycDetailsTemp.isEmpty())
                    throw new InvalidException(ERROR_LOAN_KYC_DOCUMENT_IS_NOT_PRESENT);
                portLoanDetailsInfo.setPassportNumber(optionalPortLoanKycDetailsTemp.get().getDocumentNumber().trim());
            }

            if (kycDocType.equals(KycDocType.PAN_CARD)) {
                Optional<PortLoanKycDetailsTemp> optionalPortLoanKycDetailsTemp = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(delLoansRequest.getDocAttachmentNo(), KycDocType.PAN_CARD);
                if (optionalPortLoanKycDetailsTemp.isEmpty())
                    throw new InvalidException(ERROR_LOAN_KYC_DOCUMENT_IS_NOT_PRESENT);
                portLoanDetailsInfo.setPanCardNumber(optionalPortLoanKycDetailsTemp.get().getDocumentNumber().trim());
            }

            if (kycDocType.equals(KycDocType.DRIVING_LICENSE)) {
                Optional<PortLoanKycDetailsTemp> optionalPortLoanKycDetailsTemp = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(delLoansRequest.getDocAttachmentNo(), KycDocType.DRIVING_LICENSE);
                if (optionalPortLoanKycDetailsTemp.isEmpty())
                    throw new InvalidException(ERROR_LOAN_KYC_DOCUMENT_IS_NOT_PRESENT);
                portLoanDetailsInfo.setDrivingLicenceNumber(optionalPortLoanKycDetailsTemp.get().getDocumentNumber().trim());
            }

            if (kycDocType.equals(KycDocType.VOTER_ID)) {
                Optional<PortLoanKycDetailsTemp> optionalPortLoanKycDetailsTemp = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(delLoansRequest.getDocAttachmentNo(), KycDocType.VOTER_ID);
                if (optionalPortLoanKycDetailsTemp.isEmpty())
                    throw new InvalidException(ERROR_LOAN_KYC_DOCUMENT_IS_NOT_PRESENT);
                portLoanDetailsInfo.setVotersIdNumber(optionalPortLoanKycDetailsTemp.get().getDocumentNumber().trim());
            }

        }

        portLoanDetailsInfo.setAmountDisbursedToLoanAccount(delLoansRequest.getEmiCalculatorRequest().getAmountDisbursed());
        portLoanDetailsInfo.setPortLoanDetailsId(portLoanDetails.getId());
        portLoanDetailsInfo.setAddressKycDocument(delLoansRequest.getAddressLine2().trim());
        portLoanDetailsInfo.setBorrowersName(delLoansRequest.getBorrowerName().trim());
        portLoanDetailsInfo.setBureauReportingByOriginalLender(BureauReporting.OPEN.name());
        portLoanDetailsInfo.setCurrentPhoneNumber(delLoansRequest.getPrimaryContact().trim());
        portLoanDetailsInfo.setCurrentPostalAddress(delLoansRequest.getAddressLine1().trim());
        if (Boolean.FALSE.equals(validateDateOfBirth(delLoansRequest.getDateOfBirth())))
            throw new InvalidException(ERROR_INVALID_AGE_LIMIT);
        portLoanDetailsInfo.setDateOfBirth(CommonUtils.getDate(delLoansRequest.getDateOfBirth()));
        portLoanDetailsInfo.setDpd(ZERO);
        portLoanDetailsInfo.setEmailId(delLoansRequest.getEmailAddress().trim());
        portLoanDetailsInfo.setLoanSanctionDate(CommonUtils.getDate(LocalDate.now()));
        portLoanDetailsInfo.setNoOfPayments(ZERO);
        portLoanDetailsInfo.setNocSent(Boolean.FALSE);
        portLoanDetailsInfo.setNoOfPaymentsDone(ZERO);
        portLoanDetailsInfo.setPenalInterestValue(BigDecimal.valueOf(0));
        portLoanDetailsInfo.setRestructured(NO);
        portLoanDetailsInfo.setAmount(BigDecimal.valueOf(0));
        portLoanDetailsInfo.setIfRestructuredOriginalLoanDetails(NA);
        portLoanDetailsInfo.setLoanDocument("No");
        portLoanDetailsInfo.setLoanDocumentMail("No");
        portLoanDetailsInfo.setOtherNumber(delLoansRequest.getLandLine() == null ? null : delLoansRequest.getLandLine());
        portLoanDetailsInfo.setPortfolioName(portLoanDetails.getPortfolioName());
        portLoanDetailsInfo.setPortfolioNumber(portLoanDetails.getPortfolioNumber().trim());
        portLoanDetailsInfo.setPurposeOfLoan(delLoansRequest.getFamilyHouseHoldIncome().getName());
        portLoanDetailsInfo.setCity(delLoansRequest.getCity().trim());
        portLoanDetailsInfo.setState(delLoansRequest.getState().trim());
        portLoanDetailsInfo.setZipcode2(Long.valueOf(delLoansRequest.getZipcode()));
        portLoanDetailsInfo.setCountry(delLoansRequest.getCountry().trim());
        portLoanDetailsInfo.setReason(delLoansRequest.getReason().trim());
        portLoanDetailsInfo.setComments(delLoansRequest.getComments() == null ? null : delLoansRequest.getComments().trim());
        portLoanDetailsInfo.setModeOfPayment(delLoansRequest.getEmiCalculatorRequest().getModeOfPayment().toString());
        portLoanDetailsInfo.setLoanInterest(delLoansRequest.getEmiCalculatorRequest().getInterestRate());
        portLoanDetailsInfo.setLoanTenure(delLoansRequest.getEmiCalculatorRequest().getLoanTenure());
        portLoanDetailsInfo.setAnyLegalAction(delLoansRequest.getAnyLegalAction() == Boolean.TRUE ? YES : NO);
        portLoanDetailsInfo.setOwnershipIndicator(Long.toString(1));
        setPortLoanEscalation(portLoanDetails, portLoanDetailsInfo.getAnyLegalAction(), userId);
        return portLoanDetailsInfo;
    }

    protected List<PortLoanKycDetails> setPortLoanKycDetails(String docAttachmentNo, List<KycDocType> kycDocTypes, PortLoanDetails portLoanDetails) {
        logger.info("DelLoanServiceUtils - Inside setPortLoanKycDetails method");

        List<PortLoanKycDetailsTemp> portLoanKycDetailsTempList = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocTypeIn(docAttachmentNo, kycDocTypes);
        List<PortLoanKycDetails> portLoanKycDetailsList = portLoanKycDetailsTempList.stream().map(portLoanKycDetailsTemp -> {
            String targetDirectory = documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId();

            PortLoanKycDetails kycDetails = new PortLoanKycDetails(portLoanKycDetailsTemp.getNameAsPerDocument(), portLoanKycDetailsTemp.getDocumentNumber(), portLoanKycDetailsTemp.getDocumentName()
                    , portLoanKycDetailsTemp.getKycDocType(), portLoanKycDetailsTemp.getDocPath(), portLoanKycDetailsTemp.getVidNumber(), portLoanKycDetailsTemp.getValidTill(), portLoanKycDetailsTemp.getDocAttachmentNo());
            Path targetPath = Path.of(targetDirectory);
            String[] parts = kycDetails.getDocPath().split("/");
            String fileName = parts[parts.length - 1];
            Path targetFile = targetPath.resolve(fileName);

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
            try {
                Files.move(Path.of(portLoanKycDetailsTemp.getDocPath()), targetFile, StandardCopyOption.REPLACE_EXISTING);
                kycDetails.setDocPath(targetDirectory + "/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
            }

            kycDetails.setDelLoanId(portLoanDetails.getDelLoanId());
            return kycDetails;

        }).collect(Collectors.toList());
        List<PortLoanKycDetails> savedPortLoanKycDetailsList = portLoanKycDetailsRepository.saveAll(portLoanKycDetailsList);
        portLoanKycDetailsTempRepository.updateFlag(docAttachmentNo);
        return savedPortLoanKycDetailsList;
    }

    protected void setAmountOutStandingOnDate(PortLoanDetails portLoanDetails, ModeOfPayment modeOfPayment, EmiCalculatorResponse emiCalculatorResponse) {
        logger.info("DelLoanServiceUtils - Inside setAmountOutStandingOnDate method");
        if (modeOfPayment.equals(ModeOfPayment.Lumpsum)) {
            portLoanDetails.setAmountOutstandingOnDate(emiCalculatorResponse.getLumpsumCalculatorResponse().getTotalAmount());
        } else if (modeOfPayment.equals(ModeOfPayment.Installment) || modeOfPayment.equals(ModeOfPayment.EMI) || modeOfPayment.equals(ModeOfPayment.Customized)) {
            portLoanDetails.setAmountOutstandingOnDate(emiCalculatorResponse.getTotalPrincipalAmount().add(emiCalculatorResponse.getTotalInterestedCollected()));
        } else
            throw new InvalidException(INVALID_MODE_OF_PAYMENT);
    }

    protected void setLoanTenureAndInterestValue(PortLoanDetailsInfo portLoanDetailsInfo, EmiCalculatorResponse emiCalculatorResponse, DelLoansRequest delLoansRequest) {
        logger.info("DelLoanServiceUtils - Inside setLoanTenureAndInterestValue method");
        ModeOfPayment modeOfPayment = delLoansRequest.getEmiCalculatorRequest().getModeOfPayment();
        if (modeOfPayment.equals(ModeOfPayment.Lumpsum)) {
            portLoanDetailsInfo.setInterestValue(emiCalculatorResponse.getLumpsumCalculatorResponse().getInterest());
            portLoanDetailsInfo.setLoanTenure(emiCalculatorResponse.getLumpsumCalculatorResponse().getNoOfDays());
        } else if (modeOfPayment.equals(ModeOfPayment.Installment) || modeOfPayment.equals(ModeOfPayment.EMI) || modeOfPayment.equals(ModeOfPayment.Customized)) {
            portLoanDetailsInfo.setInterestValue(emiCalculatorResponse.getTotalInterestedCollected());

            if (modeOfPayment.equals(ModeOfPayment.Installment) || modeOfPayment.equals(ModeOfPayment.EMI))
                portLoanDetailsInfo.setLoanTenure(delLoansRequest.getEmiCalculatorRequest().getLoanTenure());

            if (modeOfPayment.equals(ModeOfPayment.Customized)) {
                List<CustomizedSettlementRequest> customizedSettlementRequestList = delLoansRequest.getEmiCalculatorRequest().getCustomizedCalculatorRequestList();
                Long loanTenure = customizedSettlementRequestList.stream()
                        .mapToLong(request -> ChronoUnit.DAYS.between(request.getInstallmentDate(), customizedSettlementRequestList.get(customizedSettlementRequestList.size() - 1).getInstallmentDate()))
                        .findFirst()
                        .orElse(0);
                portLoanDetailsInfo.setLoanTenure(loanTenure);
            }
        } else
            throw new InvalidException(INVALID_MODE_OF_PAYMENT);
    }

    protected void setPortLoanEscalation(PortLoanDetails portLoanDetails, String anyLegalAction, Long userId) {
        logger.info("DelLoanServiceUtils - Inside setPortLoanEscalation method");
        PortLoanEscalation portLoanEscalation = new PortLoanEscalation();
        portLoanEscalation.setDelLoanId(portLoanDetails.getDelLoanId());
        portLoanEscalation.setPortfolioDetailsId(portLoanDetails.getPortfolioDetailsId());
        portLoanEscalation.setPortfolioName(portLoanDetails.getPortfolioName());
        portLoanEscalation.setPortfolioNumber(portLoanDetails.getPortfolioNumber());
        if (anyLegalAction.equals(YES)) {
            portLoanEscalation.setEscalation(ESCALATION_ONE);
            portLoanEscalation.setEscalatedBy(userId);
            portLoanEscalation.setEscalatedDate(new Date());
        }
        portLoanEscalationRepository.save(portLoanEscalation);
    }

    protected Boolean validateDateOfBirth(LocalDate dateOfBirth) {
        logger.info("DelLoanServiceUtils - Inside validateDateOfBirth method");
        long minimumAge = 18L;
        LocalDate todayDate = LocalDate.now();
        long yearsBetween = ChronoUnit.YEARS.between(dateOfBirth,todayDate);
        if (yearsBetween >= minimumAge)
            return Boolean.TRUE;
        else
            return Boolean.FALSE;
    }

    protected void setLoanSettlementDetails(PortLoanDetails portLoanDetails,PortLoanDetailsInfo portLoanDetailsInfo,EmiCalculatorRequest emiCalculatorRequest) throws IOException, MessagingException {
        logger.info("DelLoanServiceUtils - Inside setLoanSettlementDetails method");

        LoanSettlement loanSettlement = new LoanSettlement();

        loanSettlement.setDelUniqueId(portLoanDetails.getDelLoanId());
        loanSettlement.setSettlementStatus(SettlementStatus.PENDING);
        loanSettlement.setModeOfPayment(emiCalculatorRequest.getModeOfPayment());
        loanSettlement.setSettlementAmountAgreed(portLoanDetails.getAmountOutstandingOnDate());
        loanSettlement.setInterestRate(portLoanDetailsInfo.getLoanInterest());
        loanSettlement.setWaiverAmount(BigDecimal.valueOf(0));
        loanSettlement.setIsDelLoan(Boolean.TRUE);

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Lumpsum)){
            loanSettlement.setPaymentDate(CommonUtils.getDate(emiCalculatorRequest.getDate()));
            loanSettlementRepository.save(loanSettlement);
        }

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment) || loanSettlement.getModeOfPayment().equals(ModeOfPayment.EMI)) {
            loanSettlement.setInstallmentType(InstallmentType.MONTHLY);
            loanSettlement.setNoOfInstallment(emiCalculatorRequest.getLoanTenure());
            loanSettlement.setInstallmentStartDate(CommonUtils.getDate(emiCalculatorRequest.getDate()));
            loanSettlement.setInstallmentEndDate(CommonUtils.getDate(emiCalculatorRequest.getDate().plusMonths(emiCalculatorRequest.getLoanTenure())));
            loanSettlementRepository.save(loanSettlement);
        }

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Customized)) {
            List<CustomizedSettlementRequest> customizedSettlementRequestList = emiCalculatorRequest.getCustomizedCalculatorRequestList();
            loanSettlement.setSettlementStartPeriod(CommonUtils.getDate(customizedSettlementRequestList.stream().findFirst().get().getInstallmentDate()));
            loanSettlement.setSettlementEndPeriod(CommonUtils.getDate(customizedSettlementRequestList.get(customizedSettlementRequestList.size() - 1).getInstallmentDate()));

            CustomizedSettlement customizedSettlement = new CustomizedSettlement();
            taskRequestServiceUtils.setCustomizedSettlement(customizedSettlement, customizedSettlementRequestList);

            loanSettlementRepository.save(loanSettlement);
            customizedSettlement.setLoanSettlementId(loanSettlement.getId());
            customizedSettlementRepository.save(customizedSettlement);
        }

        String settlementOfferDocumentPath = documentPath.getLoanDocs();
        if (!Files.exists(Paths.get(settlementOfferDocumentPath)))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        taskRequestServiceUtils.updateSettlementOfferHtmlContent(loanSettlement,portLoanDetails,portLoanDetailsInfo,settlementOfferDocumentPath);
        taskRequestServiceUtils.sendSettlementOfferOnEmail(portLoanDetailsInfo,loanSettlement.getDelUniqueId());
        taskRequestServiceUtils.savePaymentScheduleDetails(loanSettlement);
    }

    protected List<SettlementDetails> getScheduleForDelLoans(LoanSettlement loanSettlement) {
        logger.info("DelLoanServiceUtils - Inside getScheduleForDelLoans method");

        List<SettlementDetails> settlementDetailsList = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SETTLEMENT_OFFER_GENERATE_DATE_FORMAT);

        EmiCalculatorRequest emiCalculatorRequest = new EmiCalculatorRequest();

        emiCalculatorRequest.setModeOfPayment(loanSettlement.getModeOfPayment());
        emiCalculatorRequest.setAmountDisbursed(loanSettlement.getSettlementAmountAgreed());
        emiCalculatorRequest.setInterestRate(loanSettlement.getInterestRate());
        emiCalculatorRequest.setDate(CommonUtils.getLocalDate(loanSettlement.getInstallmentStartDate()));
        emiCalculatorRequest.setLoanTenure(loanSettlement.getNoOfInstallment());

        List<InstallmentCalculatorResponse> installmentCalculatorResponseList = new ArrayList<>();

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment))
            installmentCalculatorResponseList= calculateInstallmentSchedules(emiCalculatorRequest);

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.EMI))
            installmentCalculatorResponseList= calculateEmiSchedules(emiCalculatorRequest);

        long i = 1;
        for (InstallmentCalculatorResponse installmentCalculatorResponse : installmentCalculatorResponseList) {
            settlementDetailsList.add(new SettlementDetails(i, installmentCalculatorResponse.getEmiAmount(), installmentCalculatorResponse.getPaymentDate().format(formatter)));
            i++;
        }

        return settlementDetailsList;
    }

}