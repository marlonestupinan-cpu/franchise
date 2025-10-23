package com.example.franchise.infrastructure.endpoints.dto;

import lombok.Data;

@Data
public class BranchDto {
    private Long id;
    private String name;
    private Long idFranchise;
}
