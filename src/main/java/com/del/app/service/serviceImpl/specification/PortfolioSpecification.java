package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.PortLoanAssignee;
import com.del.app.entity.PortLoanDetails;
import com.del.app.entity.PortLoanDetailsInfo;
import com.del.app.entity.PortLoanEscalation;
import com.del.app.enums.AmountType;
import com.del.app.enums.AssignedStatus;
import com.del.app.enums.OrderByEnum;
import com.del.app.enums.RoleType;
import com.del.app.request.ManagePortfolioLoanRequest;
import com.del.app.response.TokenResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.del.app.constants.PaginationConstants.*;

public class PortfolioSpecification {
    private static final Logger logger = LogManager.getLogger(PortfolioSpecification.class);

    public static Specification<PortLoanDetails> managePortfolioLoans(ManagePortfolioLoanRequest managePortfolioLoanRequest, Set<Long> assignToUserIdSet, TokenResponse tokenResponse) {
        logger.info("PortfolioSpecification - Inside managePortfolioLoans method");
        return (Root<PortLoanDetails> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (managePortfolioLoanRequest.getSortBy() != null && managePortfolioLoanRequest.getSortBy().equalsIgnoreCase(ASSIGNED_DATE)) {
                Root<PortLoanAssignee> portLoanAssigneeRoot = query.from(PortLoanAssignee.class);
                predicates.add(cb.equal(root.get(ID), portLoanAssigneeRoot.get(PORT_LOAN_DETAILS_ID)));
                if (managePortfolioLoanRequest.getSortOrder() == null || managePortfolioLoanRequest.getSortOrder().equals(OrderByEnum.DESCENDING))
                    query.orderBy(cb.desc(portLoanAssigneeRoot.get(LAST_MODIFIED_DATE)));
                if (managePortfolioLoanRequest.getSortOrder() != null && managePortfolioLoanRequest.getSortOrder().equals(OrderByEnum.ASCENDING))
                    query.orderBy(cb.asc(portLoanAssigneeRoot.get(LAST_MODIFIED_DATE)));
            }

            if ((tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                    || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())
                    || tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())
                    || tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()))
                    && managePortfolioLoanRequest.getAssignTo() != null) {
                Root<PortLoanAssignee> portLoanAssigneeRoot = query.from(PortLoanAssignee.class);
                predicates.add(cb.equal(root.get(ID), portLoanAssigneeRoot.get(PORT_LOAN_DETAILS_ID)));
                predicates.add(portLoanAssigneeRoot.get(ASSIGN_TO_USER_ID).in(assignToUserIdSet));
            }

            if (assignToUserIdSet != null &&
                    (!tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) && !tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                            && !tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) && !tokenResponse.getAuthority().equals(RoleType.AgentData.name())
                            && !tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) && !tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())
                            && !tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()))) {
                Root<PortLoanAssignee> portLoanAssigneeRoot = query.from(PortLoanAssignee.class);
                predicates.add(cb.equal(root.get(ID), portLoanAssigneeRoot.get(PORT_LOAN_DETAILS_ID)));
                predicates.add(portLoanAssigneeRoot.get(ASSIGN_TO_USER_ID).in(assignToUserIdSet));
            }

            if (StringUtils.hasText(managePortfolioLoanRequest.getPortfolioName()))
                predicates.add(
                        cb.and(cb.equal(root.get(PORTFOLIO_NAME), managePortfolioLoanRequest.getPortfolioName())));

            if (StringUtils.hasText(managePortfolioLoanRequest.getPortfolioNumber()))
                predicates.add(
                        cb.and(cb.equal(root.get(PORTFOLIO_NUMBER), managePortfolioLoanRequest.getPortfolioNumber())));

            Root<PortLoanDetailsInfo> portLoanDetailsInfoRoot = query.from(PortLoanDetailsInfo.class);
            predicates.add(cb.equal(root.get(ID), portLoanDetailsInfoRoot.get(PORT_LOAN_DETAILS_ID)));

            if (StringUtils.hasText(managePortfolioLoanRequest.getBorrowersName())) {
                predicates.add(cb.and(cb.like(portLoanDetailsInfoRoot.get(BORROWERS_NAME), "%" + managePortfolioLoanRequest.getBorrowersName() + "%")));
            }

            if (StringUtils.hasText(managePortfolioLoanRequest.getRestructured())) {
                if(managePortfolioLoanRequest.getRestructured().equalsIgnoreCase("YES"))
                    predicates.add(cb.equal(root.get(RESTRUCTURED), "01"));
                else
                    predicates.add(cb.equal(root.get(RESTRUCTURED), "00"));
            }

            if(StringUtils.hasText(managePortfolioLoanRequest.getLenderId())){
                predicates.add(cb.and(cb.equal(root.get(LENDER_ID), managePortfolioLoanRequest.getLenderId())));
            }

            if (StringUtils.hasText(managePortfolioLoanRequest.getDelLoanId()))
                predicates.add(
                        cb.and(cb.like(root.get(DEL_LOAN_ID), "%" + managePortfolioLoanRequest.getDelLoanId() + "%")));

            if (managePortfolioLoanRequest.getZipcodeFrom() != null)
                predicates.add(
                        cb.greaterThanOrEqualTo(root.get(ZIPCODE), managePortfolioLoanRequest.getZipcodeFrom()));

            if (managePortfolioLoanRequest.getZipcodeTo() != null)
                predicates.add(
                        cb.lessThanOrEqualTo(root.get(ZIPCODE), managePortfolioLoanRequest.getZipcodeTo()));

            if (managePortfolioLoanRequest.getAssignedStatus() != null)
                predicates.add(cb.and(cb.equal(root.get(ASSIGNED_STATUS).as(AssignedStatus.class), managePortfolioLoanRequest.getAssignedStatus())));

            if(managePortfolioLoanRequest.getLoanStatus() != null)
                predicates.add(cb.equal(root.get(LOAN_STATUS), managePortfolioLoanRequest.getLoanStatus()));

            if(managePortfolioLoanRequest.getLoanSubStatus() != null)
                predicates.add(cb.equal(root.get(LOAN_SUB_STATUS), managePortfolioLoanRequest.getLoanSubStatus()));

            if (managePortfolioLoanRequest.getEscalation() != null){
                Root<PortLoanEscalation> portLoanEscalationRoot = query.from(PortLoanEscalation.class);
                predicates.add(cb.equal(root.get(DEL_LOAN_ID), portLoanEscalationRoot.get(DEL_LOAN_ID)));
                predicates.add(portLoanEscalationRoot.get(ESCALATION).in(managePortfolioLoanRequest.getEscalationList()));
            }

            if(managePortfolioLoanRequest.getIsSuppressed() != null)
                predicates.add(cb.equal(portLoanDetailsInfoRoot.get(SUPPRESSED), managePortfolioLoanRequest.getIsSuppressed()));

            if (managePortfolioLoanRequest.getOwnershipIndicator() != null) {
                predicates.add(cb.equal(portLoanDetailsInfoRoot.get(OWNERSHIP_INDICATOR), managePortfolioLoanRequest.getOwnershipIndicator().value()));
                if ((tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                        || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())
                        || tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())
                        || tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()))
                        && managePortfolioLoanRequest.getLastUpdatedBy() != null) {
                    predicates.add(cb.equal(root.get(LAST_MODIFIED_BY), managePortfolioLoanRequest.getLastUpdatedBy().toString()));
                }
            }


            if (managePortfolioLoanRequest.getAmountType() != null) {
                switch (managePortfolioLoanRequest.getAmountType()) {
                    case AMOUNT_COLLECTED:
                        addAmountRangeConditions(root, predicates, AMOUNT_COLLECTED,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;
                    case TOTAL_OUTSTANDING_TILL_DATE:
                        addAmountRangeConditions(root, predicates, AMOUNT_OUTSTANDING_ON_DATE,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;
                    case LAST_PAYMENT_AMOUNT:
                        addAmountRangeConditions(portLoanDetailsInfoRoot, predicates, AMOUNT,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;
                    case LOAN_AMOUNT_DISBURSED:
                        addAmountRangeConditions(portLoanDetailsInfoRoot, predicates, AMOUNT_DISBURSED_TO_LOAN_ACCOUNT,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;
                    case PRINCIPAL_OUTSTANDING_AMOUNT:
                        addAmountRangeConditions(root, predicates, PRINCIPAL_OUTSTANDING,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;
                    case TOTAL_OUTSTANDING_ON_PORTFOLIO_UPLOAD:
                        addAmountRangeConditions(portLoanDetailsInfoRoot, predicates, TOTAL_OUTSTANDING_ON_TAKEOVER_DATE,
                                managePortfolioLoanRequest.getAmountFrom(), managePortfolioLoanRequest.getAmountTo(), cb);
                        break;

                    default:
                        break;
                }
            }

          predicates.add(root.get(IS_ACTIVE).in(Boolean.TRUE));

            return cb.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }

    private static void addAmountRangeConditions(Root<?> root, List<Predicate> predicates, String amountField, BigDecimal amountFrom, BigDecimal amountTo, CriteriaBuilder cb) {
        if (amountFrom != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get(amountField), amountFrom));
        }
        if (amountTo != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get(amountField), amountTo));
        }
    }
}