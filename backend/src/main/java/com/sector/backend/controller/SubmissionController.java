package com.sector.backend.controller;

import com.sector.backend.dto.SubmissionRequest;
import com.sector.backend.dto.SubmissionResponse;
import com.sector.backend.service.SubmissionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService service;
    public SubmissionController(SubmissionService service) { this.service = service; }

    @GetMapping("/current")
    public ResponseEntity<?> current(HttpSession session) {
        SubmissionResponse res = service.getCurrent(session.getId());
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<SubmissionResponse> save(@Valid @RequestBody SubmissionRequest req, HttpSession session) {
        SubmissionResponse res = service.saveOrUpdate(session.getId(), req);
        return ResponseEntity.ok(res);
    }

    @PutMapping("/current")
    public ResponseEntity<SubmissionResponse> update(@Valid @RequestBody SubmissionRequest req, HttpSession session) {
        SubmissionResponse res = service.saveOrUpdate(session.getId(), req);
        return ResponseEntity.ok(res);
    }
}