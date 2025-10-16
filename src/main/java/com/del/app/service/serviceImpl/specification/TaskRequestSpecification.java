package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.TaskRequest;
import com.del.app.enums.RequestType;
import com.del.app.enums.RoleType;
import com.del.app.request.ManageTaskRequest;
import com.del.app.response.TokenResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static com.del.app.constants.PaginationConstants.*;

public class TaskRequestSpecification {
    private static final Logger logger = LogManager.getLogger(TaskRequestSpecification.class);

    public static Specification<TaskRequest> fetchMyTaskRequests(ManageTaskRequest manageTaskRequest, Set<Long> userIdSet, TokenResponse tokenResponse) {
        logger.info("TaskRequestSpecification - Inside fetchMyTaskRequests method");
        return (Root<TaskRequest> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (tokenResponse.getAuthority().equals(RoleType.AdminFinance.name())) {
                predicates.add(
                        root.get(REQUEST_TYPE).in(new ArrayList<>(List.of(RequestType.CHANGE_TRANSACTION_REQUEST))));
                if (manageTaskRequest.getRequestTypes().contains(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST))
                    predicates.add(cb.equal(root.get(ALTERNATE_ADMIN_ID), tokenResponse.getUserId()));
            }

            if (tokenResponse.getAuthority().equals(RoleType.AdminData.name())) {
                predicates.add(
                        root.get(REQUEST_TYPE).in(new ArrayList<>(List.of(RequestType.ACCOUNT_SUPPRESSED_REQUEST, RequestType.UPDATE_LOAN_DETAILS_REQUEST,
                                RequestType.PORTFOLIO_APPROVAL_REQUEST, RequestType.CHANGE_PROFILE_REQUEST, RequestType.FORGOT_PASSWORD_REQUEST))));
            }


            if (tokenResponse.getAuthority().equals(RoleType.AdminTech.name())) {
                predicates.add(
                        root.get(REQUEST_TYPE).in(new ArrayList<>(List.of(RequestType.FORGOT_PASSWORD_REQUEST, RequestType.CHANGE_PROFILE_REQUEST))));
            }

            if (manageTaskRequest.getApprovalStatusList() != null && !manageTaskRequest.getApprovalStatusList().isEmpty())
                predicates.add(
                        root.get(APPROVAL_STATUS).in(manageTaskRequest.getApprovalStatusList()));

            if (manageTaskRequest.getRequestTypes() != null && !manageTaskRequest.getRequestTypes().isEmpty())
                predicates.add(
                        root.get(REQUEST_TYPE).in(manageTaskRequest.getRequestTypes()));

            if (manageTaskRequest.getRequestStatusTypeList() != null && !manageTaskRequest.getRequestStatusTypeList().isEmpty())
                predicates.add(
                        root.get(REQUEST_STATUS).in(manageTaskRequest.getRequestStatusTypeList()));

            if (StringUtils.hasText(manageTaskRequest.getDelRequestNumber()))
                predicates.add(
                        cb.and(cb.like(root.get(DEL_REQUEST_NUMBER), "%" + manageTaskRequest.getDelRequestNumber() + "%")));

            if (manageTaskRequest.getCreatedDate() != null) {
                Expression<Date> creationDateExpression = cb.function("DATE", Date.class, root.get(CREATION_DATE));
                predicates.add(
                        cb.equal(creationDateExpression, manageTaskRequest.getCreatedDate()));
            }

            if(manageTaskRequest.getStartDate() !=null && manageTaskRequest.getEndDate() != null) {
                Expression<Date> creationDateExpression = cb.function("DATE", Date.class, root.get(CREATION_DATE));
                predicates.add(
                        cb.greaterThanOrEqualTo(creationDateExpression, manageTaskRequest.getStartDate()));
                predicates.add(
                        cb.lessThanOrEqualTo(creationDateExpression, manageTaskRequest.getEndDate()));
            }
            predicates.add(cb.or(root.get(ASSIGNED_TO).in(userIdSet)));

            predicates.add(
                    cb.and(cb.equal(root.get("isCancelRequest"), Boolean.FALSE)));

            return cb.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }
}