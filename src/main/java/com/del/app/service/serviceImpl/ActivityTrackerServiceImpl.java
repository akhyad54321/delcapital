package com.del.app.service.serviceImpl;

import com.del.app.constants.ErrorMsgConstants;
import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.ActivityTracker;
import com.del.app.enums.RoleType;
import com.del.app.exception.InvalidException;
import com.del.app.filters.FilterBuilder;
import com.del.app.repository.ActivityTrackerRepository;
import com.del.app.request.FetchMyTeamActivityRequest;
import com.del.app.response.TokenResponse;
import com.del.app.service.IActivityTrackerService;
import com.del.app.service.serviceImpl.specification.ActivityTrackerSpecification;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.utils.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static com.del.app.constants.ErrorMsgConstants.ERROR_INCORRECT_END_DATE;
import static com.del.app.constants.ErrorMsgConstants.ERROR_INVALID_DATE;
import static com.del.app.constants.PaginationConstants.*;


@Service
public class ActivityTrackerServiceImpl implements IActivityTrackerService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityTrackerServiceImpl.class);

    @Autowired
    private ActivityTrackerRepository activityTrackerRepository;
    @Autowired
    private UserServiceUtils userServiceUtils;

    @Override
    public Page<ActivityTrackerDTO> fetchAllActivity(String delLoanId, String genericId, Long creatorId, Pageable pageable) {
        logger.info("ActivityTrackerServiceImpl - Inside fetchAllActivity method");

        Specification<ActivityTracker> specification = new FilterBuilder<ActivityTracker>()
                .equals(DEL_LOAN_ID, delLoanId)
                .equals(GENERIC_ID, genericId)
                .equals(CREATOR_ID, creatorId)
                .build();
        Page<ActivityTracker> page = activityTrackerRepository.findAll(specification, pageable);

        return page.map(activityTracker -> new ActivityTrackerDTO(activityTracker.getId(), activityTracker.getActivityName(),
                activityTracker.getComment(), activityTracker.getUserId(), activityTracker.getDelLoanId(), activityTracker.getGenericId(), activityTracker.getCreatorId(),
                activityTracker.getCreatorRole(),activityTracker.getCreatedBy(), activityTracker.getActivityTrackerAttachments(), activityTracker.getCreationDate()));
    }
    @Override
    public Page<ActivityTrackerDTO> fetchMyTeamActivity(FetchMyTeamActivityRequest fetchMyTeamActivityRequest, Pageable pageable, TokenResponse tokenResponse) throws ParseException {
        logger.info("ActivityTrackerServiceImpl - Inside fetchMyTeamActivity method");

        Date fromDate = fetchMyTeamActivityRequest.getFromDate();
        Date toDate = fetchMyTeamActivityRequest.getToDate();

        if (fetchMyTeamActivityRequest.getFromDate() != null) {
            fromDate = CommonUtils.getFormattedDate(fromDate);

            if (!CommonUtils.isCorrectDateFormat(fromDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (fetchMyTeamActivityRequest.getToDate() != null) {
                toDate = CommonUtils.getFormattedDate(toDate);

                if (!CommonUtils.isCorrectDateFormat(toDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(fromDate, toDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        Set<Long> set = new HashSet<>();
        if (fetchMyTeamActivityRequest.isMyActivity())
            set.add(tokenResponse.getUserId());
        else {
            if (tokenResponse.getAuthority().equals(RoleType.AgentOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentFinance.name())
                    || tokenResponse.getAuthority().equals(RoleType.AgentData.name()))
                throw new InvalidException(ErrorMsgConstants.ERROR_ROLE_NOT_ALLOWED_TO_SEE_TEAM_ACTIVITY);

            if (fetchMyTeamActivityRequest.getUserIdSet() == null || fetchMyTeamActivityRequest.getUserIdSet().isEmpty())
                set = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.FALSE);
            else
                set = fetchMyTeamActivityRequest.getUserIdSet();
        }
        Specification<ActivityTracker> creatorIdSpec = ActivityTrackerSpecification.hasCreatorIdIn(set);
        Specification<ActivityTracker> fromDateSpec = ActivityTrackerSpecification.dateGreaterThanOrEqualTo(FROM_DATE, fetchMyTeamActivityRequest.getFromDate());
        Specification<ActivityTracker> toDateSpec = ActivityTrackerSpecification.dateLessThanOrEqualTo(TO_DATE, fetchMyTeamActivityRequest.getToDate());
        Specification<ActivityTracker> delRequestNumberSpec = ActivityTrackerSpecification.hasDelRequestNumber(fetchMyTeamActivityRequest.getDelRequestNumber());
        Specification<ActivityTracker> delLoanIdSpec = ActivityTrackerSpecification.hasDelLoanId(fetchMyTeamActivityRequest.getDelLoanId());

        Specification<ActivityTracker> combinedSpec = Specification
                .where(creatorIdSpec)
                .and(fromDateSpec)
                .and(toDateSpec)
                .and(delRequestNumberSpec)
                .and(delLoanIdSpec);
        Page<ActivityTracker> page = activityTrackerRepository.findAll(combinedSpec, pageable);

        return page.map(activityTracker -> new ActivityTrackerDTO(activityTracker.getId(), activityTracker.getActivityName(),
                activityTracker.getComment(), activityTracker.getUserId(), activityTracker.getDelLoanId(), activityTracker.getGenericId(), activityTracker.getCreatorId(),
                activityTracker.getCreatorRole(), activityTracker.getCreatedBy(), activityTracker.getActivityTrackerAttachments(), activityTracker.getCreationDate()));

    }
}
