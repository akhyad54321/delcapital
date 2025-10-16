package com.del.app.service.serviceImpl;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.dto.MyTaskDTO;
import com.del.app.entity.Attachment;
import com.del.app.entity.Comments;
import com.del.app.entity.MyTask;
import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.AttachmentRepository;
import com.del.app.repository.MyTaskRepository;
import com.del.app.repository.UserRepository;
import com.del.app.request.CloseMyTaskRequest;
import com.del.app.request.ManageMyTaskRequest;
import com.del.app.request.MyTaskParameter;
import com.del.app.response.UserNameAndUserIdResponse;
import com.del.app.response.CreateMyTaskResponse;
import com.del.app.response.TokenResponse;
import com.del.app.service.IMyTaskService;
import com.del.app.service.serviceImpl.specification.MyTaskSpecification;
import com.del.app.service.serviceImpl.utils.MyTaskServiceUtils;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.*;

@Service
public class MyTaskServiceImpl extends MyTaskServiceUtils implements IMyTaskService {
    private static final Logger logger = LogManager.getLogger(MyTaskServiceImpl.class);

    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;
    @Autowired
    private MyTaskRepository myTaskRepository;
    @Autowired
    private JMSProducer producer;
    @Autowired
    private AttachmentRepository attachmentRepository;
    @Autowired
    private DocumentPath documentPath;

