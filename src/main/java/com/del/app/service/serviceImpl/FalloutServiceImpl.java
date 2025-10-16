package com.del.app.service.serviceImpl;

import com.del.app.entity.PortJobDetails;
import com.del.app.entity.PortLoanAssigneeJobDetails;
import com.del.app.enums.JobStatus;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.PortJobDetailsRepository;
import com.del.app.repository.PortLoanAssigneeJobDetailsRepository;
import com.del.app.response.TokenResponse;
import com.del.app.service.IFalloutService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import static com.del.app.constants.ErrorMsgConstants.*;


@Service
public class FalloutServiceImpl implements IFalloutService {
    private static final Logger logger = LogManager.getLogger(FalloutServiceImpl.class);

    @Autowired
    PortJobDetailsRepository portJobDetailsRepository;

    @Autowired
    PortLoanAssigneeJobDetailsRepository portLoanAssigneeJobDetailsRepository;

    @Override
    public void changePortJobStatus(Long portJobDetailsId, TokenResponse tokenResponse) {
        logger.info("FalloutServiceImpl - Inside changePortJobStatus method");
        Optional<PortJobDetails> optionalPortJobDetails = portJobDetailsRepository.findById(portJobDetailsId);

        if (optionalPortJobDetails.isEmpty())
            throw new NotFoundException(ERROR_PORT_JOB_DETAILS_NOT_FOUND);

        PortJobDetails portJobDetails = optionalPortJobDetails.get();

        if (optionalPortJobDetails.get().getJobStatus() != null && optionalPortJobDetails.get().getJobStatus().equals(JobStatus.INPROGRESS)) {
            portJobDetails.setJobStatus(JobStatus.FAILED);
            portJobDetailsRepository.save(portJobDetails);
        } else
            throw new InvalidException(ERROR_JOB_STATUS_NOT_IN_INPROGRESS);
    }

    @Override
    public void changePortLoanAssigneJobStatus(Long portLoanAssigneeJobDetailsId, TokenResponse tokenResponse) {
        logger.info("FalloutServiceImpl - Inside changePortLoanAssigneJobStatus method");
        Optional<PortLoanAssigneeJobDetails> optionalPortLoanAssigneeJobDetails = portLoanAssigneeJobDetailsRepository.findById(portLoanAssigneeJobDetailsId);

        if (optionalPortLoanAssigneeJobDetails.isEmpty())
            throw new NotFoundException(ERROR_PORT_LOAN_ID_NOT_FOUND);

        PortLoanAssigneeJobDetails portLoanAssigneeJobDetails = optionalPortLoanAssigneeJobDetails.get();

        if (optionalPortLoanAssigneeJobDetails.get().getJobStatus() != null && optionalPortLoanAssigneeJobDetails.get().getJobStatus().equals(JobStatus.INPROGRESS)) {
            portLoanAssigneeJobDetails.setJobStatus(JobStatus.FAILED);
            portLoanAssigneeJobDetails.setDisplayStatus(Boolean.FALSE);
            portLoanAssigneeJobDetailsRepository.save(portLoanAssigneeJobDetails);
        } else
            throw new InvalidException(ERROR_JOB_STATUS_NOT_IN_INPROGRESS);

    }


}
