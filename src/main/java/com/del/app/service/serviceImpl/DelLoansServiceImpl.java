package com.del.app.service.serviceImpl;

import com.del.app.dto.PortLoanKycDetailsTempDTO;
import com.del.app.entity.*;
import com.del.app.enums.KycDocType;
import com.del.app.enums.ModeOfPayment;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DelLoansProperties;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.IDelLoansService;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.utils.DelLoanServiceUtils;
import com.del.app.service.servicemapper.ILoanSettlementMapper;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.utils.ConstantsUtils.DELCAPITAL_DEFAULT;

@Service
public class DelLoansServiceImpl extends DelLoanServiceUtils implements IDelLoansService {

    private static final Logger logger = LogManager.getLogger(DelLoansServiceImpl.class);

    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;

    @Autowired
    private PortLoanKycDetailsTempRepository portLoanKycDetailsTempRepository;

    @Autowired
    private PortfolioDetailsRepository portfolioDetailsRepository;

    @Autowired
    private DelLoansProperties delLoansProperties;

    @Autowired
    private LoanSettlementRepository loanSettlementRepository;

    @Autowired
    private ITaskRequestService taskRequestService;

    @Override
    public EmiCalculatorResponse calculateEmi(EmiCalculatorRequest emiCalculatorRequest,LocalDate startDate,Boolean forView) {
        logger.info("DelLoansServiceImpl - Inside calculateEmi method");

        if (emiCalculatorRequest.getModeOfPayment().equals(ModeOfPayment.Lumpsum))
            return new EmiCalculatorResponse(calculateLumpsumAmount(emiCalculatorRequest,startDate,forView));

        else if (emiCalculatorRequest.getModeOfPayment().equals(ModeOfPayment.Installment)) {

            List<InstallmentCalculatorResponse> installmentCalculatorResponseList = calculateInstallmentSchedules(emiCalculatorRequest);

            EmiCalculatorResponse emiCalculatorResponse = getTotalPrincipalAmountAndInterestAmount(installmentCalculatorResponseList);
            emiCalculatorResponse.setInstallmentCalculatorResponseList(installmentCalculatorResponseList);

            return emiCalculatorResponse;
        } else if (emiCalculatorRequest.getModeOfPayment().equals(ModeOfPayment.EMI)) {

            List<InstallmentCalculatorResponse> installmentCalculatorResponseList = calculateEmiSchedules(emiCalculatorRequest);

            EmiCalculatorResponse emiCalculatorResponse = getTotalPrincipalAmountAndInterestAmount(installmentCalculatorResponseList);
            emiCalculatorResponse.setInstallmentCalculatorResponseList(installmentCalculatorResponseList);

            return emiCalculatorResponse;
        } else if (emiCalculatorRequest.getModeOfPayment().equals(ModeOfPayment.Customized)) {
            EmiCalculatorResponse emiCalculatorResponse = new EmiCalculatorResponse();
            List<CustomizedCalculatorResponse> customizedCalculatorResponseList = calculateCustomizedSchedules(emiCalculatorRequest,startDate,forView);
            BigDecimal totalPrincipalAmount = new BigDecimal(0);
            BigDecimal totalInterestedCollected = new BigDecimal(0);

            totalPrincipalAmount = totalPrincipalAmount.add(customizedCalculatorResponseList.stream()
                    .map(CustomizedCalculatorResponse::getPrincipalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

            totalInterestedCollected = totalInterestedCollected.add(customizedCalculatorResponseList.stream()
                    .map(CustomizedCalculatorResponse::getInterestAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

            emiCalculatorResponse.setCustomizedCalculatorResponseList(customizedCalculatorResponseList);
            emiCalculatorResponse.setTotalPrincipalAmount(totalPrincipalAmount);
            emiCalculatorResponse.setTotalInterestedCollected(totalInterestedCollected);
            return emiCalculatorResponse;
        } else
            throw new InvalidException(INVALID_MODE_OF_PAYMENT);
    }

    @Override
    public String addNewLoan(DelLoansRequest delLoansRequest, TokenResponse tokenResponse) throws MessagingException, IOException {
        logger.info("DelLoansServiceImpl - Inside addNewLoan method");

        EmiCalculatorResponse emiCalculatorResponse = calculateEmi(delLoansRequest.getEmiCalculatorRequest(),null,Boolean.FALSE);

        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findByPortfolioNameAndPortfolioNumberAndVersion(delLoansProperties.getOriginalLender(), DELCAPITAL_DEFAULT, BigDecimal.valueOf(1));

        PortLoanDetails portLoanDetails = setPortLoanDetails(delLoansRequest, tokenResponse);

        setAmountOutStandingOnDate(portLoanDetails, delLoansRequest.getEmiCalculatorRequest().getModeOfPayment(), emiCalculatorResponse);
        portLoanDetails.setPortfolioDetailsId(portfolioDetails.getId());
        portLoanDetails.setPortfolioVersion(portfolioDetails.getVersion());
        portLoanDetailsRepository.save(portLoanDetails);

        setPortLoanKycDetails(delLoansRequest.getDocAttachmentNo(), delLoansRequest.getKycDocTypes(), portLoanDetails);

        PortLoanDetailsInfo portLoanDetailsInfo = setPortLoanDetailsInfo(delLoansRequest, portLoanDetails,tokenResponse.getUserId());

        setLoanTenureAndInterestValue(portLoanDetailsInfo, emiCalculatorResponse, delLoansRequest);

        portLoanDetailsInfo.setPortfolioDetailsId(portfolioDetails.getId());
        portLoanDetailsInfo.setPortfolioVersion(portfolioDetails.getVersion());
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);

        Long totalAccounts = portLoanDetailsRepository.countByPortfolioNameAndPortfolioNumber(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber());
        portfolioDetails.setNoOfSuccessAccounts(totalAccounts);
        portfolioDetails.setTotalAccounts(totalAccounts);
        portfolioDetailsRepository.save(portfolioDetails);

        setLoanSettlementDetails(portLoanDetails,portLoanDetailsInfo,delLoansRequest.getEmiCalculatorRequest());

        return portLoanDetails.getDelLoanId();
    }


    //TODO : Aditya & Yusuf need to change table structure
    @Override
    public void updateBankAccountDetails(UpdateBankAccountDetailsRequest updateBankAccountDetailsRequest, String delLoanId) {
        logger.info("DelLoansServiceImpl - Inside updateBankAccountDetails method");
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (optionalPortLoanDetails.isEmpty()) {
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        }
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
        PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

        if (updateBankAccountDetailsRequest.getBankAccountNumber() != null)
            portLoanDetailsInfo.setBankAccountNumber(updateBankAccountDetailsRequest.getBankAccountNumber());
        if (updateBankAccountDetailsRequest.getBankIfsc() != null)
            portLoanDetailsInfo.setBankIfsc(updateBankAccountDetailsRequest.getBankIfsc());
        if (updateBankAccountDetailsRequest.getBranchAddress() != null)
            portLoanDetailsInfo.setBranchAddress(updateBankAccountDetailsRequest.getBranchAddress());
        if (updateBankAccountDetailsRequest.getAmountDisbursedToLoanAccount() != null)
            portLoanDetailsInfo.setAmountDisbursedToLoanAccount(updateBankAccountDetailsRequest.getAmountDisbursedToLoanAccount());
        if (updateBankAccountDetailsRequest.getUtrNumberForPayment() != null)
            portLoanDetailsInfo.setUtrNumberForPayment(updateBankAccountDetailsRequest.getUtrNumberForPayment());
        if (updateBankAccountDetailsRequest.getDateOfLoanDisbursal() != null)
            portLoanDetails.setDateOfLoanDisbursal(updateBankAccountDetailsRequest.getDateOfLoanDisbursal());
        if (updateBankAccountDetailsRequest.getBankAccountDetailsOfLoan() != null)
            portLoanDetailsInfo.setBankAccountDetailsOfLoan(updateBankAccountDetailsRequest.getBankAccountDetailsOfLoan());
        if (updateBankAccountDetailsRequest.getLoanSanctionDate() != null)
            portLoanDetailsInfo.setLoanSanctionDate(updateBankAccountDetailsRequest.getLoanSanctionDate());
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        portLoanDetailsRepository.save(portLoanDetails);
    }

    @Override
    public String uploadKycDocument(UploadKycDocRequest uploadKycDocRequest) {
        logger.info("DelLoansServiceImpl - Inside uploadDocument method");
        return uploadDocument(uploadKycDocRequest);
    }

    @Override
    public List<PortLoanKycDetailsTempDTO> getPortLoanKycDetailsTempByDocAttachmentNo(String docAttachmentNo) {
        logger.info("DelLoansServiceImpl - Inside getPortLoanKycDetailsTempByDocAttachmentNo method");
        List<PortLoanKycDetailsTemp> portLoanKycDetailsTempList = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDetailSaved(docAttachmentNo, Boolean.FALSE);
        return portLoanKycDetailsTempList.stream().map(PortLoanKycDetailsTemp::getPortLoanKycDetailsTempDTO).collect(Collectors.toList());
    }

    @Override
    public TemplateDownloadResponse viewUploadedKycDocument(String attachmentNo, KycDocType kycDocType) throws IOException {
        logger.info("DelLoansServiceImpl - Inside viewUploadedKycDocument method");
        Optional<PortLoanKycDetailsTemp> kycDocument = portLoanKycDetailsTempRepository.findByDocAttachmentNoAndKycDocType(attachmentNo, kycDocType);
        if (kycDocument.isEmpty())
            throw new NotFoundException(ERROR_ATTACHMENT_NOT_FOUND);
        if (!Files.exists(Paths.get(kycDocument.get().getDocPath())))
            throw new NotFoundException(ERROR_MISSING_FILE);
        byte[] fileByte = Files.readAllBytes(Paths.get(kycDocument.get().getDocPath()));
        String[] parts = kycDocument.get().getDocPath().split("/");
        String filename = parts[parts.length - 1];
        return new TemplateDownloadResponse(filename, fileByte);
    }

    @Override
    public EmiCalculatorResponse getPaymentSchedules(String delLoanId) {
        logger.info("DelLoansServiceImpl - Inside getPaymentSchedules method");

        LoanSettlement loanSettlement = loanSettlementRepository.findByDelUniqueId(delLoanId)
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND));

        EmiCalculatorRequest emiCalculatorRequest = new EmiCalculatorRequest();
        ILoanSettlementMapper loanSettlementMapper = portLoanDetailsRepository.findLoanSettlementByDelLoanId(delLoanId);

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Lumpsum)) {
            BigDecimal interestAmount;
            if (Boolean.TRUE.equals(loanSettlement.getIsDelLoan()))
                interestAmount = loanSettlementMapper.getInterestValue();
            else
                interestAmount = BigDecimal.ZERO;
            return new EmiCalculatorResponse(new LumpsumCalculatorResponse(CommonUtils.getLocalDate(loanSettlement.getPaymentDate()), loanSettlementMapper.getInitialLoanAmount(), Boolean.TRUE.equals(loanSettlement.getIsDelLoan()) ? loanSettlementMapper.getLoanTenure() : 0, interestAmount, loanSettlementMapper.getInitialLoanAmount().add(interestAmount)), ModeOfPayment.Lumpsum);

        } else if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment) || loanSettlement.getModeOfPayment().equals(ModeOfPayment.EMI)) {

            if (Boolean.TRUE.equals(loanSettlement.getIsDelLoan())) {

                emiCalculatorRequest.setModeOfPayment(loanSettlement.getModeOfPayment());
                emiCalculatorRequest.setAmountDisbursed(loanSettlementMapper.getInitialLoanAmount());
                emiCalculatorRequest.setInterestRate(loanSettlementMapper.getLoanInterest());
                emiCalculatorRequest.setDate(CommonUtils.getLocalDate(loanSettlement.getInstallmentStartDate()));
                emiCalculatorRequest.setLoanTenure(loanSettlementMapper.getLoanTenure());
                EmiCalculatorResponse emiCalculatorResponse = calculateEmi(emiCalculatorRequest, null, Boolean.TRUE);
                emiCalculatorResponse.setModeOfPayment(loanSettlement.getModeOfPayment());
                return emiCalculatorResponse;

            } else {

                List<SettlementDetails> settlementDetailsList = taskRequestService.getScheduleForLoanSettlement(loanSettlement);
                EmiCalculatorResponse emiCalculatorResponse = new EmiCalculatorResponse();

                emiCalculatorResponse.setInstallmentCalculatorResponseList(settlementDetailsList.stream().map(settlementDetails -> {
                    InstallmentCalculatorResponse installmentCalculatorResponse = new InstallmentCalculatorResponse();
                    installmentCalculatorResponse.setEmiAmount(settlementDetails.getInstallmentAmount());
                    installmentCalculatorResponse.setPaymentDate(LocalDate.parse(settlementDetails.getInstallmentDate()));
                    return installmentCalculatorResponse;
                }).collect(Collectors.toList()));
                emiCalculatorResponse.setModeOfPayment(loanSettlement.getModeOfPayment());
                return emiCalculatorResponse;

            }
        } else if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Customized)) {

            List<SettlementDetails> settlementDetailsList;
            settlementDetailsList = taskRequestService.getScheduleForLoanSettlement(loanSettlement);

            if (Boolean.TRUE.equals(loanSettlement.getIsDelLoan())) {
                emiCalculatorRequest.setModeOfPayment(loanSettlement.getModeOfPayment());
                emiCalculatorRequest.setAmountDisbursed(loanSettlementMapper.getInitialLoanAmount());
                emiCalculatorRequest.setInterestRate(loanSettlementMapper.getLoanInterest());
                emiCalculatorRequest.setDate(CommonUtils.getLocalDate(loanSettlement.getSettlementStartPeriod()));

                emiCalculatorRequest.setCustomizedCalculatorRequestList(settlementDetailsList.stream().map(settlementDetails -> {
                            CustomizedSettlementRequest customizedSettlementRequest = new CustomizedSettlementRequest();
                            customizedSettlementRequest.setInstallmentAmount(settlementDetails.getInstallmentAmount());
                            customizedSettlementRequest.setInstallmentDate(LocalDate.parse(settlementDetails.getInstallmentDate()));
                            return customizedSettlementRequest;
                        })
                        .collect(Collectors.toList()));
                EmiCalculatorResponse emiCalculatorResponse = calculateEmi(emiCalculatorRequest, CommonUtils.getLocalDate(loanSettlementMapper.getDateOfLoanDisbursal()), Boolean.TRUE);
                emiCalculatorResponse.setModeOfPayment(loanSettlement.getModeOfPayment());
                return emiCalculatorResponse;
            } else {
                EmiCalculatorResponse emiCalculatorResponse = new EmiCalculatorResponse();

                settlementDetailsList = taskRequestService.getScheduleForLoanSettlement(loanSettlement);
                emiCalculatorResponse.setCustomizedCalculatorResponseList(settlementDetailsList.stream().map(settlementDetails -> {
                    CustomizedCalculatorResponse customizedCalculatorResponse = new CustomizedCalculatorResponse();
                    customizedCalculatorResponse.setEmiAmount(settlementDetails.getInstallmentAmount());
                    customizedCalculatorResponse.setPaymentDate(LocalDate.parse(settlementDetails.getInstallmentDate()));
                    return customizedCalculatorResponse;
                }).collect(Collectors.toList()));
                emiCalculatorResponse.setModeOfPayment(loanSettlement.getModeOfPayment());
                return emiCalculatorResponse;
            }
        } else
            throw new InvalidException(INVALID_MODE_OF_PAYMENT);
    }
}
