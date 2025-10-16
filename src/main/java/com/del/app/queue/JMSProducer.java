package com.del.app.queue;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.request.NotificationRequest;
import com.del.app.service.serviceImpl.utils.async.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class JMSProducer {

    private static final Logger logger = LoggerFactory.getLogger(JMSProducer.class);

    @Autowired
    JmsTemplate jmsTemplate;

    @Value("${delcapital.queue.tracker-queue}")
    private String activityTrackerQueue;

    @Value("${delcapital.queue.upload-new-portfolio-queue}")
    private String uploadNewPortfolioQueue;

    @Value("${delcapital.queue.save-new-portfolio-queue}")
    private String saveNewPortfolioQueue;

    @Value("${delcapital.queue.upload-existing-portfolio-queue}")
    private String uploadExistingPortfolioQueue;

    @Value("${delcapital.queue.upload-additional-portfolio-queue}")
    private String uploadAdditionalPortfolioQueue;

    @Value("${delcapital.queue.upload-payment-direct-transfer-record-queue}")
    private String uploadPaymentDirectTransferRecordQueue;

    @Value("${delcapital.queue.upload-original-lender-settlement-record-queue}")
    private String uploadOriginalLenderSettlementRecordQueue;

    @Value("${delcapital.queue.upload-payment-gateway-record-queue}")
    private String uploadPaymentGatewayRecordQueue;

    @Value("${delcapital.queue.upload-account-statement-record-queue}")
    private String uploadAccountStatementRecordQueue;

    @Value("${delcapital.queue.notification-queue}")
    private String notificationQueue;

    @Value("${delcapital.queue.upload-cibil-report-record-queue}")
    private String uploadCibilReportRecordQueue;

    @Value("${delcapital.queue.upload-file-links-queue}")
    private String uploadFileLinkRecordQueue;

    @Value("${delcapital.queue.assign-all-port-loans-queue}")
    private String assignAllPortLoansQueue;

    @Value("${delcapital.queue.update-portfolio-cache}")
    private String updatePortfolioCache;


    public void addActivityTracker(ActivityTrackerDTO activityTrackerDTO) {
        try {
            logger.info("JMSProducer - Inside addActivityTracker method");
            jmsTemplate.convertAndSend(activityTrackerQueue, activityTrackerDTO);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void addNotification(NotificationRequest notificationRequest) {
        try {
            logger.info("JMSProducer - Inside addNotification method");
            jmsTemplate.convertAndSend(notificationQueue, notificationRequest);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void uploadNewPortfolio(SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadNewPortfolio method");
            jmsTemplate.convertAndSend(uploadNewPortfolioQueue, sendPortfolioDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void saveNewPortfolio(SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        try {
            logger.info("JMSProducer - Inside saveNewPortfolio method");
            jmsTemplate.convertAndSend(saveNewPortfolioQueue, sendPortfolioDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadExistingPortfolio(SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadExistingPortfolio method");
            jmsTemplate.convertAndSend(uploadExistingPortfolioQueue, sendPortfolioDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadAdditionalPortfolio(SendPortfolioDataInQueue sendPortfolioDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadAdditionalPortfolio method");
            jmsTemplate.convertAndSend(uploadAdditionalPortfolioQueue, sendPortfolioDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void uploadPaymentDirectTransferRecord(SendPaymentDataInQueue sendPaymentDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadPaymentDirectTransferRecord method");
            jmsTemplate.convertAndSend(uploadPaymentDirectTransferRecordQueue, sendPaymentDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadOriginalLenderSettlementRecord(SendPaymentDataInQueue sendPaymentDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadOriginalLenderSettlementRecord method");
            jmsTemplate.convertAndSend(uploadOriginalLenderSettlementRecordQueue, sendPaymentDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadPaymentGatewayRecord(SendPaymentDataInQueue sendPaymentDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadPaymentGatewayRecord method");
            jmsTemplate.convertAndSend(uploadPaymentGatewayRecordQueue, sendPaymentDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadAccountStatementRecord(SendPaymentDataInQueue sendPaymentDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadAccountStatementRecord method");
            jmsTemplate.convertAndSend(uploadAccountStatementRecordQueue, sendPaymentDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
    public void uploadCibilReportRecord(SendCibilReportDataInQueue sendCibilReportDataInQueue) {
        try {
            logger.info("JMSProducer - Inside uploadCibilReportRecord method");
            jmsTemplate.convertAndSend(uploadCibilReportRecordQueue, sendCibilReportDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void uploadFileLink(SendFileLinkUploadDataInQueue sendFileLinkUploadDataInQueue){
        try {
            logger.info("JMSProducer - Inside uploadFileLink method");
            jmsTemplate.convertAndSend(uploadFileLinkRecordQueue, sendFileLinkUploadDataInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void assignAllPortLoans(AssignAllPortLoansInQueue assignAllPortLoansInQueue){
        try {
            logger.info("JMSProducer - Inside assignAllPortLoans method");
            jmsTemplate.convertAndSend(assignAllPortLoansQueue, assignAllPortLoansInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }

    public void updatePortfolioCache(UpdatePortfolioCacheInQueue updatePortfolioCacheInQueue){
        try {
            logger.info("JMSProducer - Inside updatePortfolioCache method");
            jmsTemplate.convertAndSend(updatePortfolioCache, updatePortfolioCacheInQueue);
        } catch (Exception e) {
            logger.error("Received Exception during send Message: ", e);
        }
    }
}
