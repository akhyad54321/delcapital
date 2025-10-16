package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.service.IFalloutService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import static com.del.app.constants.GeneralMsgConstants.MSG_JOB_STATUS_CHANGED_SUCCESSFULLY;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("v1/fallout")
public class FalloutController {

    private static final Logger logger = LogManager.getLogger(FalloutController.class);
    @Autowired
    IFalloutService falloutService;

    @PutMapping("/change-port-job-status/{portJobDetailsId}")
    @PreAuthorize("hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> changePortJobStatus(@PathVariable(name = "portJobDetailsId", required = true) Long portJobDetailsId, HttpServletRequest request) throws IOException {
        logger.info("FalloutController - Inside changePortJobStatus");
        falloutService.changePortJobStatus(portJobDetailsId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_JOB_STATUS_CHANGED_SUCCESSFULLY);
    }

    @PutMapping("/change-port-loan-assign-job-status/{portLoanAssigneeJobDetailsId}")
    public ResponseEntity<ResponseDTO> changePortLoanAssigneJobStatus(@PathVariable(name = "portLoanAssigneeJobDetailsId", required = true) Long portLoanAssigneeJobDetailsId, HttpServletRequest request) throws IOException {
        logger.info("FalloutController - Inside changePortLoanAssigneJobStatus");
        falloutService.changePortLoanAssigneJobStatus(portLoanAssigneeJobDetailsId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_JOB_STATUS_CHANGED_SUCCESSFULLY);
    }
}
