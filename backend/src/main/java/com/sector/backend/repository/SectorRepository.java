package com.sector.backend.repository;

import com.sector.backend.domain.SectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectorRepository extends JpaRepository<SectorEntity, Long> {
}
