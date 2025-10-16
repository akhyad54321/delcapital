package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.request.FetchMyTeamActivityRequest;
import com.del.app.service.IActivityTrackerService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;

import static com.del.app.constants.GeneralMsgConstants.MSG_ACTIVITY_FETCHED;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/user/activityTracker")
public class ActivityTrackerController {

    private static final Logger logger = LoggerFactory.getLogger(ActivityTrackerController.class);

    @Autowired
    private IActivityTrackerService activityTrackerService;


    @GetMapping("/fetch-all")
    public ResponseEntity<ResponseDTO> fetchAllActivity(final Pageable pageable, @RequestParam(required = false, name = "delLoanId") String delLoanId,
                                                        @RequestParam(required = false, name = "genericId") String  genericId,
                                                        @RequestParam(required = false, name = "creatorId") Long  creatorId) {
        logger.info("ActivityTrackerController - Inside fetchAllActivity method");
        return ResponseEntityUtils.get(activityTrackerService.fetchAllActivity(delLoanId,genericId,creatorId,pageable), MSG_ACTIVITY_FETCHED);
    }

    @PostMapping("/fetch-myTeam-Activity")
    @ApiOperation("This api can be access to all users")
    public ResponseEntity<ResponseDTO> fetchMyTeamActivity(@RequestBody FetchMyTeamActivityRequest fetchMyTeamActivityRequest, final Pageable pageable, HttpServletRequest request) throws ParseException {
        logger.info("ActivityTrackerController - Inside fetchAllActivity method");
        return ResponseEntityUtils.get(activityTrackerService.fetchMyTeamActivity(fetchMyTeamActivityRequest, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ACTIVITY_FETCHED);
    }
}
