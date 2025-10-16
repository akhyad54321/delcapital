package com.del.app.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotEmpty;

@Data
@Validated
@ConfigurationProperties("delcapital.document-path")
@Component
public class DocumentPath {
    @NotEmpty
    private String basePath;
    @NotEmpty
    private String myTaskDocs;
    @NotEmpty
    private String requestQueuesDocs;
    @NotEmpty
    private String loanDocs;
    @NotEmpty
    private String portfolioUploadDocs;
    @NotEmpty
    private String paymentGatewayUploadDocs;
    @NotEmpty
    private String paymentOriginalLenderUploadDocs;
    @NotEmpty
    private String accountStatementUploadDocs;
    @NotEmpty
    private String menuIcon;
    @NotEmpty
    private String fileLinkUploadDocs;
    @NotEmpty
    private String cibilDocs;


    @PostConstruct
    public void setBasePath(){
        myTaskDocs = getBasePath().concat(getMyTaskDocs());
        requestQueuesDocs = getBasePath().concat(getRequestQueuesDocs());
        loanDocs= getBasePath().concat(getLoanDocs());
        portfolioUploadDocs = getBasePath().concat(getPortfolioUploadDocs());
        paymentGatewayUploadDocs = getBasePath().concat(getPaymentGatewayUploadDocs());
        paymentOriginalLenderUploadDocs = getBasePath().concat(getPaymentOriginalLenderUploadDocs());
        accountStatementUploadDocs = getBasePath().concat(getAccountStatementUploadDocs());
        fileLinkUploadDocs = getBasePath().concat(getFileLinkUploadDocs());
    }
}
