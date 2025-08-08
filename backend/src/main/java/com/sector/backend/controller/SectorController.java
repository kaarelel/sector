package com.sector.backend.controller;

import com.sector.backend.dto.SectorDto;
import com.sector.backend.service.SectorService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sectors")
public class SectorController {

    private final SectorService sectorService;

    public SectorController(SectorService sectorService) {
        this.sectorService = sectorService;
    }

    @GetMapping
    @Cacheable("sectors")
    public ResponseEntity<List<SectorDto>> getAllSectors() {
        return ResponseEntity.ok(sectorService.getAllSectors());
    }
}
