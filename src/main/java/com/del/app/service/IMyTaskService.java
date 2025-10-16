package com.del.app.service;

import com.del.app.dto.MyTaskDTO;
import com.del.app.request.CloseMyTaskRequest;
import com.del.app.request.ManageMyTaskRequest;
import com.del.app.request.MyTaskParameter;
import com.del.app.response.UserNameAndUserIdResponse;
import com.del.app.response.CreateMyTaskResponse;
import com.del.app.response.TokenResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


public interface IMyTaskService {
  CreateMyTaskResponse createMyTask(MyTaskParameter myTaskParameter, TokenResponse tokenResponse);

  Page<MyTaskDTO> manageMyTask(ManageMyTaskRequest manageMyTaskRequest, TokenResponse tokenResponse);

  MyTaskDTO viewMyTask(String taskNumber);

  void closeMyTask(CloseMyTaskRequest closeMyTaskRequest,TokenResponse tokenResponse);

  MyTaskDTO updateMyTask(String taskNumber, String comment, MultipartFile[] files,TokenResponse tokenResponse);

  Boolean deleteAttachment(String taskNumber, String attachmentId, TokenResponse tokenResponse) throws IOException;

  List<UserNameAndUserIdResponse> fetchAssignedTo();
}
