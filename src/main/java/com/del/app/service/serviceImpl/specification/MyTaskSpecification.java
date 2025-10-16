package com.del.app.service.serviceImpl.specification;

import com.del.app.entity.MyTask;
import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import com.del.app.request.ManageMyTaskRequest;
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
import java.util.Set;

import static com.del.app.constants.PaginationConstants.*;

public class MyTaskSpecification {

    private static final Logger logger = LogManager.getLogger(MyTaskSpecification.class);

    public static Specification<MyTask> fetchMyTask(ManageMyTaskRequest manageMyTaskRequest, List<TaskType> taskTypeList, List<TaskStatus> taskStatusList, Set<Long> userIdSet) {
        logger.info("MyTaskSpecification - Inside fetchMyTask method");
        return (Root<MyTask> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(manageMyTaskRequest.getDescription()))
                predicates.add(
                        cb.and(cb.like(root.get(DESCRIPTION), "%" + manageMyTaskRequest.getDescription() + "%")));

            if (taskTypeList != null && !taskTypeList.isEmpty())
                predicates.add(
                        cb.and(root.get(TASK_TYPE).in(taskTypeList)));

            if (taskStatusList != null && !taskStatusList.isEmpty())
                predicates.add(
                        cb.and(root.get(TASK_STATUS).in(taskStatusList)));

            if (!userIdSet.isEmpty()) {
                predicates.add(
                        cb.or(
                                cb.equal(root.get(ASSIGNED_TO), userIdSet.iterator().next()),
                                cb.equal(root.get(ASSIGNED_BY), userIdSet.iterator().next())
                        ));
            }

            if (manageMyTaskRequest.getAssignedTo()!=null) {
                predicates.add(cb.equal(root.get(ASSIGNED_TO), manageMyTaskRequest.getAssignedTo()));
            }

            if (StringUtils.hasText(manageMyTaskRequest.getTaskNumber()))
                predicates.add(
                        cb.and(cb.like(root.get(TASK_NUMBER), "%" + manageMyTaskRequest.getTaskNumber() + "%")));

            return cb.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }


}
