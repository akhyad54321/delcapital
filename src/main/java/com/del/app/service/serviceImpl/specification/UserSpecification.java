package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.User;
import com.del.app.entity.UserRoles;
import com.del.app.request.ManageUserRequest;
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
import java.util.Set;

import static com.del.app.constants.PaginationConstants.*;

public class UserSpecification {
    private static final Logger logger = LogManager.getLogger(UserSpecification.class);

    public static Specification<User> manageUserList(ManageUserRequest manageUserRequest, Long parentUserId, Set<Long> userIdSet) {
        logger.info("UserSpecification - Inside manageUserList method");
        return (Root<User> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(root.get(ID).in(userIdSet));

            if (StringUtils.hasText(manageUserRequest.getFirstname()))
                predicates.add(cb.and(cb.like(root.get(FIRSTNAME), "%" + manageUserRequest.getFirstname() + "%")));

            if (StringUtils.hasText(manageUserRequest.getLastname()))
                predicates.add(cb.and(cb.like(root.get(LASTNAME), "%" + manageUserRequest.getLastname() + "%")));

            if (StringUtils.hasText(manageUserRequest.getEmail()))
                predicates.add(cb.and(cb.like(root.get(EMAIL), "%" + manageUserRequest.getEmail() + "%")));

            if (StringUtils.hasText(manageUserRequest.getUsername()))
                predicates.add(cb.and(cb.like(root.get(USERNAME), "%" + manageUserRequest.getUsername() + "%")));

            if (manageUserRequest.getMobileNumber() != null)
                predicates.add(cb.and(cb.equal(root.get(MOBILE_NUMBER), manageUserRequest.getMobileNumber())));

            if (manageUserRequest.getUserStatusList() != null && !manageUserRequest.getUserStatusList().isEmpty())
                predicates.add(root.get(IS_ACTIVE).in(manageUserRequest.getUserStatusList()));

            if (manageUserRequest.getAssignedStatusList() != null && !manageUserRequest.getAssignedStatusList().isEmpty())
                predicates.add(root.get(STATUS).in(manageUserRequest.getAssignedStatusList()));

            if (StringUtils.hasText(manageUserRequest.getParentUsername())) {
                Root<UserRoles> userRolesRoot = query.from(UserRoles.class);
                predicates.add(cb.equal(root.get(ID), userRolesRoot.get(USERID)));

                predicates.add(cb.and(cb.equal(userRolesRoot.get(PARENT_USER_ID), parentUserId)));
            }
            return cb.and(predicates.toArray(new Predicate[predicates.size()]));
        };

    }
}

