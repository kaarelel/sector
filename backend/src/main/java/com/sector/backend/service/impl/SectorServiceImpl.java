package com.sector.backend.service.impl;

import com.sector.backend.domain.SectorEntity;
import com.sector.backend.dto.SectorDto;
import com.sector.backend.repository.SectorRepository;
import com.sector.backend.service.SectorService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SectorServiceImpl implements SectorService {

    private final SectorRepository sectorRepository;

    public SectorServiceImpl(SectorRepository sectorRepository) {
        this.sectorRepository = sectorRepository;
    }

    @Override
    public List<SectorDto> getAllSectors() {
        return sectorRepository.findAll().stream()
                .map(sector -> {
                    SectorDto dto = new SectorDto();
                    dto.setId(sector.getId());
                    dto.setName(sector.getName());
                    dto.setParentId(sector.getParent() != null ? sector.getParent().getId() : null);
                    return dto;
                }).collect(Collectors.toList());
    }
}
