package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.PortLoanDetails;
import com.del.app.entity.PortLoanDetailsInfo;
import com.del.app.request.FetchMyReportsRequest;
import com.del.app.response.TokenResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

import static com.del.app.constants.PaginationConstants.*;

public class ReportsSpecification {
    private static final Logger logger = LogManager.getLogger(ReportsSpecification.class);

    public static Specification<PortLoanDetails> fetchMyReports(List<Long> portLoanId, FetchMyReportsRequest fetchMyReportsRequest, TokenResponse tokenResponse){
        logger.info("ReportsSpecification - Inside fetchMyReports method");
        return (Root<PortLoanDetails> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Root<PortLoanDetailsInfo> portLoanDetailsInfoRoot = query.from(PortLoanDetailsInfo.class);
            predicates.add(cb.equal(root.get(ID), portLoanDetailsInfoRoot.get(PORT_LOAN_DETAILS_ID)));

            predicates.add(root.get(ID).in(portLoanId));

            if (StringUtils.hasText(fetchMyReportsRequest.getLenderId()))
                predicates.add(cb.and(cb.like(root.get("lenderId"), "%" + fetchMyReportsRequest.getLenderId() + "%")));

            if (StringUtils.hasText(fetchMyReportsRequest.getDelUniqueId()))
                predicates.add(cb.and(cb.like(root.get(DEL_LOAN_ID), "%" + fetchMyReportsRequest.getDelUniqueId() + "%")));

            if (StringUtils.hasText(fetchMyReportsRequest.getMobileNumber()))
                predicates.add(cb.and(cb.like(portLoanDetailsInfoRoot.get("currentPhoneNumber"), "%" + fetchMyReportsRequest.getMobileNumber() + "%")));

            if (StringUtils.hasText(fetchMyReportsRequest.getPanCard()))
                predicates.add(cb.and(cb.like(portLoanDetailsInfoRoot.get("panCardNumber"), "%" + fetchMyReportsRequest.getPanCard() + "%")));

            if (fetchMyReportsRequest.getAadhaarCard() != null)
                predicates.add(cb.and(cb.equal(root.get("aadhaarNumber"), fetchMyReportsRequest.getAadhaarCard())));

            if (StringUtils.hasText(fetchMyReportsRequest.getPortfolioName()))
                predicates.add(cb.and(cb.like(root.get(PORTFOLIO_NAME), "%" + fetchMyReportsRequest.getPortfolioName() + "%")));

            if (fetchMyReportsRequest.getPaymentDate() != null)
                predicates.add(cb.and(cb.equal(root.get("dateOfLastPayment"), fetchMyReportsRequest.getPaymentDate())));

            //TODO :- UMESH need to add specification for received date and reference no,requestNumber and need to reconfirm the above payment date specification

            if (StringUtils.hasText(fetchMyReportsRequest.getName()))
                predicates.add(cb.and(cb.like(portLoanDetailsInfoRoot.get(BORROWERS_NAME), "%" + fetchMyReportsRequest.getName() + "%")));

            return cb.and(predicates.toArray(new Predicate[predicates.size()]));
        };

    }
}
