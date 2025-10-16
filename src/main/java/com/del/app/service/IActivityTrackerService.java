package com.del.app.service;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.request.FetchMyTeamActivityRequest;
import com.del.app.response.TokenResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.text.ParseException;

public interface IActivityTrackerService {
    Page<ActivityTrackerDTO> fetchAllActivity(String delLoanId, String genericId, Long creatorId, Pageable pageable);
    Page<ActivityTrackerDTO> fetchMyTeamActivity(FetchMyTeamActivityRequest fetchMyTeamActivityRequest, Pageable pageable, TokenResponse tokenResponse) throws ParseException;
}