    @Autowired
    private UserRepository userRepository;
    @Override
    public CreateMyTaskResponse createMyTask(MyTaskParameter myTaskParameter, TokenResponse tokenResponse) {
        logger.info("MyTaskServiceImpl - Inside createMyTask method");
        MyTask myTask = new MyTask();
        List<Attachment> attachmentList = new ArrayList<>();
        myTask.setTaskNumber(createTaskNumber());
        myTask.setTaskType(TaskType.valueOf(myTaskParameter.getTaskType()));
        myTask.setDescription(myTaskParameter.getDescription());
        myTask.setAssignBy(tokenResponse.getUserId());
        myTask.setAssignedTo(Long.valueOf(myTaskParameter.getUserId()));
        myTask.setTaskStatus(TaskStatus.OPEN);
        if (myTaskParameter.getFiles() != null) {
            for (MultipartFile file : myTaskParameter.getFiles()) {
                if (!file.isEmpty()) {
                    if (!Files.exists(Paths.get(documentPath.getMyTaskDocs())))
                        throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

                    if (!Files.exists(Paths.get(documentPath.getMyTaskDocs() + myTask.getTaskNumber()))) {
                        File newFolder = new File(documentPath.getMyTaskDocs() + myTask.getTaskNumber());
                        newFolder.mkdir();
                    }

                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getMyTaskDocs(), myTask.getTaskNumber());
                    String[] parts = filePath.split("/");
                    String fileName = parts[parts.length - 1];
                    attachmentList.add(new Attachment(filePath, fileName));
                    myTask.setAttachments(attachmentList);
                }
            }
        }
        myTaskRepository.save(myTask);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CREATE_NEW_TASK, ACTIVITY_COMMENT_CREATE_NEW_TASK, tokenResponse, myTask.getTaskNumber()));
        return new CreateMyTaskResponse(myTask.getTaskNumber());
    }

    @Override
    public Page<MyTaskDTO> manageMyTask(ManageMyTaskRequest manageMyTaskRequest, TokenResponse tokenResponse) {
        logger.info("MyTaskServiceImpl - Inside manageMyTask method");

        List<TaskType> taskTypeList = new ArrayList<>();
        List<TaskStatus> taskStatusList = new ArrayList<>();
        Set<Long> userIdSet = new HashSet<>(Set.of(tokenResponse.getUserId()));

        if (manageMyTaskRequest.getTaskType()!=null)
            taskTypeList.add(manageMyTaskRequest.getTaskType());
        else
            taskTypeList = null;

        if (manageMyTaskRequest.getTaskStatus()!=null)
            taskStatusList.add(manageMyTaskRequest.getTaskStatus());
        else
            taskStatusList = null;

        Page<MyTask> page = myTaskRepository.findAll(MyTaskSpecification.fetchMyTask(manageMyTaskRequest,taskTypeList,taskStatusList,userIdSet), manageMyTaskRequest.getPageable());
        return page.map(MyTask::getMyTaskDTO);
    }

    @Override
    public MyTaskDTO viewMyTask(String taskNumber) {
        logger.info("MyTaskServiceImpl - Inside viewMyTask method");

        MyTask myTask = myTaskRepository.findByTaskNumber(taskNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_NOT_FOUND_WITH_GIVEN_TASK_NUMBER));
        return myTask.getMyTaskDTO();
    }

    @Override
    public void closeMyTask(CloseMyTaskRequest closeMyTaskRequest,TokenResponse tokenResponse) {
        logger.info("MyTaskServiceImpl - Inside closeMyTask method");

        List<String> taskNumberList = closeMyTaskRequest.getTaskNumberList();
        if (!taskNumberList.isEmpty()){
            for (String taskNumber : taskNumberList){
                Optional<MyTask> optionalMyTask = myTaskRepository.findByTaskNumberAndTaskStatus(taskNumber,TaskStatus.OPEN);
                if (optionalMyTask.isPresent()){
                    MyTask myTask = optionalMyTask.get();
                    if(!Objects.equals(myTask.getAssignBy(), tokenResponse.getUserId()))
                        continue;
                    myTask.setTaskStatus(TaskStatus.CLOSED);
                    myTaskRepository.save(myTask);
                }
                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CLOSE_MY_TASK, ACTIVITY_COMMENT_CLOSE_MY_TASK, tokenResponse, taskNumber));
            }
        }
    }

    @Override
    public MyTaskDTO updateMyTask(String taskNumber, String comment, MultipartFile[] files,TokenResponse tokenResponse) {
        logger.info("MyTaskServiceImpl - Inside updateMyTask");

        MyTask myTask = myTaskRepository.findByTaskNumber(taskNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_NOT_FOUND_WITH_GIVEN_TASK_NUMBER));

        if (!List.of(myTask.getAssignBy(),myTask.getAssignedTo()).contains(tokenResponse.getUserId()))
            throw new InvalidException(ERROR_NOT_ALLOWED_TO_UPDATE_THIS_TASK);

        if (comment != null) {
            List<Comments> comments = myTask.getComments();
            comments.add(new Comments(comment));
            myTask.setComments(comments);
        }
        if (files != null) {
            List<Attachment> attachmentList = myTask.getAttachments();
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getMyTaskDocs(), myTask.getTaskNumber());
                    attachmentList.add(new Attachment(filePath, file.getOriginalFilename()));
                    myTask.setAttachments(attachmentList);
                }
            }
        }
        myTaskRepository.save(myTask);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPDATE_MY_TASK, comment, tokenResponse, myTask.getTaskNumber()));
        return myTask.getMyTaskDTO();
    }

    @Override
    public Boolean deleteAttachment(String taskNumber, String attachmentId, TokenResponse tokenResponse) throws IOException {
        logger.info("MyTaskServiceImpl - Inside deleteAttachment method");

        Boolean booleanValue;
        MyTask myTask = myTaskRepository.findByTaskNumber(taskNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_NOT_FOUND_WITH_GIVEN_TASK_NUMBER));

        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(()->new NotFoundException(DOCUMENT_NOT_FOUND));

        if (!Long.valueOf(attachment.getCreatedBy()).equals(tokenResponse.getUserId()))
            throw new InvalidException(ERROR_NOT_ALLOWED_TO_DELETE_THIS_ATTACHMENT);

        String filePath = attachment.getFilePath();

        List<Attachment> attachmentList = myTask.getAttachments();
        Attachment mappedAttachment = attachmentList.stream().filter(document1 -> document1.getId().equals(attachmentId))
                .findFirst().orElseThrow(()->new NotFoundException(TASK_DOCUMENT_NOT_FOUND));

        File file = new File(filePath);
        if (filePath == null) {
            throw new NotFoundException(DOCUMENT_NOT_FOUND);
        } else if (file.exists()) {
            file.delete();
            attachmentList.remove(mappedAttachment);
            attachmentRepository.delete(mappedAttachment);
            booleanValue = Boolean.TRUE;
        } else {
            throw new NotFoundException(ERROR_ATTACHMENT_NOT_FOUND);
        }
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_DELETE_MY_TASK_ATTACHMENT, ACTIVITY_COMMENT_DELETE_ATTACHMENTS_REQUEST, tokenResponse, myTask.getTaskNumber()));
        return booleanValue;
    }

    @Override
    public List<UserNameAndUserIdResponse> fetchAssignedTo() {
        logger.info("MyTaskServiceImpl - Inside fetchAssignedTo method");
        List<Long> userIdList = myTaskRepository.findDistinctByAssignedTo();
        if(!userIdList.isEmpty()){
           return userIdList.stream().map(userId -> new UserNameAndUserIdResponse(userRepository.findUsernameById(userId),userId))
                   .collect(Collectors.toList());
        }else return new ArrayList<>();

    }
}
