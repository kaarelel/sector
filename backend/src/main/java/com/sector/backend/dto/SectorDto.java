package com.sector.backend.dto;

import lombok.Data;

@Data
public class SectorDto {
    private Long id;
    private String name;
    private Long parentId;
}
