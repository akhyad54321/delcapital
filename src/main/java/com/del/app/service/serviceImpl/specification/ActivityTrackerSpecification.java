package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.ActivityTracker;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Expression;
import java.util.Date;
import java.util.Set;

import static com.del.app.constants.PaginationConstants.DEL_LOAN_ID;
import static com.del.app.constants.PaginationConstants.GENERIC_ID;

public class ActivityTrackerSpecification {

    public static Specification<ActivityTracker> hasCreatorIdIn(Set<Long> creatorIds) {
        return (root, query, cb) -> creatorIds == null || creatorIds.isEmpty()
                ? null
                : root.get("creatorId").in(creatorIds);
    }

    public static Specification<ActivityTracker> dateGreaterThanOrEqualTo(String attribute, Date date) {
        return (root, query, cb) -> {
            if (date == null) {
                return null; // Return null specification if date is null
            }
            Expression<Date> truncatedDate = cb.function("DATE", Date.class, root.get(attribute));
            return cb.greaterThanOrEqualTo(truncatedDate, cb.literal(date));
        };
    }

    public static Specification<ActivityTracker> dateLessThanOrEqualTo(String attribute, Date date) {
        return (root, query, cb) -> {
            if (date == null) {
                return null; // Return null specification if date is null
            }
            Expression<Date> truncatedDate = cb.function("DATE", Date.class, root.get(attribute));
            return cb.lessThanOrEqualTo(truncatedDate, cb.literal(date));
        };
    }

    public static Specification<ActivityTracker> hasDelRequestNumber(String delRequestNumber) {
        return (root, query, cb ) -> delRequestNumber == null ? null : cb.equal(root.get(GENERIC_ID), delRequestNumber);
    }

    public static Specification<ActivityTracker> hasDelLoanId(String delLoanId) {
        return (root, query, cb) -> delLoanId == null ? null : cb.equal(root.get(DEL_LOAN_ID), delLoanId);
    }
}

