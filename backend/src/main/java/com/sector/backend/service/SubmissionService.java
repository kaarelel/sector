package com.sector.backend.service;

import com.sector.backend.dto.SubmissionRequest;
import com.sector.backend.dto.SubmissionResponse;

public interface SubmissionService {
    SubmissionResponse saveOrUpdate(String sessionId, SubmissionRequest req);
    SubmissionResponse getCurrent(String sessionId);
}