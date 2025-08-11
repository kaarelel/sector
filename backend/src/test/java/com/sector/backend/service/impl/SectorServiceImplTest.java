package com.sector.backend.service.impl;

import com.sector.backend.domain.SectorEntity;
import com.sector.backend.dto.SectorDto;
import com.sector.backend.repository.SectorRepository;
import com.sector.backend.service.SectorService;
import org.junit.jupiter.api.Test;


import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SectorServiceImplTest {

    @Test
    void getAllSectors_mapsEntitiesToDtos_andUsesRepo() {
        SectorRepository repo = mock(SectorRepository.class);
        SectorEntity a = new SectorEntity(); a.setId(1L); a.setName("Manufacturing");
        SectorEntity b = new SectorEntity(); b.setId(19L); b.setName("Construction materials");
        when(repo.findAll()).thenReturn(List.of(a, b));

        SectorService service = new SectorServiceImpl(repo);

        List<SectorDto> result = service.getAllSectors();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1);
        assertThat(result.get(0).getName()).isEqualTo("Manufacturing");
        verify(repo, times(1)).findAll();
        verifyNoMoreInteractions(repo);
    }
}