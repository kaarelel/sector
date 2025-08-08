package com.sector.backend.service.impl;

import com.sector.backend.domain.SectorEntity;
import com.sector.backend.domain.UserSubmission;
import com.sector.backend.dto.SectorDto;
import com.sector.backend.dto.SubmissionRequest;
import com.sector.backend.dto.SubmissionResponse;
import com.sector.backend.repository.SectorRepository;
import com.sector.backend.repository.UserSubmissionRepository;
import com.sector.backend.service.SubmissionService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SubmissionServiceImpl implements SubmissionService {
    private final UserSubmissionRepository repo;
    private final SectorRepository sectors;

    public SubmissionServiceImpl(UserSubmissionRepository repo, SectorRepository sectors) {
        this.repo = repo;
        this.sectors = sectors;
    }

    @Override
    @Transactional
    public SubmissionResponse saveOrUpdate(String sessionId, SubmissionRequest req) {
        UserSubmission entity = (sessionId != null && SessionStore.has(sessionId))
                ? repo.findById(SessionStore.get(sessionId)).orElse(new UserSubmission())
                : new UserSubmission();

        entity.setName(req.name());

        entity.setAgree(Boolean.TRUE.equals(req.agree()));
        if (Boolean.TRUE.equals(req.agree()) && entity.getAgreedAt() == null) {
            entity.setAgreedAt(java.time.Instant.now());
        }

        Set<SectorEntity> selected = req.sectorIds().stream()
                .map(id -> sectors.findById(id).orElseThrow())
                .collect(Collectors.toSet());
        entity.getSectors().clear();
        entity.getSectors().addAll(selected);

        UserSubmission saved = repo.save(entity);
        if (sessionId != null) {
            SessionStore.put(sessionId, saved.getId());
        }
        return toResponse(saved);
    }

    @Override
    public SubmissionResponse getCurrent(String sessionId) {
        if (sessionId == null || !SessionStore.has(sessionId)) {
            return null;
        }
        Long id = SessionStore.get(sessionId);
        return repo.findById(id).map(this::toResponse).orElse(null);
    }

    private SubmissionResponse toResponse(UserSubmission s) {
        List<SectorDto> dto = s.getSectors().stream().map(se -> {
            SectorDto d = new SectorDto();
            d.setId(se.getId());
            d.setName(se.getName());
            return d;
        }).toList();
        return new SubmissionResponse(s.getId(), s.getName(), s.getAgree(), s.getAgreedAt(), dto);
    }
}