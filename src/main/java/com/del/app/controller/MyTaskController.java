package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.NotFoundException;
import com.del.app.request.CloseMyTaskRequest;
import com.del.app.request.ManageMyTaskRequest;
import com.del.app.request.MyTaskParameter;
import com.del.app.service.IMyTaskService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import java.io.IOException;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/my-task")
public class MyTaskController {

    private static final Logger logger = LoggerFactory.getLogger(MyTaskController.class);

    @Autowired
    IMyTaskService myTaskService;


    @PostMapping()
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminTech, AdminFinance, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> createRequest(@RequestPart(name = "taskType") String taskType,
                                                     @RequestPart(name = "description") String description,
                                                     @RequestPart(name = "userId") String userId,
                                                     HttpServletRequest request,
                                                     @RequestPart(name = "files", required = false) MultipartFile[] files){
        logger.info("MyTaskController - Inside createRequest method");
        return ResponseEntityUtils.get(myTaskService.createMyTask(new MyTaskParameter(taskType,description,userId,files), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_TASK_CREATED);
    }

    @GetMapping("/manage-my-task")
    @ApiOperation(value = "Auth - Access to all users")
    public ResponseEntity<ResponseDTO> manageMyTask(final Pageable pageable,
                                                    @RequestParam(required = false, name = "taskType") TaskType taskType,
                                                    @RequestParam(required = false, name = "taskStatus") TaskStatus taskStatus,
                                                    @RequestParam(required = false, name = "description") String description,
                                                    @RequestParam(required = false, name = "taskNumber") String taskNumber,
                                                    @RequestParam(required = false, name = "assignedTo") Long assignedTo,
                                                    HttpServletRequest request) {
        logger.info("MyTaskController - inside manageMyTask method");
        return ResponseEntityUtils.get(myTaskService.manageMyTask(new ManageMyTaskRequest(taskType, taskStatus, description, pageable,taskNumber,assignedTo), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_MY_TASK_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/view-my-task")
    @ApiOperation(value = "Auth - Access to all users")
    public ResponseEntity<ResponseDTO> viewMyTask(@RequestParam(name = "taskNumber") String taskNumber) {
        logger.info("MyTaskController - inside viewMyTask method");
        return ResponseEntityUtils.get(myTaskService.viewMyTask(taskNumber), MSG_TASK_FETCHED_SUCCESSFULLY_WITH_GIVEN_TASK_NUMBER);
    }

    @PostMapping("/close-my-task")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminTech, AdminFinance, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> closeMyTask(@RequestBody @Valid CloseMyTaskRequest closeMyTaskRequest, HttpServletRequest request){
        logger.info("MyTaskController - Inside closeMyTask method");
        myTaskService.closeMyTask(closeMyTaskRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_TASK_CLOSED_SUCCESSFULLY);
    }

    @PostMapping("/update-my-task")
    @ApiOperation(value = "This Activity is been Tracked. Auth - Access to all users")
    public ResponseEntity<ResponseDTO> updateMyTask(@RequestPart(name = "taskNumber") String taskNumber,
                                                  @RequestPart(name = "comment",required = false) String comment,
                                                  @RequestPart(name = "files", required = false) MultipartFile[] files,HttpServletRequest request){
        logger.info("MyTaskController - Inside updateMyTask method");

        if (comment == null || comment.length() < 10 || comment.length() > 1000)
            throw new BadRequestException(ERROR_COMMENTS_CHARS_LIMIT);

        return ResponseEntityUtils.get(myTaskService.updateMyTask(taskNumber,comment,files,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_TASK_UPDATED_SUCCESSFULLY);
    }

    @DeleteMapping("/delete/attachment/{taskNumber}/{attachmentId}")
    @ApiOperation(value = "This Activity is been Tracked. Auth - Access to all users")
    public ResponseEntity<?> deleteAttachment(@PathVariable("taskNumber") String taskNumber, @PathVariable("attachmentId") String attachmentId, HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside deleteAttachment method");
        return ResponseEntityUtils.get(myTaskService.deleteAttachment(taskNumber, attachmentId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ATTACHMENT_DELETED);
    }

    @GetMapping("/fetch-assigned-to")
    @ApiOperation(value = "Auth - Access to all users")
    public ResponseEntity<ResponseDTO> fetchAssignedTo() {
        logger.info("MyTaskController - inside fetchAssignedTo method");
        return ResponseEntityUtils.get(myTaskService.fetchAssignedTo(), MSG_ASSIGNED_TO_FETCHED_SUCCESSFULLY);
    }
}
