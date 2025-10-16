package com.del.app.queue;

import com.del.app.cache.PortfolioWiseAmountStatsCache;
import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.ActivityTracker;
import com.del.app.repository.ActivityTrackerRepository;
import com.del.app.request.NotificationRequest;
import com.del.app.service.serviceImpl.utils.*;
import com.del.app.service.serviceImpl.utils.async.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
public class JMSListener {

    private static final Logger logger = LoggerFactory.getLogger(JMSListener.class);
    @Autowired
    ActivityTrackerRepository trackerRepository;
    @Autowired
    PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;
    @Autowired
    PaymentDirectTransferServiceUtils paymentDirectTransferServiceUtils;
    @Autowired
    PaymentOriginalLenderSettlementUtils paymentOriginalLenderSettlementUtils;
    @Autowired
    PaymentGatewayServiceUtils paymentGatewayServiceUtils;
    @Autowired
    PaymentAccountStatementServiceUtils paymentAccountStatementServiceUtils;
    @Autowired
    UserNotificationServiceUtils userNotificationServiceUtils;
    @Autowired
    ReportsServiceUtils reportsServiceUtils;

    @JmsListener(destination = "${delcapital.queue.tracker-queue}")
    public void addActivityTracker(@Payload ActivityTrackerDTO activityTrackerDTO) {
        logger.info("JMSListener - Inside addActivityTracker method");
        ActivityTracker activityTracker = new ActivityTracker(activityTrackerDTO);
        trackerRepository.save(activityTracker);
    }

    @JmsListener(destination = "${delcapital.queue.notification-queue}")
    public void addNotification(@Payload NotificationRequest notificationRequest) {
        logger.info("JMSListener - Inside addNotification method");
        userNotificationServiceUtils.addNotification(notificationRequest);

    }

    @JmsListener(destination = "${delcapital.queue.upload-new-portfolio-queue}")
    public void uploadNewPortfolio(@Payload SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        logger.info("JMSListener - Inside uploadNewPortfolio method");
        portfolioUploadAsyncUtils.portfolioUploadAsyncNew(sendPortfolioDataInQueue.getPortfolioDetailsId(), sendPortfolioDataInQueue.getDelUniqueIdPrefix(),
                sendPortfolioDataInQueue.getPortJobDetailsId(), sendPortfolioDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.save-new-portfolio-queue}")
    public void saveNewPortfolio(@Payload SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        logger.info("JMSListener - Inside saveNewPortfolio method");
        portfolioUploadAsyncUtils.savePortfolioUploadAsyncNew(sendPortfolioDataInQueue.getPortfolioDetailsId(), sendPortfolioDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-existing-portfolio-queue}")
    public void uploadExistingPortfolio(@Payload SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        logger.info("JMSListener - Inside uploadExistingPortfolio method");
        portfolioUploadAsyncUtils.existingPortfolioUploadAsyncNew(sendPortfolioDataInQueue.getPortfolioDetailsId(), sendPortfolioDataInQueue.getPortJobDetailsId(),
                sendPortfolioDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-additional-portfolio-queue}")
    public void uploadAdditionalPortfolio(@Payload SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        logger.info("JMSListener - Inside uploadAdditionalPortfolio method");
        portfolioUploadAsyncUtils.additionalPortfolioUploadAsync(sendPortfolioDataInQueue.getPortfolioDetailsId(), sendPortfolioDataInQueue.getPortJobDetailsId(),
                sendPortfolioDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-payment-direct-transfer-record-queue}")
    public void addPaymentDirectTransferRecord(@Payload SendPaymentDataInQueue sendPaymentDataInQueue) {
        logger.info("JMSListener - Inside addPaymentDirectTransferRecord method");
        paymentDirectTransferServiceUtils.uploadDirectTransfer(sendPaymentDataInQueue.getPaymentDetailsId(), sendPaymentDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-original-lender-settlement-record-queue}")
    public void addPaymentOriginalLenderSettlementRecord(@Payload SendPaymentDataInQueue sendPaymentDataInQueue) {
        logger.info("JMSListener - Inside addPaymentOriginalLenderSettlementRecord method");
        paymentOriginalLenderSettlementUtils.uploadPaymentOriginalLenderSettlement(sendPaymentDataInQueue.getPaymentDetailsId(), sendPaymentDataInQueue.getOriginalLender() , sendPaymentDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-payment-gateway-record-queue}")
    public void addPaymentGatewayRecord(@Payload SendPaymentDataInQueue sendPaymentDataInQueue) {
        logger.info("JMSListener - Inside addPaymentGatewayRecord method");
        paymentGatewayServiceUtils.uploadPaymentGateway(sendPaymentDataInQueue.getPaymentDetailsId(), sendPaymentDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-account-statement-record-queue}")
    public void addAccountStatementRecord(@Payload SendPaymentDataInQueue sendPaymentDataInQueue) {
        logger.info("JMSListener - Inside addAccountStatementRecord method");
        paymentAccountStatementServiceUtils.uploadAccountStatement(sendPaymentDataInQueue.getPaymentDetailsId(), sendPaymentDataInQueue.getTokenResponse());
    }

    @JmsListener(destination = "${delcapital.queue.upload-cibil-report-record-queue}")
    public void addCibilReportRecord(@Payload SendCibilReportDataInQueue sendCibilReportDataInQueue) {
        logger.info("JMSListener - Inside addCibilReportRecord method");
        reportsServiceUtils.saveCreditBureauReport(sendCibilReportDataInQueue.getDelUniqueId(), sendCibilReportDataInQueue.getBatchNo(),sendCibilReportDataInQueue.getDpd());
    }

    @JmsListener(destination = "${delcapital.queue.upload-file-links-queue}")
    public void portLoanDocUpload(@Payload SendFileLinkUploadDataInQueue sendFileLinkUploadDataInQueue){
        logger.info("JMSListener - Inside portLoanDocUpload method");
        portfolioUploadAsyncUtils.portLoanDocUpload(sendFileLinkUploadDataInQueue.getPortfolioDetailsId(),sendFileLinkUploadDataInQueue.getPortJobDetailsId() ,sendFileLinkUploadDataInQueue.getTokenResponse(),sendFileLinkUploadDataInQueue.getPortfolioName());
    }

    @JmsListener(destination = "${delcapital.queue.assign-all-port-loans-queue}")
    public void assignAllPortLoans(@Payload AssignAllPortLoansInQueue assignAllPortLoansInQueue){
        logger.info("JMSListener - Inside assignAllPortLoans method");
        portfolioUploadAsyncUtils.assignAllPortLoansAsync(assignAllPortLoansInQueue.getAssignPortLoanToUserRequest(), assignAllPortLoansInQueue.getPortLoanDetailsIdList(), assignAllPortLoansInQueue.getRequestUserId(),
                assignAllPortLoansInQueue.getTokenUserId(), assignAllPortLoansInQueue.getTokenResponse(), assignAllPortLoansInQueue.getPortLoanAssigneeJobDetailsId());
    }

    @JmsListener(destination = "${delcapital.queue.update-portfolio-cache}")
    public void updatePortfolioCache(@Payload UpdatePortfolioCacheInQueue updatePortfolioCacheInQueue) {
        logger.info("JMSListener - Inside updatePortfolioCache method");
        PortfolioWiseAmountStatsCache.setUpdatedAmountStatistics(updatePortfolioCacheInQueue.getPortfolioName());
    }
}
