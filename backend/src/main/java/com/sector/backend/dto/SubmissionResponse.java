package com.sector.backend.dto;

public record SubmissionResponse(
        Long id,
        String name,
        Boolean agree,
        java.time.Instant agreedAt,
        java.util.List<SectorDto> sectors
) {}