package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.MyTask;
import com.del.app.repository.MyTaskRepository;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MyTaskServiceUtils {
    private static final Logger logger = LogManager.getLogger(MyTaskServiceUtils.class);

    @Autowired
    private MyTaskRepository myTaskRepository;

    protected synchronized String createTaskNumber() {
        logger.info("MyTaskServiceUtils - Inside createTaskNNumber method");
        Long sequence = 1L;
        Optional<MyTask> optionalTaskRequest = myTaskRepository.findTopByOrderByCreationDateDesc();
        if (optionalTaskRequest.isPresent()) {
            String existingDelRequestNumber = optionalTaskRequest.get().getTaskNumber();
            long currentSequence = Long.parseLong(existingDelRequestNumber.substring(5));
            return CommonUtils.getTaskNumberFormat( currentSequence + 1L);
        } else return CommonUtils.getTaskNumberFormat( sequence);
    }
}
